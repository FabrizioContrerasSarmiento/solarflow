package com.solarflow.backend.inventory;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.solarflow.backend.config.JwtTokenProvider;
import com.solarflow.backend.dto.category.CreateCategoryRequest;
import com.solarflow.backend.dto.category.UpdateCategoryRequest;
import com.solarflow.backend.dto.inventory.CreateInventoryMovementRequest;
import com.solarflow.backend.dto.product.CreateProductRequest;
import com.solarflow.backend.dto.product.UpdateProductRequest;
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

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class InventoryModuleTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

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
    private InventoryMovementRepository inventoryMovementRepository;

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
    private Category testCategory;
    private Product testProduct;
    private Project testProject;
    private User adminUser;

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

        adminUser = userRepository.save(new User("Admin Inv", "admin.inv@solarflow.com", passwordEncoder.encode("password"), UserRole.ADMIN));
        User manager = userRepository.save(new User("Manager Inv", "manager.inv@solarflow.com", passwordEncoder.encode("password"), UserRole.MANAGER));
        User employee = userRepository.save(new User("Employee Inv", "employee.inv@solarflow.com", passwordEncoder.encode("password"), UserRole.EMPLOYEE));

        adminToken = jwtTokenProvider.generateToken(adminUser);
        managerToken = jwtTokenProvider.generateToken(manager);
        employeeToken = jwtTokenProvider.generateToken(employee);

        testCategory = categoryRepository.save(new Category("Paneles Solares", "Paneles fotovoltaicos de alta eficiencia"));

        testProduct = new Product("Panel Monocristalino 450W", "Panel solar 450W Tier 1", "PAN-450W", new BigDecimal("199.99"), 20, 5, testCategory);
        testProduct = productRepository.save(testProduct);

        Customer customer = customerRepository.save(new Customer("Cliente Inv", "inv@cliente.com", "123456789", "Tax ID 123", "Calle Solar 123"));
        testProject = projectRepository.save(new Project("Proyecto Solar Test", "Instalación en techo", ProjectStatus.PLANNED, LocalDate.now(), LocalDate.now().plusDays(10), customer, adminUser));
    }

    // ----------------------------------------------------
    // CATEGORY TESTS
    // ----------------------------------------------------

    @Test
    void createCategoryShouldReturn201Created() throws Exception {
        CreateCategoryRequest req = new CreateCategoryRequest("Inversores", "Inversores de corriente AC/DC");

        mockMvc.perform(post("/api/categories")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Inversores"))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void createDuplicateCategoryNameShouldReturn409Conflict() throws Exception {
        CreateCategoryRequest req = new CreateCategoryRequest("Paneles Solares", "Duplicado");

        mockMvc.perform(post("/api/categories")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict());
    }

    @Test
    void softDeleteCategoryShouldMarkActiveFalse() throws Exception {
        mockMvc.perform(delete("/api/categories/" + testCategory.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        Category dbCat = categoryRepository.findById(testCategory.getId()).orElseThrow();
        assertFalse(dbCat.isActive());
    }

    // ----------------------------------------------------
    // PRODUCT TESTS
    // ----------------------------------------------------

    @Test
    void createProductShouldReturn201Created() throws Exception {
        CreateProductRequest req = new CreateProductRequest();
        req.setName("Inversor Híbrido 5kW");
        req.setDescription("Inversor solar 5kW");
        req.setSku("INV-5KW");
        req.setPrice(new BigDecimal("899.00"));
        req.setStock(15);
        req.setMinimumStock(3);
        req.setCategoryId(testCategory.getId());

        mockMvc.perform(post("/api/products")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Inversor Híbrido 5kW"))
                .andExpect(jsonPath("$.lowStock").value(false));
    }

    @Test
    void getProductStockEndpointShouldReturnStockDetails() throws Exception {
        mockMvc.perform(get("/api/products/" + testProduct.getId() + "/stock")
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(testProduct.getId()))
                .andExpect(jsonPath("$.stock").value(20))
                .andExpect(jsonPath("$.minimumStock").value(5))
                .andExpect(jsonPath("$.lowStock").value(false));
    }

    @Test
    void softDeleteProductShouldMarkActiveFalse() throws Exception {
        mockMvc.perform(delete("/api/products/" + testProduct.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        Product dbProd = productRepository.findById(testProduct.getId()).orElseThrow();
        assertFalse(dbProd.isActive());
    }

    // ----------------------------------------------------
    // INVENTORY MOVEMENT TESTS
    // ----------------------------------------------------

    @Test
    void inventoryInMovementShouldIncrementStock() throws Exception {
        CreateInventoryMovementRequest req = new CreateInventoryMovementRequest(
                testProduct.getId(),
                10,
                InventoryMovementType.IN,
                null,
                "Compra nueva de stock"
        );

        mockMvc.perform(post("/api/inventory/in")
                        .header("Authorization", "Bearer " + employeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.previousStock").value(20))
                .andExpect(jsonPath("$.newStock").value(30))
                .andExpect(jsonPath("$.quantity").value(10))
                .andExpect(jsonPath("$.type").value("IN"));

        Product dbProd = productRepository.findById(testProduct.getId()).orElseThrow();
        assertEquals(30, dbProd.getStock());
    }

    @Test
    void inventoryOutMovementShouldDecrementStock() throws Exception {
        CreateInventoryMovementRequest req = new CreateInventoryMovementRequest(
                testProduct.getId(),
                5,
                InventoryMovementType.OUT,
                testProject.getId(),
                "Salida para instalación de proyecto"
        );

        mockMvc.perform(post("/api/inventory/out")
                        .header("Authorization", "Bearer " + employeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.previousStock").value(20))
                .andExpect(jsonPath("$.newStock").value(15))
                .andExpect(jsonPath("$.quantity").value(5))
                .andExpect(jsonPath("$.projectId").value(testProject.getId()));

        Product dbProd = productRepository.findById(testProduct.getId()).orElseThrow();
        assertEquals(15, dbProd.getStock());
    }

    @Test
    void inventoryOutExceedingStockShouldReturn409Conflict() throws Exception {
        CreateInventoryMovementRequest req = new CreateInventoryMovementRequest(
                testProduct.getId(),
                50, // Exceeds available stock (20)
                InventoryMovementType.OUT,
                null,
                "Intento de salida excesiva"
        );

        mockMvc.perform(post("/api/inventory/out")
                        .header("Authorization", "Bearer " + employeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict());

        // Stock remains unchanged
        Product dbProd = productRepository.findById(testProduct.getId()).orElseThrow();
        assertEquals(20, dbProd.getStock());
    }

    @Test
    void inventoryAdjustmentShouldSetExactStock() throws Exception {
        CreateInventoryMovementRequest req = new CreateInventoryMovementRequest(
                testProduct.getId(),
                8, // Set new stock to exactly 8
                InventoryMovementType.ADJUSTMENT,
                null,
                "Ajuste físico de inventario por auditoría"
        );

        mockMvc.perform(post("/api/inventory/adjustment")
                        .header("Authorization", "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.previousStock").value(20))
                .andExpect(jsonPath("$.newStock").value(8))
                .andExpect(jsonPath("$.type").value("ADJUSTMENT"));

        Product dbProd = productRepository.findById(testProduct.getId()).orElseThrow();
        assertEquals(8, dbProd.getStock());
    }

    @Test
    void inventoryMovementOnInactiveProductShouldFail() throws Exception {
        testProduct.setActive(false);
        productRepository.save(testProduct);

        CreateInventoryMovementRequest req = new CreateInventoryMovementRequest(
                testProduct.getId(),
                5,
                InventoryMovementType.IN,
                null,
                "Intento en producto inactivo"
        );

        mockMvc.perform(post("/api/inventory/in")
                        .header("Authorization", "Bearer " + employeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict());
    }

    @Test
    void lowStockEndpointShouldReturnProductsWithStockLessThanOrEqualToMinimum() throws Exception {
        // Set stock to 3 (minimumStock is 5)
        testProduct.setStock(3);
        productRepository.save(testProduct);

        mockMvc.perform(get("/api/inventory/low-stock")
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(testProduct.getId()))
                .andExpect(jsonPath("$.content[0].lowStock").value(true));
    }

    @Test
    void productMovementsHistoryShouldReturnOrderedMovements() throws Exception {
        // Perform 2 movements
        CreateInventoryMovementRequest req1 = new CreateInventoryMovementRequest(testProduct.getId(), 5, InventoryMovementType.IN, null, "Entrada 1");
        CreateInventoryMovementRequest req2 = new CreateInventoryMovementRequest(testProduct.getId(), 2, InventoryMovementType.OUT, null, "Salida 1");

        mockMvc.perform(post("/api/inventory/in")
                .header("Authorization", "Bearer " + employeeToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req1)));

        mockMvc.perform(post("/api/inventory/out")
                .header("Authorization", "Bearer " + employeeToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req2)));

        mockMvc.perform(get("/api/inventory/products/" + testProduct.getId() + "/movements")
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)));
    }

    // ----------------------------------------------------
    // SECURITY & ROLE TESTS
    // ----------------------------------------------------

    @Test
    void unauthenticatedInventoryRequestShouldReturn401() throws Exception {
        mockMvc.perform(get("/api/inventory/movements"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void employeeCannotPerformAdjustmentMovementShouldReturn403() throws Exception {
        CreateInventoryMovementRequest req = new CreateInventoryMovementRequest(
                testProduct.getId(),
                10,
                InventoryMovementType.ADJUSTMENT,
                null,
                "Intento de ajuste por empleado"
        );

        mockMvc.perform(post("/api/inventory/adjustment")
                        .header("Authorization", "Bearer " + employeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }
}
