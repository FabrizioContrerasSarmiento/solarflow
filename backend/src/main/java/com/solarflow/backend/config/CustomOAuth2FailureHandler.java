package com.solarflow.backend.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.solarflow.backend.dto.ErrorResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
public class CustomOAuth2FailureHandler implements AuthenticationFailureHandler {

    private final ObjectMapper objectMapper;
    private final String redirectUri;

    public CustomOAuth2FailureHandler(
            ObjectMapper objectMapper,
            @Value("${app.oauth2.redirect-uri:}") String redirectUri) {
        this.objectMapper = objectMapper;
        this.redirectUri = redirectUri;
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException, ServletException {
        String errorMessage = exception.getMessage();
        if (exception instanceof OAuth2AuthenticationException oAuth2Exception) {
            if (oAuth2Exception.getError() != null && oAuth2Exception.getError().getDescription() != null) {
                errorMessage = oAuth2Exception.getError().getDescription();
            }
        }

        if (redirectUri != null && !redirectUri.isBlank()) {
            String targetUrl = UriComponentsBuilder.fromUriString(redirectUri)
                    .queryParam("error", errorMessage)
                    .build().toUriString();
            response.sendRedirect(targetUrl);
        } else {
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            ErrorResponse errorResponse = new ErrorResponse(
                    LocalDateTime.now(),
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Unauthorized",
                    errorMessage,
                    request.getRequestURI()
            );
            objectMapper.writeValue(response.getOutputStream(), errorResponse);
        }
    }
}

