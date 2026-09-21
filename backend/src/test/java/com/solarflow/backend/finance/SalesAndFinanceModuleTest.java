package com.solarflow.backend.finance;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.solarflow.backend.config.JwtTokenProvider;
import com.solarflow.backend.dto.auth.LoginRequest;
import com.solarflow.backend.dto.expense.CreateExpenseRequest;
import com.solarflow.backend.dto.expense.UpdateExpenseRequest;
import com.solarflow.backend.dto.invoice.CreateInvoiceRequest;
import com.solarflow.backend.dto.payment.CreatePaymentRequest;
import com.solarflow.backend.dto.quote.CreateQuoteItemRequest;
import com.solarflow.backend.dto.quote.CreateQuoteRequest;
import com.solarflow.backend.dto.quote.UpdateQuoteItemRequest;
import com.solarflow.backend.dto.sale.CreateSaleRequest;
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
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SalesAndFinanceModuleTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SaleRepository saleRepository;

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
    private InventoryMovementRepository inventoryMovementRepository;

    @Autowired
    private ProjectMaterialRepository projectMaterialRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    private String adminToken;
    private String managerToken;
    private String employeeToken;
    private Customer testCustomer;
    private Customer otherCustomer;
    private Project testProject;
    private Project otherProject;
    private Category testCategory;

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

        User admin = userRepository.save(new User("Admin Fin", "admin.fin@solarflow.com", passwordEncoder.encode("password"), UserRole.ADMIN));
        User manager = userRepository.save(new User("Manager Fin", "manager.fin@solarflow.com", passwordEncoder.encode("password"), UserRole.MANAGER));
        User employee = userRepository.save(new User("Employee Fin", "employee.fin@solarflow.com", passwordEncoder.encode("password"), UserRole.EMPLOYEE));

        adminToken = jwtTokenProvider.generateToken(admin);
        managerToken = jwtTokenProvider.generateToken(manager);
        employeeToken = jwtTokenProvider.generateToken(employee);

        testCustomer = customerRepository.save(new Customer("Solar Dynamics", "contact@solardynamics.com", "12345", "Addr 1", "TAX-SD"));
        otherCustomer = customerRepository.save(new Customer("Other Customer", "other@customer.com", "67890", "Addr 2", "TAX-OTHER"));

        testProject = projectRepository.save(new Project("Project Alpha", "50kW Solar", ProjectStatus.IN_PROGRESS, LocalDate.now(), LocalDate.now().plusDays(30), testCustomer, admin));
        otherProject = projectRepository.save(new Project("Project Beta", "Unrelated Solar", ProjectStatus.PLANNED, LocalDate.now(), LocalDate.now().plusDays(20), otherCustomer, admin));

        testCategory = categoryRepository.save(new Category("Solar Hardware", "Hardware supplies"));
    }

    @Test
    void regressionHealthAndLoginShouldWork() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        LoginRequest loginRequest = new LoginRequest("admin.fin@solarflow.com", "password");
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }

    @Test
    void salesCrudValidationAndConsistency() throws Exception {
        // 1. Create Sale (201)
        CreateSaleRequest request = new CreateSaleRequest();
        request.setCustomerId(testCustomer.getId());
        request.setProjectId(testProject.getId());
        request.setAmount(new BigDecimal("15000.00"));
        request.setStatus(SaleStatus.CONFIRMED);

        mockMvc.perform(post("/api/sales")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.amount").value(15000.00))
                .andExpect(jsonPath("$.customerName").value("Solar Dynamics"));

        // 2. Non-existent Customer -> 404
        CreateSaleRequest noCustReq = new CreateSaleRequest();
        noCustReq.setCustomerId(99999L);
        noCustReq.setAmount(new BigDecimal("1000.00"));
        noCustReq.setStatus(SaleStatus.PENDING);
        mockMvc.perform(post("/api/sales")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(noCustReq)))
                .andExpect(status().isNotFound());

        // 3. Project belonging to different customer -> 400 Bad Request
        CreateSaleRequest mismatchReq = new CreateSaleRequest();
        mismatchReq.setCustomerId(testCustomer.getId());
        mismatchReq.setProjectId(otherProject.getId()); // belongs to otherCustomer!
        mismatchReq.setAmount(new BigDecimal("5000.00"));
        mismatchReq.setStatus(SaleStatus.PENDING);

        mockMvc.perform(post("/api/sales")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mismatchReq)))
                .andExpect(status().isBadRequest());

        // 4. List & Paginate Sales
        mockMvc.perform(get("/api/sales?customerId=" + testCustomer.getId())
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void createSaleWithDateStringShouldStoreAndReturnLocalDate() throws Exception {
        String jsonPayload = """
            {
              "customerId": %d,
              "projectId": %d,
              "amount": 25000.00,
              "status": "CONFIRMED",
              "saleDate": "2026-09-19"
            }
            """.formatted(testCustomer.getId(), testProject.getId());

        String responseStr = mockMvc.perform(post("/api/sales")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.saleDate").value("2026-09-19"))
                .andReturn().getResponse().getContentAsString();

        Long createdId = objectMapper.readTree(responseStr).get("id").asLong();

        // Verify stored in DB
        Sale stored = saleRepository.findById(createdId).orElseThrow();
        assertEquals(LocalDate.of(2026, 9, 19), stored.getSaleDate());

        // Verify GET /api/sales returns "2026-09-19"
        mockMvc.perform(get("/api/sales/" + createdId)
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saleDate").value("2026-09-19"));

        // Verify Recent Sales dashboard endpoint works and returns "2026-09-19"
        mockMvc.perform(get("/api/dashboard/recent-sales")
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].saleDate").value("2026-09-19"));
    }

    @Test
    void saleCustomerAndProjectSelectionFlowShouldPersistAndReturnBothRepresentations() throws Exception {
        // 1. Create sale with flat customerId and projectId
        String flatPayload = """
            {
              "customerId": %d,
              "projectId": %d,
              "amount": 75000.00,
              "status": "CONFIRMED",
              "saleDate": "2026-09-21"
            }
            """.formatted(testCustomer.getId(), testProject.getId());

        String createRes = mockMvc.perform(post("/api/sales")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(flatPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.customerId").value(testCustomer.getId()))
                .andExpect(jsonPath("$.customerName").value(testCustomer.getName()))
                .andExpect(jsonPath("$.projectId").value(testProject.getId()))
                .andExpect(jsonPath("$.projectName").value(testProject.getName()))
                .andExpect(jsonPath("$.customer.id").value(testCustomer.getId()))
                .andExpect(jsonPath("$.customer.name").value(testCustomer.getName()))
                .andExpect(jsonPath("$.project.id").value(testProject.getId()))
                .andExpect(jsonPath("$.project.name").value(testProject.getName()))
                .andReturn().getResponse().getContentAsString();

        Long saleId = objectMapper.readTree(createRes).get("id").asLong();

        // 2. Update sale to direct sale (without project: projectId = null)
        String directSaleUpdate = """
            {
              "customerId": %d,
              "projectId": null,
              "amount": 80000.00,
              "status": "CONFIRMED",
              "saleDate": "2026-09-21"
            }
            """.formatted(testCustomer.getId());

        mockMvc.perform(put("/api/sales/" + saleId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(directSaleUpdate))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(testCustomer.getId()))
                .andExpect(jsonPath("$.customerName").value(testCustomer.getName()))
                .andExpect(jsonPath("$.projectId").doesNotExist())
                .andExpect(jsonPath("$.project").doesNotExist());

        // 3. Update using nested customer and project objects (resilient format)
        String nestedUpdate = """
            {
              "customer": { "id": %d },
              "project": { "id": %d },
              "amount": 90000.00,
              "status": "CONFIRMED",
              "saleDate": "2026-09-21"
            }
            """.formatted(testCustomer.getId(), testProject.getId());

        mockMvc.perform(put("/api/sales/" + saleId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nestedUpdate))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(testCustomer.getId()))
                .andExpect(jsonPath("$.projectId").value(testProject.getId()))
                .andExpect(jsonPath("$.customer.name").value(testCustomer.getName()))
                .andExpect(jsonPath("$.project.name").value(testProject.getName()));
    }

    @Test
    void quoteManagementSubtotalCalculationAndItemOperations() throws Exception {
        // 1. Create Quote with Items
        CreateQuoteItemRequest item1 = new CreateQuoteItemRequest("Inverter 5kW", 2, new BigDecimal("1200.00"));
        CreateQuoteItemRequest item2 = new CreateQuoteItemRequest("Solar Cable 100m", 3, new BigDecimal("150.00"));

        CreateQuoteRequest quoteReq = new CreateQuoteRequest();
        quoteReq.setCustomerId(testCustomer.getId());
        quoteReq.setProjectId(testProject.getId());
        quoteReq.setStatus(QuoteStatus.DRAFT);
        quoteReq.setQuoteDate(LocalDate.now());
        quoteReq.setExpirationDate(LocalDate.now().plusDays(15));
        quoteReq.setItems(List.of(item1, item2));

        String quoteRespStr = mockMvc.perform(post("/api/quotes")
                        .header("Authorization", "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(quoteReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subtotal").value(2850.00)) // 2*1200 + 3*150 = 2400 + 450 = 2850
                .andExpect(jsonPath("$.total").value(2850.00))
                .andReturn().getResponse().getContentAsString();

        Long quoteId = objectMapper.readTree(quoteRespStr).get("id").asLong();

        // 2. Invalid Date (expiration < quoteDate) -> 400
        CreateQuoteRequest invalidDateReq = new CreateQuoteRequest();
        invalidDateReq.setCustomerId(testCustomer.getId());
        invalidDateReq.setQuoteDate(LocalDate.now());
        invalidDateReq.setExpirationDate(LocalDate.now().minusDays(1));

        mockMvc.perform(post("/api/quotes")
                        .header("Authorization", "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDateReq)))
                .andExpect(status().isBadRequest());

        // 3. Add Item dynamically & Recalculate Subtotal
        CreateQuoteItemRequest item3 = new CreateQuoteItemRequest("Mounting Structures", 1, new BigDecimal("500.00"));
        mockMvc.perform(post("/api/quotes/" + quoteId + "/items")
                        .header("Authorization", "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(item3)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subtotal").value(500.00));

        // Verify quote updated total
        mockMvc.perform(get("/api/quotes/" + quoteId)
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(3350.00)); // 2850 + 500 = 3350

        // 4. Update Quote Item
        Long itemId = quoteItemRepository.findByQuoteId(quoteId).get(0).getId();
        UpdateQuoteItemRequest updateItemReq = new UpdateQuoteItemRequest("Inverter 5kW Premium", 2, new BigDecimal("1500.00"));

        mockMvc.perform(put("/api/quotes/" + quoteId + "/items/" + itemId)
                        .header("Authorization", "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateItemReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subtotal").value(3000.00));

        // 5. Delete Quote Item
        mockMvc.perform(delete("/api/quotes/" + quoteId + "/items/" + itemId)
                        .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void invoiceUniqueNumberAndCustomerValidation() throws Exception {
        // 1. Create Invoice with unique number
        CreateInvoiceRequest invReq = new CreateInvoiceRequest();
        invReq.setNumber("INV-2026-000001");
        invReq.setCustomerId(testCustomer.getId());
        invReq.setProjectId(testProject.getId());
        invReq.setAmount(new BigDecimal("10000.00"));
        invReq.setIssueDate(LocalDate.now());

        mockMvc.perform(post("/api/invoices")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.number").value("INV-2026-000001"))
                .andExpect(jsonPath("$.status").value("ISSUED"));

        // 2. Duplicate Invoice Number -> 409 Conflict
        mockMvc.perform(post("/api/invoices")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invReq)))
                .andExpect(status().isConflict());

        // 3. Non-existent Customer -> 404
        CreateInvoiceRequest noCustReq = new CreateInvoiceRequest();
        noCustReq.setCustomerId(99999L);
        noCustReq.setAmount(new BigDecimal("5000.00"));

        mockMvc.perform(post("/api/invoices")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(noCustReq)))
                .andExpect(status().isNotFound());
    }

    @Test
    void paymentRegistrationOverpaymentPreventionAndInvoiceStatusCalculations() throws Exception {
        // Create invoice of 10,000
        CreateInvoiceRequest invReq = new CreateInvoiceRequest();
        invReq.setCustomerId(testCustomer.getId());
        invReq.setAmount(new BigDecimal("10000.00"));
        invReq.setStatus(InvoiceStatus.ISSUED);

        String invStr = mockMvc.perform(post("/api/invoices")
                        .header("Authorization", "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invReq)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long invoiceId = objectMapper.readTree(invStr).get("id").asLong();

        // 1. Invalid Payment Amount (<= 0) -> 400
        CreatePaymentRequest zeroPayReq = new CreatePaymentRequest(BigDecimal.ZERO, PaymentMethod.CASH, null);
        mockMvc.perform(post("/api/invoices/" + invoiceId + "/payments")
                        .header("Authorization", "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(zeroPayReq)))
                .andExpect(status().isBadRequest());

        // 2. Partial Payment (4,000) -> Invoice becomes PARTIALLY_PAID
        CreatePaymentRequest pay1 = new CreatePaymentRequest(new BigDecimal("4000.00"), PaymentMethod.BANK_TRANSFER, null);
        mockMvc.perform(post("/api/invoices/" + invoiceId + "/payments")
                        .header("Authorization", "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pay1)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value(4000.00));

        mockMvc.perform(get("/api/invoices/" + invoiceId)
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PARTIALLY_PAID"))
                .andExpect(jsonPath("$.paidAmount").value(4000.00))
                .andExpect(jsonPath("$.remainingAmount").value(6000.00));

        // 3. Overpayment Attempt (7,000 when remaining is 6,000) -> 400 Bad Request
        CreatePaymentRequest overpayReq = new CreatePaymentRequest(new BigDecimal("7000.00"), PaymentMethod.CREDIT_CARD, null);
        mockMvc.perform(post("/api/invoices/" + invoiceId + "/payments")
                        .header("Authorization", "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(overpayReq)))
                .andExpect(status().isBadRequest());

        // 4. Complete Remaining Payment (6,000) -> Invoice becomes PAID
        CreatePaymentRequest pay2 = new CreatePaymentRequest(new BigDecimal("6000.00"), PaymentMethod.CREDIT_CARD, null);
        mockMvc.perform(post("/api/invoices/" + invoiceId + "/payments")
                        .header("Authorization", "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pay2)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/invoices/" + invoiceId)
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"))
                .andExpect(jsonPath("$.paidAmount").value(10000.00))
                .andExpect(jsonPath("$.remainingAmount").value(0.00));
    }

    @Test
    void expensesCrudFilteringAndSoftDeactivation() throws Exception {
        // 1. Create Expense
        CreateExpenseRequest req = new CreateExpenseRequest();
        req.setDescription("Solar inverter test equipment");
        req.setAmount(new BigDecimal("450.00"));
        req.setCategoryId(testCategory.getId());
        req.setExpenseDate(LocalDate.now());

        String expStr = mockMvc.perform(post("/api/expenses")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.description").value("Solar inverter test equipment"))
                .andExpect(jsonPath("$.categoryName").value("Solar Hardware"))
                .andReturn().getResponse().getContentAsString();

        Long expId = objectMapper.readTree(expStr).get("id").asLong();

        // 2. Filter expenses by Category & Search
        mockMvc.perform(get("/api/expenses?categoryId=" + testCategory.getId() + "&search=inverter")
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));

        // 3. Update Expense
        UpdateExpenseRequest updateReq = new UpdateExpenseRequest();
        updateReq.setDescription("Updated description");
        updateReq.setAmount(new BigDecimal("500.00"));
        updateReq.setCategoryId(testCategory.getId());

        mockMvc.perform(put("/api/expenses/" + expId)
                        .header("Authorization", "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(500.00));

        // 4. Soft Delete Expense
        mockMvc.perform(delete("/api/expenses/" + expId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        Expense dbExp = expenseRepository.findById(expId).orElseThrow();
        assertFalse(dbExp.isActive());
    }

    @Test
    void employeeCannotPerformRestrictedFinancialOperationsShouldReturn403() throws Exception {
        CreateSaleRequest saleReq = new CreateSaleRequest();
        saleReq.setCustomerId(testCustomer.getId());
        saleReq.setAmount(new BigDecimal("1000.00"));
        saleReq.setStatus(SaleStatus.PENDING);

        mockMvc.perform(post("/api/sales")
                        .header("Authorization", "Bearer " + employeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(saleReq)))
                .andExpect(status().isForbidden());

        CreateInvoiceRequest invReq = new CreateInvoiceRequest();
        invReq.setCustomerId(testCustomer.getId());
        invReq.setAmount(new BigDecimal("1000.00"));

        mockMvc.perform(post("/api/invoices")
                        .header("Authorization", "Bearer " + employeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invReq)))
                .andExpect(status().isForbidden());
    }
}
