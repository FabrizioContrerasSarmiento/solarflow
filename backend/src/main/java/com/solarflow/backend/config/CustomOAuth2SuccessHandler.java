package com.solarflow.backend.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.solarflow.backend.dto.auth.LoginResponse;
import com.solarflow.backend.dto.user.UserResponse;
import com.solarflow.backend.entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

@Component
public class CustomOAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private final JwtTokenProvider tokenProvider;
    private final ObjectMapper objectMapper;
    private final String redirectUri;

    public CustomOAuth2SuccessHandler(
            JwtTokenProvider tokenProvider,
            ObjectMapper objectMapper,
            @Value("${app.oauth2.redirect-uri:}") String redirectUri) {
        this.tokenProvider = tokenProvider;
        this.objectMapper = objectMapper;
        this.redirectUri = redirectUri;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        CustomOAuth2User oAuth2User = (CustomOAuth2User) authentication.getPrincipal();
        User user = oAuth2User.getUser();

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

