package com.solarflow.backend.project;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.solarflow.backend.config.JwtTokenProvider;
import com.solarflow.backend.dto.auth.LoginRequest;
import com.solarflow.backend.dto.material.AddProjectMaterialRequest;
import com.solarflow.backend.dto.material.UpdateProjectMaterialRequest;
import com.solarflow.backend.dto.project.CreateProjectRequest;
import com.solarflow.backend.dto.project.UpdateProjectRequest;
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
class ProjectModuleTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private ProjectMaterialRepository projectMaterialRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private CustomerRepository customerRepository;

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
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    private String adminToken;
    private String managerToken;
    private String employeeToken;
    private Customer testCustomer;
    private User testUser;
    private Product testProduct;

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

        User admin = userRepository.save(new User("Admin User", "admin.proj@solarflow.com", passwordEncoder.encode("password"), UserRole.ADMIN));
        User manager = userRepository.save(new User("Manager User", "manager.proj@solarflow.com", passwordEncoder.encode("password"), UserRole.MANAGER));
        User employee = userRepository.save(new User("Employee User", "employee.proj@solarflow.com", passwordEncoder.encode("password"), UserRole.EMPLOYEE));

        adminToken = jwtTokenProvider.generateToken(admin);
        managerToken = jwtTokenProvider.generateToken(manager);
        employeeToken = jwtTokenProvider.generateToken(employee);

        testCustomer = customerRepository.save(new Customer("Acme Solar", "acme@solar.com", "112233", "Street 1", "TAX-ACME"));
        testUser = admin;
        testProduct = productRepository.save(new Product("Solar Panel 400W", "Monocrystalline panel", "PNL-400W", new BigDecimal("199.99"), 50, 10, null));
    }

    @Test
    void healthAndLoginShouldContinueWorking() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        LoginRequest loginRequest = new LoginRequest("admin.proj@solarflow.com", "password");
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }

    @Test
    void unauthenticatedRequestShouldReturn401() throws Exception {
        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createProjectWithValidDataShouldReturn201() throws Exception {
        CreateProjectRequest request = new CreateProjectRequest();
        request.setName("Solar Installation Park A");
        request.setDescription("50kW commercial solar installation");
        request.setStatus(ProjectStatus.PLANNED);
        request.setProgress(10);
        request.setStartDate(LocalDate.now());
        request.setEstimatedEndDate(LocalDate.now().plusDays(30));
        request.setInstallationAddress("Av. Solar 100");
        request.setInstallationNotes("Roof access via south stairs");
        request.setCustomerId(testCustomer.getId());
        request.setResponsibleUserId(testUser.getId());

        mockMvc.perform(post("/api/projects")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Solar Installation Park A"))
                .andExpect(jsonPath("$.progress").value(10))
                .andExpect(jsonPath("$.status").value("PLANNED"))
                .andExpect(jsonPath("$.customerName").value("Acme Solar"));
    }

    @Test
    void createProjectWithInvalidDataOrNonExistentReferencesShouldReturn400Or404() throws Exception {
        // Invalid blank name -> 400
        CreateProjectRequest invalidReq = new CreateProjectRequest();
        invalidReq.setName("");
        invalidReq.setStatus(ProjectStatus.PLANNED);
        invalidReq.setCustomerId(testCustomer.getId());

        mockMvc.perform(post("/api/projects")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidReq)))
                .andExpect(status().isBadRequest());

        // Non-existent Customer -> 404
        CreateProjectRequest noCustReq = new CreateProjectRequest();
        noCustReq.setName("Valid Project");
        noCustReq.setStatus(ProjectStatus.PLANNED);
        noCustReq.setCustomerId(99999L);

        mockMvc.perform(post("/api/projects")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(noCustReq)))
                .andExpect(status().isNotFound());

        // Non-existent User -> 404
        CreateProjectRequest noUserReq = new CreateProjectRequest();
        noUserReq.setName("Valid Project 2");
        noUserReq.setStatus(ProjectStatus.PLANNED);
        noUserReq.setCustomerId(testCustomer.getId());
        noUserReq.setResponsibleUserId(88888L);

        mockMvc.perform(post("/api/projects")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(noUserReq)))
                .andExpect(status().isNotFound());
    }

    @Test
    void getProjectByIdExistingAndNonExisting() throws Exception {
        Project project = projectRepository.save(new Project("Project One", "Desc One", ProjectStatus.IN_PROGRESS, LocalDate.now(), LocalDate.now().plusDays(10), testCustomer, testUser));

        mockMvc.perform(get("/api/projects/" + project.getId())
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(project.getId()))
                .andExpect(jsonPath("$.name").value("Project One"));

        mockMvc.perform(get("/api/projects/99999")
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void listProjectsWithPaginationSearchFilterSort() throws Exception {
        Project p1 = projectRepository.save(new Project("Solar Rooftop 1", "Residential rooftop", ProjectStatus.IN_PROGRESS, LocalDate.now(), LocalDate.now().plusDays(5), testCustomer, testUser));
        Project p2 = projectRepository.save(new Project("Ground Mount 2", "Ground solar array", ProjectStatus.COMPLETED, LocalDate.now(), LocalDate.now().plusDays(10), testCustomer, testUser));

        // Pagination
        mockMvc.perform(get("/api/projects?page=0&size=1")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.totalElements").value(2));

        // Filter by Status = COMPLETED
        mockMvc.perform(get("/api/projects?status=COMPLETED")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Ground Mount 2"));

        // Filter by Customer ID
        mockMvc.perform(get("/api/projects?customerId=" + testCustomer.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));

        // Filter by Responsible User ID
        mockMvc.perform(get("/api/projects?responsibleUserId=" + testUser.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));

        // Search term
        mockMvc.perform(get("/api/projects?search=rooftop")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Solar Rooftop 1"));
    }

    @Test
    void updateProjectAndStatusAndProgressRules() throws Exception {
        Project project = projectRepository.save(new Project("Initial Name", "Initial Desc", ProjectStatus.PLANNED, LocalDate.now(), LocalDate.now().plusDays(15), testCustomer, testUser));

        // Update basic info
        UpdateProjectRequest updateReq = new UpdateProjectRequest();
        updateReq.setName("Updated Project Name");
        updateReq.setDescription("Updated Desc");
        updateReq.setStatus(ProjectStatus.IN_PROGRESS);
        updateReq.setProgress(25);
        updateReq.setCustomerId(testCustomer.getId());
        updateReq.setResponsibleUserId(testUser.getId());

        mockMvc.perform(put("/api/projects/" + project.getId())
                        .header("Authorization", "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Project Name"))
                .andExpect(jsonPath("$.progress").value(25))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        // Update progress via PATCH
        mockMvc.perform(patch("/api/projects/" + project.getId() + "/progress?progress=75")
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.progress").value(75));

        // Progress set to 100 auto-completes project
        mockMvc.perform(patch("/api/projects/" + project.getId() + "/progress?progress=100")
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.progress").value(100))
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        // Change status to COMPLETED via PATCH forces progress 100
        mockMvc.perform(patch("/api/projects/" + project.getId() + "/status?status=COMPLETED")
                        .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.progress").value(100));

        // Invalid progress (>100) returns 400
        mockMvc.perform(patch("/api/projects/" + project.getId() + "/progress?progress=150")
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isBadRequest());
    }

    @Test
    void projectMaterialsCRUDOperations() throws Exception {
        Project project = projectRepository.save(new Project("Solar Farm Material Test", "Desc", ProjectStatus.IN_PROGRESS, LocalDate.now(), LocalDate.now().plusDays(20), testCustomer, testUser));

        // 1. Add Material (201 Created)
        AddProjectMaterialRequest addReq = new AddProjectMaterialRequest(testProduct.getId(), 20, "Panel shipment A");
        String addResp = mockMvc.perform(post("/api/projects/" + project.getId() + "/materials")
                        .header("Authorization", "Bearer " + employeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(addReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.productName").value("Solar Panel 400W"))
                .andExpect(jsonPath("$.quantity").value(20))
                .andReturn().getResponse().getContentAsString();

        Long materialId = objectMapper.readTree(addResp).get("id").asLong();

        // 2. Get Materials List
        mockMvc.perform(get("/api/projects/" + project.getId() + "/materials")
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].quantity").value(20));

        // 3. Update Material Quantity
        UpdateProjectMaterialRequest updateReq = new UpdateProjectMaterialRequest(25, "Increased quantity");
        mockMvc.perform(put("/api/projects/" + project.getId() + "/materials/" + materialId)
                        .header("Authorization", "Bearer " + employeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(25))
                .andExpect(jsonPath("$.notes").value("Increased quantity"));

        // 4. Invalid Quantity (<= 0) -> 400
        UpdateProjectMaterialRequest invalidReq = new UpdateProjectMaterialRequest(0, "Invalid zero");
        mockMvc.perform(put("/api/projects/" + project.getId() + "/materials/" + materialId)
                        .header("Authorization", "Bearer " + employeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidReq)))
                .andExpect(status().isBadRequest());

        // 5. Delete Material (204 No Content)
        mockMvc.perform(delete("/api/projects/" + project.getId() + "/materials/" + materialId)
                        .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/projects/" + project.getId() + "/materials")
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getProjectHistoryShouldReturnFullSummary() throws Exception {
        Project project = projectRepository.save(new Project("History Project", "Full history test", ProjectStatus.IN_PROGRESS, LocalDate.now(), LocalDate.now().plusDays(10), testCustomer, testUser));

        projectMaterialRepository.save(new ProjectMaterial(project, testProduct, 10, "Initial batch"));

        mockMvc.perform(get("/api/projects/" + project.getId() + "/history")
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId").value(project.getId()))
                .andExpect(jsonPath("$.projectName").value("History Project"))
                .andExpect(jsonPath("$.totalMaterialsCount").value(1))
                .andExpect(jsonPath("$.materials[0].productName").value("Solar Panel 400W"));
    }

    @Test
    void employeeCannotDeleteProjectShouldReturn403() throws Exception {
        Project project = projectRepository.save(new Project("Protected Project", "Desc", ProjectStatus.PLANNED, LocalDate.now(), LocalDate.now().plusDays(5), testCustomer, testUser));

        mockMvc.perform(delete("/api/projects/" + project.getId())
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isForbidden());

        // ADMIN can delete
        mockMvc.perform(delete("/api/projects/" + project.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
    }
}

