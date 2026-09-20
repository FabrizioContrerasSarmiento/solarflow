package com.solarflow.backend.service;

import com.solarflow.backend.dto.user.CreateUserRequest;
import com.solarflow.backend.dto.user.UpdateUserRequest;
import com.solarflow.backend.dto.user.UserResponse;
import com.solarflow.backend.entity.User;
import com.solarflow.backend.exception.ResourceConflictException;
import com.solarflow.backend.exception.ResourceNotFoundException;
import com.solarflow.backend.repository.InventoryMovementRepository;
import com.solarflow.backend.repository.ProjectRepository;
import com.solarflow.backend.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final InventoryMovementRepository inventoryMovementRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            ProjectRepository projectRepository,
            InventoryMovementRepository inventoryMovementRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.inventoryMovementRepository = inventoryMovementRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return UserResponse.fromEntity(user);
    }

    public UserResponse createUser(CreateUserRequest request) {
        String cleanEmail = request.getEmail() != null ? request.getEmail().trim().toLowerCase() : "";

        if (userRepository.existsByEmailIgnoreCaseAndActiveTrue(cleanEmail)) {
            throw new ResourceConflictException("Ya existe un usuario activo registrado con el email '" + cleanEmail + "'");
        }

        User user = new User();
        user.setName(request.getName() != null ? request.getName().trim() : "");
        user.setEmail(cleanEmail);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user.setActive(true);

        User savedUser = userRepository.save(user);
        return UserResponse.fromEntity(savedUser);
    }

    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        String cleanEmail = request.getEmail() != null ? request.getEmail().trim().toLowerCase() : user.getEmail();
        boolean targetActiveStatus = request.getActive() != null ? request.getActive() : user.isActive();

        if (targetActiveStatus && userRepository.existsByEmailIgnoreCaseAndActiveTrueAndIdNot(cleanEmail, id)) {
            throw new ResourceConflictException("Ya existe otro usuario activo registrado con el email '" + cleanEmail + "'");
        }

        if (request.getName() != null) {
            user.setName(request.getName().trim());
        }
        user.setEmail(cleanEmail);
        if (request.getRole() != null) {
            user.setRole(request.getRole());
        }
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        if (request.getActive() != null) {
            user.setActive(request.getActive());
        }

        User updatedUser = userRepository.save(user);
        return UserResponse.fromEntity(updatedUser);
    }

    public void deleteUser(Long id) {
        deleteUser(id, null);
    }

    public void deleteUser(Long id, String currentAdminEmail) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        if (currentAdminEmail != null && currentAdminEmail.trim().equalsIgnoreCase(user.getEmail())) {
            throw new ResourceConflictException("No podés eliminar tu propia cuenta de usuario");
        }

        if (projectRepository.existsByResponsibleUserId(id)) {
            throw new ResourceConflictException("El usuario '" + user.getName() + "' no se puede eliminar definitivamente porque está asignado como responsable en proyectos existentes. Podés desactivarlo para revocar su acceso.");
        }

        if (inventoryMovementRepository.existsByUserId(id)) {
            throw new ResourceConflictException("El usuario '" + user.getName() + "' no se puede eliminar definitivamente porque tiene registros de movimientos de inventario asociados. Podés desactivarlo para revocar su acceso.");
        }

        userRepository.deleteById(id);
    }
}
