package com.solarflow.backend.config;

import com.solarflow.backend.entity.User;
import com.solarflow.backend.repository.UserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class CustomOidcUserService extends OidcUserService {

    private final UserRepository userRepository;

    public CustomOidcUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser oidcUser = super.loadUser(userRequest);
        String extractedEmail = oidcUser.getEmail();
        if (extractedEmail == null || extractedEmail.isBlank()) {
            extractedEmail = (String) oidcUser.getAttributes().get("email");
        }

        if (extractedEmail == null || extractedEmail.isBlank()) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("invalid_email"), "Email not provided by Google OAuth2/OIDC provider"
            );
        }

        final String targetEmail = extractedEmail;

        User user = userRepository.findByEmail(targetEmail)
                .orElseThrow(() -> new OAuth2AuthenticationException(
                        new OAuth2Error("user_not_found"), "User with email " + targetEmail + " is not registered in SolarFlow"
                ));

        if (!user.isActive()) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("user_inactive"), "User account is inactive"
            );
        }

        Set<GrantedAuthority> authorities = Set.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
        return new DefaultOidcUser(authorities, oidcUser.getIdToken(), oidcUser.getUserInfo());
    }
}
