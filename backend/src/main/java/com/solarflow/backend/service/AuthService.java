package com.solarflow.backend.service;

import com.solarflow.backend.config.JwtTokenProvider;
import com.solarflow.backend.dto.auth.LoginRequest;
import com.solarflow.backend.dto.auth.LoginResponse;
import com.solarflow.backend.dto.user.UserResponse;
import com.solarflow.backend.entity.User;
import com.solarflow.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final AuthenticationManager authenticationManager;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider tokenProvider,
            AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
        this.authenticationManager = authenticationManager;
    }

    public LoginResponse login(LoginRequest request) {
        String rawEmail = request.getEmail();
        String cleanEmail = rawEmail != null ? rawEmail.trim().toLowerCase() : "";
        String maskedEmail = maskEmail(cleanEmail);

        logger.info("[AUTH DIAGNOSTIC] Login attempt for email: '{}'", maskedEmail);

        Optional<User> userOpt = userRepository.findByEmailIgnoreCaseAndActiveTrue(cleanEmail);
        if (userOpt.isEmpty()) {
            Optional<User> inactiveOpt = userRepository.findByEmailIgnoreCase(cleanEmail);
            if (inactiveOpt.isPresent()) {
                logger.warn("[AUTH DIAGNOSTIC] User account is INACTIVE for email: '{}'", maskedEmail);
                throw new DisabledException("User account is inactive");
            }
            logger.warn("[AUTH DIAGNOSTIC] User NOT FOUND in database for email: '{}'", maskedEmail);
            throw new BadCredentialsException("Invalid email or password");
        }

        User user = userOpt.get();
        boolean hasPasswordHash = user.getPassword() != null && !user.getPassword().isBlank();
        boolean isBcryptFormat = hasPasswordHash && (
                user.getPassword().startsWith("$2a$") ||
                user.getPassword().startsWith("$2b$") ||
                user.getPassword().startsWith("$2y$")
        );

        logger.info("[AUTH DIAGNOSTIC] User found - ID: {}, Role: {}, Active: {}, HasHash: {}, ValidBcrypt: {}",
                user.getId(), user.getRole(), user.isActive(), hasPasswordHash, isBcryptFormat);

        if (!user.isActive()) {
            logger.warn("[AUTH DIAGNOSTIC] User account is INACTIVE for ID: {}", user.getId());
            throw new DisabledException("User account is inactive");
        }

        boolean matches = passwordEncoder.matches(request.getPassword(), user.getPassword());
        logger.info("[AUTH DIAGNOSTIC] PasswordEncoder.matches result: {}", matches);

        if (!matches) {
            logger.warn("[AUTH DIAGNOSTIC] Password mismatch for ID: {}", user.getId());
            throw new BadCredentialsException("Invalid email or password");
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(user.getEmail(), request.getPassword())
            );
            logger.info("[AUTH DIAGNOSTIC] AuthenticationManager successful for user: {}", user.getEmail());
        } catch (Exception ex) {
            logger.error("[AUTH DIAGNOSTIC] AuthenticationManager failed: {} - {}", ex.getClass().getSimpleName(), ex.getMessage());
            throw ex;
        }

        String token = tokenProvider.generateToken(user);
        long expiresIn = tokenProvider.getExpirationMs();

        logger.info("[AUTH DIAGNOSTIC] Login SUCCESSFUL for user ID: {}", user.getId());

        return new LoginResponse(token, "Bearer", expiresIn, UserResponse.fromEntity(user));
    }

    private String maskEmail(String email) {
        if (email == null || !email.contains("@")) return "***";
        String[] parts = email.split("@", 2);
        String name = parts[0];
        String maskedName = name.length() > 2 ? name.substring(0, 2) + "***" : name.charAt(0) + "***";
        return maskedName + "@" + parts[1];
    }
}

