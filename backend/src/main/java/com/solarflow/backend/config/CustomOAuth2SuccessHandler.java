package com.solarflow.backend.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.solarflow.backend.dto.auth.LoginResponse;
import com.solarflow.backend.dto.user.UserResponse;
import com.solarflow.backend.entity.User;
import com.solarflow.backend.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

@Component
public class CustomOAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;
    private final String redirectUri;

    public CustomOAuth2SuccessHandler(
            JwtTokenProvider tokenProvider,
            UserRepository userRepository,
            ObjectMapper objectMapper,
            @Value("${app.oauth2.redirect-uri:http://localhost:3000/login}") String redirectUri) {
        this.tokenProvider = tokenProvider;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
        this.redirectUri = redirectUri;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        Object principal = authentication.getPrincipal();
        String email = null;

        if (principal instanceof CustomOAuth2User customUser) {
            email = customUser.getUser().getEmail();
        } else if (principal instanceof OidcUser oidcUser) {
            email = oidcUser.getEmail();
            if (email == null || email.isBlank()) {
                email = (String) oidcUser.getAttributes().get("email");
            }
        } else if (principal instanceof OAuth2User oAuth2User) {
            email = (String) oAuth2User.getAttributes().get("email");
        }

        if (email == null || email.isBlank()) {
            throw new ServletException("Email attribute not found in OAuth2/OIDC principal");
        }

        final String targetEmail = email;

        User user = userRepository.findByEmail(targetEmail)
                .orElseThrow(() -> new ServletException("User with email " + targetEmail + " is not registered in SolarFlow"));

        if (!user.isActive()) {
            throw new ServletException("User account is inactive");
        }

        String token = tokenProvider.generateToken(user);
        long expiresIn = tokenProvider.getExpirationMs();

        if (redirectUri != null && !redirectUri.isBlank()) {
            String targetUrl = UriComponentsBuilder.fromUriString(redirectUri)
                    .queryParam("token", token)
                    .queryParam("expiresIn", expiresIn)
                    .build().toUriString();
            response.sendRedirect(targetUrl);
        } else {
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setStatus(HttpServletResponse.SC_OK);
            LoginResponse loginResponse = new LoginResponse(token, "Bearer", expiresIn, UserResponse.fromEntity(user));
            objectMapper.writeValue(response.getOutputStream(), loginResponse);
        }
    }
}
