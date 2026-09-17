package com.solarflow.backend.crm;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.solarflow.backend.config.JwtTokenProvider;
import com.solarflow.backend.dto.auth.LoginRequest;
import com.solarflow.backend.dto.customer.CreateCustomerRequest;
import com.solarflow.backend.dto.customer.UpdateCustomerRequest;
import com.solarflow.backend.entity.*;
import com.solarflow.backend.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CustomerCrmTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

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
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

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

        User admin = userRepository.save(new User("Admin User", "admin.crm@solarflow.com", passwordEncoder.encode("password"), UserRole.ADMIN));
        User manager = userRepository.save(new User("Manager User", "manager.crm@solarflow.com", passwordEncoder.encode("password"), UserRole.MANAGER));
        User employee = userRepository.save(new User("Employee User", "employee.crm@solarflow.com", passwordEncoder.encode("password"), UserRole.EMPLOYEE));

        adminToken = jwtTokenProvider.generateToken(admin);
        managerToken = jwtTokenProvider.generateToken(manager);
        employeeToken = jwtTokenProvider.generateToken(employee);
    }

    @Test
    void healthCheckAndLoginShouldContinueWorking() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        LoginRequest loginRequest = new LoginRequest("admin.crm@solarflow.com", "password");
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }

    @Test
    void unauthenticatedRequestShouldReturn401() throws Exception {
        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createCustomerWithValidDataShouldReturn201() throws Exception {
        CreateCustomerRequest request = new CreateCustomerRequest();
        request.setName("Solaris Energy S.A.");
        request.setEmail("info@solarisenergy.com");
        request.setPhone("+54 11 4455-6677");
        request.setAddress("Av. Corrientes 1234");
        request.setTaxId("30-71234567-8");

        mockMvc.perform(post("/api/customers")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Solaris Energy S.A."))
                .andExpect(jsonPath("$.taxId").value("30-71234567-8"))
                .andExpect(jsonPath("$.active").value(true));

        assertTrue(customerRepository.existsByEmail("info@solarisenergy.com"));
    }

    @Test
    void createCustomerWithInvalidDataShouldReturn400() throws Exception {
        CreateCustomerRequest request = new CreateCustomerRequest();
        request.setName(""); // blank name
        request.setEmail("not-an-email");

        mockMvc.perform(post("/api/customers")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void createCustomerWithDuplicateEmailOrTaxIdShouldReturn409() throws Exception {
        Customer existing = customerRepository.save(new Customer("Alpha Solar", "alpha@solar.com", "111", "Addr 1", "TAX-111"));

        // Duplicate email
        CreateCustomerRequest requestEmail = new CreateCustomerRequest();
        requestEmail.setName("Alpha Copy");
        requestEmail.setEmail("alpha@solar.com");
        requestEmail.setTaxId("TAX-222");

        mockMvc.perform(post("/api/customers")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestEmail)))
                .andExpect(status().isConflict());

        // Duplicate taxId
        CreateCustomerRequest requestTax = new CreateCustomerRequest();
        requestTax.setName("Alpha Copy 2");
        requestTax.setEmail("different@solar.com");
        requestTax.setTaxId("TAX-111");

        mockMvc.perform(post("/api/customers")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestTax)))
                .andExpect(status().isConflict());
    }

    @Test
    void getCustomerByIdExistingAndNonExisting() throws Exception {
        Customer saved = customerRepository.save(new Customer("Beta Solar", "beta@solar.com", "222", "Addr 2", "TAX-222"));

        mockMvc.perform(get("/api/customers/" + saved.getId())
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saved.getId()))
                .andExpect(jsonPath("$.name").value("Beta Solar"));

        mockMvc.perform(get("/api/customers/99999")
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void listCustomersPaginationFilterSearchSort() throws Exception {
        Customer c1 = customerRepository.save(new Customer("Juan Perez Solar", "juan@solar.com", "1111", "Street 1", "TAX-A"));
        Customer c2 = customerRepository.save(new Customer("Maria Gomez Energy", "maria@energy.com", "2222", "Street 2", "TAX-B"));
        Customer c3 = customerRepository.save(new Customer("Carlos Inactive", "carlos@inactive.com", "3333", "Street 3", "TAX-C"));
        c3.setActive(false);
        customerRepository.save(c3);

        // 1. Pagination & default sort
        mockMvc.perform(get("/api/customers?page=0&size=2")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(3));

        // 2. Active filter = true
        mockMvc.perform(get("/api/customers?active=true")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));

        // 3. Search term = "juan"
        mockMvc.perform(get("/api/customers?search=juan")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Juan Perez Solar"));

        // 4. Sorting = name,asc
        mockMvc.perform(get("/api/customers?sort=name,asc")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Carlos Inactive"));
    }

    @Test
    void updateCustomerShouldModifyDetails() throws Exception {
        Customer saved = customerRepository.save(new Customer("Original Name", "orig@solar.com", "123", "Addr", "TAX-ORIG"));

        UpdateCustomerRequest request = new UpdateCustomerRequest();
        request.setName("Updated Name");
        request.setEmail("updated@solar.com");
        request.setPhone("999");
        request.setAddress("New Addr");
        request.setTaxId("TAX-NEW");
        request.setActive(true);

        mockMvc.perform(put("/api/customers/" + saved.getId())
                        .header("Authorization", "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Name"))
                .andExpect(jsonPath("$.email").value("updated@solar.com"));
    }

    @Test
    void deactivateCustomerShouldSetActiveFalseWithoutPhysicalDeletion() throws Exception {
        Customer saved = customerRepository.save(new Customer("To Deactivate", "deact@solar.com", "000", "Addr", "TAX-DEACT"));

        // PATCH /api/customers/{id}/deactivate by MANAGER
        mockMvc.perform(patch("/api/customers/" + saved.getId() + "/deactivate")
                        .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        // Verify physical row exists in DB with active = false
        Customer dbCustomer = customerRepository.findById(saved.getId()).orElseThrow();
        assertNotNull(dbCustomer);
        assertFalse(dbCustomer.isActive());

        // DELETE /api/customers/{id} also performs soft deactivation
        mockMvc.perform(delete("/api/customers/" + saved.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        assertTrue(customerRepository.existsById(saved.getId()));
    }

    @Test
    void employeeCannotDeactivateCustomerShouldReturn403() throws Exception {
        Customer saved = customerRepository.save(new Customer("Protected Customer", "prot@solar.com", "555", "Addr", "TAX-PROT"));

        mockMvc.perform(patch("/api/customers/" + saved.getId() + "/deactivate")
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/customers/" + saved.getId())
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void getCustomerProjectsAndHistoryShouldReturnAssociatedData() throws Exception {
        Customer customer = customerRepository.save(new Customer("Solar Park Inc", "park@solar.com", "777", "Park Way", "TAX-PARK"));

        User user = userRepository.findAll().get(0);
        Project project1 = projectRepository.save(new Project("Solar Farm A", "5MW Farm", ProjectStatus.IN_PROGRESS, LocalDate.now(), LocalDate.now().plusMonths(6), customer, user));
        Project project2 = projectRepository.save(new Project("Rooftop Installation", "Commercial roof", ProjectStatus.PLANNED, LocalDate.now(), LocalDate.now().plusMonths(1), customer, user));

        Sale sale1 = saleRepository.save(new Sale(customer, project1, new BigDecimal("150000.00"), SaleStatus.CONFIRMED, LocalDateTime.now()));
        Sale sale2 = saleRepository.save(new Sale(customer, project2, new BigDecimal("45000.00"), SaleStatus.PENDING, LocalDateTime.now()));

        // GET /api/customers/{id}/projects
        mockMvc.perform(get("/api/customers/" + customer.getId() + "/projects")
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name", isOneOf("Solar Farm A", "Rooftop Installation")));

        // GET /api/customers/{id}/history
        mockMvc.perform(get("/api/customers/" + customer.getId() + "/history")
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(customer.getId()))
                .andExpect(jsonPath("$.customerName").value("Solar Park Inc"))
                .andExpect(jsonPath("$.totalProjectsCount").value(2))
                .andExpect(jsonPath("$.totalSalesCount").value(2))
                .andExpect(jsonPath("$.totalSalesAmount").value(195000.00))
                .andExpect(jsonPath("$.projects", hasSize(2)))
                .andExpect(jsonPath("$.sales", hasSize(2)));
    }
}
