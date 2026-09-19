package com.solarflow.backend.config;

import com.solarflow.backend.entity.User;
import com.solarflow.backend.entity.UserRole;
import com.solarflow.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminBootstrapInitializerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private AdminBootstrapInitializer initializer;

    @BeforeEach
    void setUp() {
        initializer = new AdminBootstrapInitializer(userRepository, passwordEncoder);
    }

    @Test
    void shouldCreateAdminWhenNotExists() {
        given(userRepository.findByEmailIgnoreCase(anyString())).willReturn(Optional.empty());
        given(passwordEncoder.encode(anyString())).willReturn("$2a$10$encodedPassword");

        initializer.run();

        verify(userRepository, times(2)).save(any(User.class));
    }

    @Test
    void shouldRepairAdminWhenInactiveOrPasswordMismatched() {
        User existingAdmin = new User("Old Admin", "admin@solarflow.com", "oldHash", UserRole.EMPLOYEE);
        existingAdmin.setActive(false);

        given(userRepository.findByEmailIgnoreCase("admin@solarflow.com")).willReturn(Optional.of(existingAdmin));
        given(userRepository.findByEmailIgnoreCase("admin@solarflow.local")).willReturn(Optional.empty());
        given(passwordEncoder.matches(anyString(), eq("oldHash"))).willReturn(false);
        given(passwordEncoder.encode(anyString())).willReturn("$2a$10$newEncodedPassword");

        initializer.run();

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository, times(2)).save(captor.capture());

        User savedAdmin = captor.getAllValues().get(0);
        assertTrue(savedAdmin.isActive());
        assertEquals(UserRole.ADMIN, savedAdmin.getRole());
        assertEquals("$2a$10$newEncodedPassword", savedAdmin.getPassword());
    }
}

