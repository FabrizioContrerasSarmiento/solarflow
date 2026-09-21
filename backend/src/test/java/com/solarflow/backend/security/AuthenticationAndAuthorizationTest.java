package com.solarflow.backend.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.solarflow.backend.config.JwtTokenProvider;
import com.solarflow.backend.dto.auth.LoginRequest;
import com.solarflow.backend.dto.customer.CreateCustomerRequest;
import com.solarflow.backend.dto.user.CreateUserRequest;
import com.solarflow.backend.entity.User;
import com.solarflow.backend.entity.UserRole;
import com.solarflow.backend.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthenticationAndAuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private InventoryMovementRepository inventoryMovementRepository;

    @Autowired
    private QuoteRepository quoteRepository;

    @Autowired
    private QuoteItemRepository quoteItemRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private ProjectMaterialRepository projectMaterialRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    private User adminUser;
    private User managerUser;
    private User employeeUser;
    private User inactiveUser;

    private String adminToken;
    private String managerToken;
    private String employeeToken;

    @BeforeEach
    void setUp() {
        inventoryMovementRepository.deleteAllInBatch();
        paymentRepository.deleteAllInBatch();
        invoiceRepository.deleteAllInBatch();
        quoteItemRepository.deleteAllInBatch();
        quoteRepository.deleteAllInBatch();
        saleRepository.deleteAllInBatch();
        expenseRepository.deleteAllInBatch();
        projectMaterialRepository.deleteAllInBatch();
        projectRepository.deleteAllInBatch();
        productRepository.deleteAllInBatch();
        categoryRepository.deleteAllInBatch();
        customerRepository.deleteAllInBatch();
        userRepository.deleteAllInBatch();

        adminUser = new User("Admin Test", "admin@solarflow.test", passwordEncoder.encode("password123"), UserRole.ADMIN);
        adminUser.setActive(true);
        adminUser = userRepository.save(adminUser);

        managerUser = new User("Manager Test", "manager@solarflow.test", passwordEncoder.encode("password123"), UserRole.MANAGER);
        managerUser.setActive(true);
        managerUser = userRepository.save(managerUser);

        employeeUser = new User("Employee Test", "employee@solarflow.test", passwordEncoder.encode("password123"), UserRole.EMPLOYEE);
        employeeUser.setActive(true);
        employeeUser = userRepository.save(employeeUser);

        inactiveUser = new User("Inactive Test", "inactive@solarflow.test", passwordEncoder.encode("password123"), UserRole.EMPLOYEE);
        inactiveUser.setActive(false);
        inactiveUser = userRepository.save(inactiveUser);

        adminToken = jwtTokenProvider.generateToken(adminUser);
        managerToken = jwtTokenProvider.generateToken(managerUser);
        employeeToken = jwtTokenProvider.generateToken(employeeUser);
    }

    // 1. Health check works without authentication
    @Test
    void healthCheckShouldBePublic() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    // 2. Successful login
    @Test
    void loginWithValidCredentialsShouldReturnToken() throws Exception {
        LoginRequest request = new LoginRequest("admin@solarflow.test", "password123");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.email").value("admin@solarflow.test"))
                .andExpect(jsonPath("$.user.password").doesNotExist());
    }

    // 3. Login with incorrect password -> 401
    @Test
    void loginWithIncorrectPasswordShouldReturn401() throws Exception {
        LoginRequest request = new LoginRequest("admin@solarflow.test", "wrongpassword");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    // 4. Login with non-existent user -> 401
    @Test
    void loginWithNonExistentUserShouldReturn401() throws Exception {
        LoginRequest request = new LoginRequest("nonexistent@solarflow.test", "password123");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    // 5. Login with inactive user -> 401
    @Test
    void loginWithInactiveUserShouldReturn401() throws Exception {
        LoginRequest request = new LoginRequest("inactive@solarflow.test", "password123");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    // 6. Valid JWT token validation
    @Test
    void validJwtTokenShouldBeValid() {
        assertTrue(jwtTokenProvider.validateToken(adminToken));
    }

    // 7. Invalid JWT token validation
    @Test
    void invalidJwtTokenShouldBeInvalid() {
        assertFalse(jwtTokenProvider.validateToken("invalid.jwt.token"));
    }

    // 8. Protected endpoint without token -> 401
    @Test
    void protectedEndpointWithoutTokenShouldReturn401() throws Exception {
        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    // 9. Protected endpoint with valid token -> 200
    @Test
    void protectedEndpointWithValidTokenShouldReturn200() throws Exception {
        mockMvc.perform(get("/api/customers")
                .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk());
    }

    // 10. ADMIN can access administrative endpoints (/api/users)
    @Test
    void adminCanAccessUserManagement() throws Exception {
        mockMvc.perform(get("/api/users")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }

    // 11. MANAGER cannot access user management -> 403
    @Test
    void managerCannotAccessUserManagement() throws Exception {
        mockMvc.perform(get("/api/users")
                .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    // 12. EMPLOYEE cannot access user management -> 403
    @Test
    void employeeCannotAccessUserManagement() throws Exception {
        mockMvc.perform(get("/api/users")
                .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    // 13. Password is never exposed in UserResponse
    @Test
    void createUserByAdminShouldNotExposePassword() throws Exception {
        CreateUserRequest request = new CreateUserRequest("New User", "new@solarflow.test", "secretpass", UserRole.EMPLOYEE);

        mockMvc.perform(post("/api/users")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    // 14. Phase 2 existing endpoints work with authentication
    @Test
    void existingPhase2EndpointsWorkWithToken() throws Exception {
        CreateCustomerRequest request = new CreateCustomerRequest();
        request.setName("Solar Enterprise");
        request.setEmail("info@solarenterprise.com");

        mockMvc.perform(post("/api/customers")
                .header("Authorization", "Bearer " + managerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Solar Enterprise"));
    }

    // 15. Login with trailing slash should be permitted without authentication
    @Test
    void loginWithTrailingSlashShouldBePermitted() throws Exception {
        LoginRequest request = new LoginRequest("admin@solarflow.test", "password123");

        mockMvc.perform(post("/api/auth/login/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }

    // 16. Login with stale/invalid token header should not block authentication
    @Test
    void loginWithStaleOrInvalidTokenHeaderShouldStillLoginSuccessfully() throws Exception {
        LoginRequest request = new LoginRequest("admin@solarflow.test", "password123");

        mockMvc.perform(post("/api/auth/login")
                .header("Authorization", "Bearer eyJhbGciOiJIUzI1NiJ9.stale.token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }

    // 17. Unauthenticated request to POST /api/users must return 401
    @Test
    void unauthenticatedPostUsersShouldReturn401() throws Exception {
        CreateUserRequest request = new CreateUserRequest("Hacker", "hacker@evil.test", "password123", UserRole.ADMIN);

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    // 18. Non-admin (EMPLOYEE) cannot create users -> 403
    @Test
    void nonAdminCannotCreateUserShouldReturn403() throws Exception {
        CreateUserRequest request = new CreateUserRequest("New Worker", "worker@solarflow.test", "password123", UserRole.EMPLOYEE);

        mockMvc.perform(post("/api/users")
                .header("Authorization", "Bearer " + employeeToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }
}

