package com.solarflow.backend.service;

import com.solarflow.backend.dto.user.CreateUserRequest;
import com.solarflow.backend.dto.user.UserResponse;
import com.solarflow.backend.entity.*;
import com.solarflow.backend.exception.ResourceConflictException;
import com.solarflow.backend.repository.CustomerRepository;
import com.solarflow.backend.repository.InventoryMovementRepository;
import com.solarflow.backend.repository.ProjectRepository;
import com.solarflow.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private InventoryMovementRepository inventoryMovementRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User activeUser;
    private User inactiveUser;
    private Customer customer;

    @BeforeEach
    void setUp() {
        inventoryMovementRepository.deleteAllInBatch();
        projectRepository.deleteAllInBatch();
        customerRepository.deleteAllInBatch();
        userRepository.deleteAllInBatch();

        activeUser = new User("Active User", "active@solarflow.test", passwordEncoder.encode("secret123"), UserRole.EMPLOYEE);
        activeUser.setActive(true);
        activeUser = userRepository.save(activeUser);

        inactiveUser = new User("Inactive User", "inactive@solarflow.test", passwordEncoder.encode("secret123"), UserRole.EMPLOYEE);
        inactiveUser.setActive(false);
        inactiveUser = userRepository.save(inactiveUser);

        customer = new Customer("Test Customer", "customer@solarflow.test", "+5411111111", "Av. Industrial 123", "20-12345678-9");
        customer = customerRepository.save(customer);
    }

    @Test
    void createUserWithDuplicateActiveEmailShouldThrowConflict() {
        CreateUserRequest request = new CreateUserRequest("Duplicate Active", "ACTIVE@SOLARFLOW.TEST", "password123", UserRole.EMPLOYEE);
        assertThrows(ResourceConflictException.class, () -> userService.createUser(request));
    }

    @Test
    void createUserWithSameEmailAsInactiveUserShouldSucceed() {
        CreateUserRequest request = new CreateUserRequest("New Active User", "inactive@solarflow.test", "password123", UserRole.EMPLOYEE);
        UserResponse response = userService.createUser(request);

        assertNotNull(response);
        assertEquals("inactive@solarflow.test", response.getEmail());
        assertTrue(response.isActive());
    }

    @Test
    void deleteUserSelfDeletionAttemptShouldThrowConflict() {
        assertThrows(ResourceConflictException.class, () -> userService.deleteUser(activeUser.getId(), "active@solarflow.test"));
    }

    @Test
    void deleteUserWithProjectReferencesShouldThrowConflict() {
        Project project = new Project();
        project.setName("Solar Installation Alpha");
        project.setStatus(ProjectStatus.IN_PROGRESS);
        project.setCustomer(customer);
        project.setResponsibleUser(activeUser);
        projectRepository.save(project);

        ResourceConflictException ex = assertThrows(ResourceConflictException.class, () -> userService.deleteUser(activeUser.getId(), "admin@solarflow.test"));
        assertTrue(ex.getMessage().contains("proyectos existentes"));
    }

    @Test
    void deleteCleanUserShouldSucceed() {
        User cleanUser = new User("Clean User", "clean@solarflow.test", passwordEncoder.encode("secret123"), UserRole.EMPLOYEE);
        cleanUser = userRepository.save(cleanUser);

        userService.deleteUser(cleanUser.getId(), "admin@solarflow.test");
        assertFalse(userRepository.existsById(cleanUser.getId()));
    }
}
