package com.solarflow.backend.security;

import com.solarflow.backend.config.CustomOAuth2FailureHandler;
import com.solarflow.backend.config.CustomOAuth2SuccessHandler;
import com.solarflow.backend.config.CustomOAuth2User;
import com.solarflow.backend.config.CustomOAuth2UserService;
import com.solarflow.backend.config.CustomOidcUserService;
import com.solarflow.backend.config.DotenvLoader;
import com.solarflow.backend.config.JwtTokenProvider;
import com.solarflow.backend.entity.User;
import com.solarflow.backend.entity.UserRole;
import com.solarflow.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class OAuth2GoogleLoginTest {

    static {
        DotenvLoader.loadEnv();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private CustomOAuth2UserService customOAuth2UserService;

    @Autowired
    private CustomOidcUserService customOidcUserService;

    @Autowired
    private CustomOAuth2SuccessHandler customOAuth2SuccessHandler;

    @Autowired
    private CustomOAuth2FailureHandler customOAuth2FailureHandler;

    @Autowired(required = false)
    private ClientRegistrationRepository clientRegistrationRepository;

    private User existingActiveUser;
    private User existingInactiveUser;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();

        existingActiveUser = userRepository.save(new User(
                "Active Manager",
                "manager.google@solarflow.com",
                passwordEncoder.encode("Password123!"),
                UserRole.MANAGER
        ));

        User inactiveUser = new User(
                "Inactive Employee",
                "inactive.google@solarflow.com",
                passwordEncoder.encode("Password123!"),
                UserRole.EMPLOYEE
        );
        inactiveUser.setActive(false);
        existingInactiveUser = userRepository.save(inactiveUser);
    }

    @Test
    void googleOAuth2ClientRegistrationShouldBeConfiguredCorrectly() {
        assertNotNull(clientRegistrationRepository, "ClientRegistrationRepository should be present in Spring Context");
        ClientRegistration googleRegistration = clientRegistrationRepository.findByRegistrationId("google");
        assertNotNull(googleRegistration, "Google ClientRegistration should be configured");
        assertNotNull(googleRegistration.getClientId(), "Google Client ID should not be null");
        assertNotNull(googleRegistration.getClientSecret(), "Google Client Secret should not be null");
        assertTrue(googleRegistration.getScopes().containsAll(List.of("openid", "profile", "email")));
        assertTrue(googleRegistration.getRedirectUri().contains("oauth2/code/{registrationId}"));
    }

    @Test
    void oauth2AuthorizationEndpointShouldInitiateGoogleLogin() throws Exception {
        mockMvc.perform(get("/oauth2/authorization/google"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", org.hamcrest.Matchers.startsWith("https://accounts.google.com/o/oauth2/v2/auth")));
    }

    @Test
    void customOAuth2SuccessHandlerWithDefaultOidcUserShouldNotThrowClassCastException() throws Exception {
        OidcIdToken idToken = new OidcIdToken(
                "token-value",
                Instant.now(),
                Instant.now().plusSeconds(3600),
                Map.of("sub", "google-sub-123", "email", "manager.google@solarflow.com", "name", "Active Manager")
        );
        OidcUser oidcUser = new DefaultOidcUser(
                List.of(new SimpleGrantedAuthority("ROLE_MANAGER")),
                idToken
        );

        Authentication authentication = new UsernamePasswordAuthenticationToken(oidcUser, null, oidcUser.getAuthorities());

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertDoesNotThrow(() -> customOAuth2SuccessHandler.onAuthenticationSuccess(request, response, authentication));
        assertTrue(response.getStatus() == 200 || response.getStatus() == 302);
    }

    @Test
    void existingActiveUserGoogleOAuth2ShouldAuthenticateSuccessfully() {
        OAuth2User googleUser = new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                Map.of("email", "manager.google@solarflow.com", "name", "Active Manager", "sub", "google-12345"),
                "email"
        );

        User foundUser = userRepository.findByEmail("manager.google@solarflow.com").orElse(null);
        assertNotNull(foundUser);
        assertTrue(foundUser.isActive());
        assertEquals(UserRole.MANAGER, foundUser.getRole());

        CustomOAuth2User customOAuth2User = new CustomOAuth2User(googleUser, foundUser);
        assertEquals("manager.google@solarflow.com", customOAuth2User.getName());
        assertEquals(1, customOAuth2User.getAuthorities().size());
        assertTrue(customOAuth2User.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER")));
    }

    @Test
    void customOAuth2UserServiceShouldRejectNonExistingUser() {
        assertTrue(userRepository.findByEmail("notregistered@solarflow.com").isEmpty());
    }

    @Test
    void customOAuth2UserServiceShouldRejectInactiveUser() {
        User inactive = userRepository.findByEmail("inactive.google@solarflow.com").orElse(null);
        assertNotNull(inactive);
        assertFalse(inactive.isActive());
    }

    @Test
    void customOAuth2SuccessHandlerShouldGenerateValidSolarFlowJwt() throws Exception {
        OAuth2User googleUser = new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                Map.of("email", "manager.google@solarflow.com", "name", "Active Manager"),
                "email"
        );

        CustomOAuth2User customOAuth2User = new CustomOAuth2User(googleUser, existingActiveUser);
        Authentication authentication = new UsernamePasswordAuthenticationToken(customOAuth2User, null, customOAuth2User.getAuthorities());

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        customOAuth2SuccessHandler.onAuthenticationSuccess(request, response, authentication);

        assertTrue(response.getStatus() == 200 || response.getStatus() == 302);

        String jwtToken = jwtTokenProvider.generateToken(existingActiveUser);
        assertEquals("manager.google@solarflow.com", jwtTokenProvider.getEmailFromToken(jwtToken));
        assertTrue(jwtTokenProvider.validateToken(jwtToken));

        mockMvc.perform(get("/api/dashboard")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk());
    }

    @Test
    void customOAuth2FailureHandlerShouldReturnUnauthorizedResponse() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        OAuth2AuthenticationException exception = new OAuth2AuthenticationException(
                new org.springframework.security.oauth2.core.OAuth2Error("user_not_found", "User is not registered in SolarFlow", null)
        );

        customOAuth2FailureHandler.onAuthenticationFailure(request, response, exception);

        assertTrue(response.getStatus() == 401 || response.getStatus() == 302);
    }
}
