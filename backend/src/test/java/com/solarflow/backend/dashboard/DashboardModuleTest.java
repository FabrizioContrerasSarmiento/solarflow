package com.solarflow.backend.dashboard;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.solarflow.backend.config.JwtTokenProvider;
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

import java.util.TimeZone;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DashboardModuleTest {

    static {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private InventoryMovementRepository inventoryMovementRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private QuoteItemRepository quoteItemRepository;

    @Autowired
    private QuoteRepository quoteRepository;

    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private ProjectMaterialRepository projectMaterialRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CustomerRepository customerRepository;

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
    private Project activeProject;
    private Project completedProject;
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

        User adminUser = userRepository.save(new User("Admin Dash", "admin.dash@solarflow.com", passwordEncoder.encode("password"), UserRole.ADMIN));
        User managerUser = userRepository.save(new User("Manager Dash", "manager.dash@solarflow.com", passwordEncoder.encode("password"), UserRole.MANAGER));
        User employeeUser = userRepository.save(new User("Employee Dash", "employee.dash@solarflow.com", passwordEncoder.encode("password"), UserRole.EMPLOYEE));

        adminToken = jwtTokenProvider.generateToken(adminUser);
        managerToken = jwtTokenProvider.generateToken(managerUser);
        employeeToken = jwtTokenProvider.generateToken(employeeUser);

        testCustomer = customerRepository.save(new Customer("Cliente Dash", "dash@cliente.com", "123456", "Tax 999", "Av Principal 100"));

        activeProject = projectRepository.save(new Project("Proyecto Activo", "Instalación en curso", ProjectStatus.IN_PROGRESS, LocalDate.now(), LocalDate.now().plusDays(30), testCustomer, adminUser));
        completedProject = projectRepository.save(new Project("Proyecto Completado", "Instalación finalizada", ProjectStatus.COMPLETED, LocalDate.now().minusDays(30), LocalDate.now().minusDays(5), testCustomer, adminUser));

        testCategory = categoryRepository.save(new Category("Accesorios", "Accesorios de montaje"));
        Product lowStockProd = new Product("Conector MC4", "Conector solar", "MC4-001", new BigDecimal("5.00"), 2, 10, testCategory);
        productRepository.save(lowStockProd);

        Product normalStockProd = new Product("Cable Solar 6mm", "Cable de cobre 6mm", "CBL-6MM", new BigDecimal("2.50"), 100, 20, testCategory);
        productRepository.save(normalStockProd);
    }

    @Test
    void emptyDatasetSummaryShouldReturnZeroValues() throws Exception {
        mockMvc.perform(get("/api/dashboard/summary")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalIncome").value(0.00))
                .andExpect(jsonPath("$.totalExpenses").value(0.00))
                .andExpect(jsonPath("$.balance").value(0.00))
                .andExpect(jsonPath("$.totalCustomers").value(1))
                .andExpect(jsonPath("$.activeProjects").value(1))
                .andExpect(jsonPath("$.completedProjects").value(1))
                .andExpect(jsonPath("$.lowStockProducts").value(1));
    }

    @Test
    void dashboardSummaryShouldCalculateFinancialMetricsCorrectly() throws Exception {
        // Create 2 Sales: 1000.00 and 500.00
        Sale sale1 = saleRepository.save(new Sale(testCustomer, activeProject, new BigDecimal("1000.00"), SaleStatus.CONFIRMED, LocalDateTime.now()));
        Sale sale2 = saleRepository.save(new Sale(testCustomer, completedProject, new BigDecimal("500.00"), SaleStatus.CONFIRMED, LocalDateTime.now()));

        // Create Invoices and Payments
        Invoice inv1 = invoiceRepository.save(new Invoice("INV-DASH-001", testCustomer, activeProject, sale1, new BigDecimal("1000.00"), InvoiceStatus.ISSUED, LocalDate.now(), LocalDate.now().plusDays(15)));
        paymentRepository.save(new Payment(inv1, new BigDecimal("600.00"), LocalDateTime.now(), PaymentMethod.BANK_TRANSFER, PaymentStatus.COMPLETED));

        // Expense: 300.00
        expenseRepository.save(new Expense("Compra de conectores", new BigDecimal("300.00"), testCategory, LocalDate.now()));

        mockMvc.perform(get("/api/dashboard/summary")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalIncome").value(600.00))
                .andExpect(jsonPath("$.totalExpenses").value(300.00))
                .andExpect(jsonPath("$.balance").value(300.00))
                .andExpect(jsonPath("$.pendingPayments").value(400.00)) // 1000 - 600
                .andExpect(jsonPath("$.totalCustomers").value(1))
                .andExpect(jsonPath("$.activeProjects").value(1))
                .andExpect(jsonPath("$.completedProjects").value(1))
                .andExpect(jsonPath("$.lowStockProducts").value(1));
    }

    @Test
    void getRecentSalesShouldReturnOrderedSalesWithLimit() throws Exception {
        saleRepository.save(new Sale(testCustomer, activeProject, new BigDecimal("100.00"), SaleStatus.CONFIRMED, LocalDateTime.now().minusDays(3)));
        saleRepository.save(new Sale(testCustomer, activeProject, new BigDecimal("200.00"), SaleStatus.CONFIRMED, LocalDateTime.now().minusDays(1)));
        saleRepository.save(new Sale(testCustomer, activeProject, new BigDecimal("300.00"), SaleStatus.CONFIRMED, LocalDateTime.now()));

        mockMvc.perform(get("/api/dashboard/recent-sales?limit=2")
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].amount").value(300.00))
                .andExpect(jsonPath("$[1].amount").value(200.00));
    }

    @Test
    void getProjectsByStatusShouldGroupAllStatuses() throws Exception {
        mockMvc.perform(get("/api/dashboard/projects-by-status")
                        .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5))); // PLANNED, IN_PROGRESS, PAUSED, COMPLETED, CANCELLED
    }

    @Test
    void getSalesSummaryShouldGroupByPeriod() throws Exception {
        saleRepository.save(new Sale(testCustomer, activeProject, new BigDecimal("500.00"), SaleStatus.CONFIRMED, LocalDateTime.now()));

        mockMvc.perform(get("/api/dashboard/sales-summary?period=MONTH")
                        .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].total").value(500.00))
                .andExpect(jsonPath("$[0].count").value(1));
    }

    @Test
    void getFullDashboardShouldReturnUnifiedResponse() throws Exception {
        mockMvc.perform(get("/api/dashboard")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary").exists())
                .andExpect(jsonPath("$.recentSales").exists())
                .andExpect(jsonPath("$.projectsByStatus").exists())
                .andExpect(jsonPath("$.salesSummary").exists());
    }

    @Test
    void unauthenticatedDashboardRequestShouldReturn401() throws Exception {
        mockMvc.perform(get("/api/dashboard/summary"))
                .andExpect(status().isUnauthorized());
    }
}
