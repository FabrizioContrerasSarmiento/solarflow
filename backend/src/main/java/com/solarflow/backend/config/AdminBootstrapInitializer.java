package com.solarflow.backend.config;

import com.solarflow.backend.entity.User;
import com.solarflow.backend.entity.UserRole;
import com.solarflow.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminBootstrapInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(AdminBootstrapInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${ADMIN_EMAIL:admin@solarflow.com}")
    private String adminEmail = "admin@solarflow.com";

    @Value("${ADMIN_PASSWORD:admin123}")
    private String adminPassword = "admin123";

    @Value("${ADMIN_NAME:System Admin}")
    private String adminName = "System Admin";

    public AdminBootstrapInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        createOrUpdateAdmin(adminEmail, adminPassword, adminName);
        createOrUpdateAdmin("admin@solarflow.local", adminPassword, adminName);
    }

    private void createOrUpdateAdmin(String email, String password, String name) {
        String cleanEmail = email != null ? email.trim().toLowerCase() : "";
        userRepository.findByEmailIgnoreCase(cleanEmail).ifPresentOrElse(
                existing -> {
                    boolean updated = false;
                    if (!existing.isActive()) {
                        existing.setActive(true);
                        updated = true;
                        logger.info("[ADMIN BOOTSTRAP] Admin user was INACTIVE. Activating user ID: {}", existing.getId());
                    }
                    if (existing.getRole() != UserRole.ADMIN) {
                        existing.setRole(UserRole.ADMIN);
                        updated = true;
                        logger.info("[ADMIN BOOTSTRAP] Admin user role was {}. Updating to ADMIN for ID: {}", existing.getRole(), existing.getId());
                    }
                    if (!passwordEncoder.matches(password, existing.getPassword())) {
                        existing.setPassword(passwordEncoder.encode(password));
                        updated = true;
                        logger.info("[ADMIN BOOTSTRAP] Admin user password mismatch/outdated. Re-encoding password for ID: {}", existing.getId());
                    }
                    if (updated) {
                        userRepository.save(existing);
                        logger.info("[ADMIN BOOTSTRAP] Initial ADMIN user repaired/updated successfully for email: {}", cleanEmail);
                    } else {
                        logger.info("[ADMIN BOOTSTRAP] Initial ADMIN user already valid and active for email: {}", cleanEmail);
                    }
                },
                () -> {
                    User admin = new User();
                    admin.setName(name);
                    admin.setEmail(cleanEmail);
                    admin.setPassword(passwordEncoder.encode(password));
                    admin.setRole(UserRole.ADMIN);
                    admin.setActive(true);

                    userRepository.save(admin);
                    logger.info("[ADMIN BOOTSTRAP] Initial ADMIN user bootstrapped successfully for email: {}", cleanEmail);
                }
        );
    }
}
