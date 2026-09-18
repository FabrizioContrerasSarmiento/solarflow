package com.solarflow.backend.service;

import com.solarflow.backend.dto.material.AddProjectMaterialRequest;
import com.solarflow.backend.dto.material.ProjectMaterialResponse;
import com.solarflow.backend.dto.material.UpdateProjectMaterialRequest;
import com.solarflow.backend.dto.project.CreateProjectRequest;
import com.solarflow.backend.dto.project.ProjectHistoryResponse;
import com.solarflow.backend.dto.project.ProjectResponse;
import com.solarflow.backend.dto.project.UpdateProjectRequest;
import com.solarflow.backend.entity.*;
import com.solarflow.backend.exception.ResourceNotFoundException;
import com.solarflow.backend.repository.*;
import com.solarflow.backend.webhook.dto.ProjectCompletedData;
import com.solarflow.backend.webhook.dto.ProjectCreatedData;
import com.solarflow.backend.webhook.event.ProjectCompletedEvent;
import com.solarflow.backend.webhook.event.ProjectCreatedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final ProjectMaterialRepository projectMaterialRepository;
    private final ApplicationEventPublisher eventPublisher;

    public ProjectService(
            ProjectRepository projectRepository,
            CustomerRepository customerRepository,
            UserRepository userRepository,
            ProductRepository productRepository,
            ProjectMaterialRepository projectMaterialRepository,
            ApplicationEventPublisher eventPublisher) {
        this.projectRepository = projectRepository;
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.projectMaterialRepository = projectMaterialRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(readOnly = true)
    public Page<ProjectResponse> getAllProjects(ProjectStatus status, Long customerId, Long responsibleUserId, String search, Pageable pageable) {
        return projectRepository.findAllWithFilters(status, customerId, responsibleUserId, search, pageable)
                .map(ProjectResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(ProjectResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
        return ProjectResponse.fromEntity(project);
    }

    public ProjectResponse createProject(CreateProjectRequest request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + request.getCustomerId()));

        User responsibleUser = null;
        if (request.getResponsibleUserId() != null) {
            responsibleUser = userRepository.findById(request.getResponsibleUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.getResponsibleUserId()));
        }

        validateDates(request.getStartDate(), request.getEstimatedEndDate());
        validateProgress(request.getProgress());

        Project project = new Project();
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setStatus(request.getStatus());
        project.setStartDate(request.getStartDate());
        project.setEstimatedEndDate(request.getEstimatedEndDate());
        project.setInstallationAddress(request.getInstallationAddress());
        project.setInstallationNotes(request.getInstallationNotes());
        project.setCustomer(customer);
        project.setResponsibleUser(responsibleUser);

        if (request.getStatus() == ProjectStatus.COMPLETED) {
            project.setProgress(100);
        } else {
            project.setProgress(request.getProgress() != null ? request.getProgress() : 0);
        }

        Project saved = projectRepository.save(project);

        ProjectCreatedData createdData = new ProjectCreatedData(
                saved.getId(),
                saved.getCustomer() != null ? saved.getCustomer().getId() : null,
                saved.getName(),
                saved.getStatus() != null ? saved.getStatus().name() : null,
                saved.getProgress(),
                saved.getInstallationAddress(),
                saved.getCreatedAt()
        );
        eventPublisher.publishEvent(new ProjectCreatedEvent(createdData));

        if (saved.getStatus() == ProjectStatus.COMPLETED) {
            publishProjectCompletedEvent(saved);
        }

        return ProjectResponse.fromEntity(saved);
    }

    public ProjectResponse updateProject(Long id, UpdateProjectRequest request) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));

        ProjectStatus oldStatus = project.getStatus();

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + request.getCustomerId()));

        User responsibleUser = null;
        if (request.getResponsibleUserId() != null) {
            responsibleUser = userRepository.findById(request.getResponsibleUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.getResponsibleUserId()));
        }

        validateDates(request.getStartDate(), request.getEstimatedEndDate());
        validateProgress(request.getProgress());

        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setStatus(request.getStatus());
        project.setStartDate(request.getStartDate());
        project.setEstimatedEndDate(request.getEstimatedEndDate());
        project.setInstallationAddress(request.getInstallationAddress());
        project.setInstallationNotes(request.getInstallationNotes());
        project.setCustomer(customer);
        project.setResponsibleUser(responsibleUser);

        if (request.getStatus() == ProjectStatus.COMPLETED) {
            project.setProgress(100);
        } else if (request.getProgress() != null) {
            project.setProgress(request.getProgress());
        }

        Project updated = projectRepository.save(project);

        if (oldStatus != ProjectStatus.COMPLETED && updated.getStatus() == ProjectStatus.COMPLETED) {
            publishProjectCompletedEvent(updated);
        }

        return ProjectResponse.fromEntity(updated);
    }

    public ProjectResponse updateProjectStatus(Long id, ProjectStatus newStatus) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));

        ProjectStatus oldStatus = project.getStatus();

        project.setStatus(newStatus);
        if (newStatus == ProjectStatus.COMPLETED) {
            project.setProgress(100);
        }

        Project updated = projectRepository.save(project);

        if (oldStatus != ProjectStatus.COMPLETED && updated.getStatus() == ProjectStatus.COMPLETED) {
            publishProjectCompletedEvent(updated);
        }

        return ProjectResponse.fromEntity(updated);
    }

    public ProjectResponse updateProjectProgress(Long id, Integer progress) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));

        ProjectStatus oldStatus = project.getStatus();

        validateProgress(progress);

        if (project.getStatus() == ProjectStatus.CANCELLED) {
            throw new IllegalArgumentException("Cannot update progress of a CANCELLED project");
        }

        project.setProgress(progress);
        if (progress == 100) {
            project.setStatus(ProjectStatus.COMPLETED);
        }

        Project updated = projectRepository.save(project);

        if (oldStatus != ProjectStatus.COMPLETED && updated.getStatus() == ProjectStatus.COMPLETED) {
            publishProjectCompletedEvent(updated);
        }

        return ProjectResponse.fromEntity(updated);
    }

    private void publishProjectCompletedEvent(Project project) {
        ProjectCompletedData data = new ProjectCompletedData(
                project.getId(),
                project.getCustomer() != null ? project.getCustomer().getId() : null,
                project.getName(),
                project.getStatus() != null ? project.getStatus().name() : "COMPLETED"
        );
        eventPublisher.publishEvent(new ProjectCompletedEvent(data));
    }

    public void deleteProject(Long id) {
        if (!projectRepository.existsById(id)) {
            throw new ResourceNotFoundException("Project not found with id: " + id);
        }
        projectRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<ProjectMaterialResponse> getProjectMaterials(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project not found with id: " + projectId);
        }
        return projectMaterialRepository.findByProjectId(projectId).stream()
                .map(ProjectMaterialResponse::fromEntity)
                .toList();
    }

    public ProjectMaterialResponse addProjectMaterial(Long projectId, AddProjectMaterialRequest request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + request.getProductId()));

        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }

        ProjectMaterial material = new ProjectMaterial(project, product, request.getQuantity(), request.getNotes());
        ProjectMaterial saved = projectMaterialRepository.save(material);
        return ProjectMaterialResponse.fromEntity(saved);
    }

    public ProjectMaterialResponse updateProjectMaterial(Long projectId, Long materialId, UpdateProjectMaterialRequest request) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project not found with id: " + projectId);
        }

        ProjectMaterial material = projectMaterialRepository.findByIdAndProjectId(materialId, projectId)
                .orElseThrow(() -> new ResourceNotFoundException("ProjectMaterial not found with id: " + materialId + " for project: " + projectId));

        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }

        material.setQuantity(request.getQuantity());
        material.setNotes(request.getNotes());

        ProjectMaterial updated = projectMaterialRepository.save(material);
        return ProjectMaterialResponse.fromEntity(updated);
    }

    public void removeProjectMaterial(Long projectId, Long materialId) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project not found with id: " + projectId);
        }

        ProjectMaterial material = projectMaterialRepository.findByIdAndProjectId(materialId, projectId)
                .orElseThrow(() -> new ResourceNotFoundException("ProjectMaterial not found with id: " + materialId + " for project: " + projectId));

        projectMaterialRepository.delete(material);
    }

    @Transactional(readOnly = true)
    public ProjectHistoryResponse getProjectHistory(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        List<ProjectMaterialResponse> materials = projectMaterialRepository.findByProjectId(projectId).stream()
                .map(ProjectMaterialResponse::fromEntity)
                .toList();

        Long custId = project.getCustomer() != null ? project.getCustomer().getId() : null;
        String custName = project.getCustomer() != null ? project.getCustomer().getName() : null;
        Long respId = project.getResponsibleUser() != null ? project.getResponsibleUser().getId() : null;
        String respName = project.getResponsibleUser() != null ? project.getResponsibleUser().getName() : null;

        return new ProjectHistoryResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getStatus(),
                project.getProgress(),
                project.getStartDate(),
                project.getEstimatedEndDate(),
                project.getInstallationAddress(),
                project.getInstallationNotes(),
                custId,
                custName,
                respId,
                respName,
                materials.size(),
                materials,
                project.getCreatedAt(),
                project.getUpdatedAt()
        );
    }

    private void validateDates(java.time.LocalDate startDate, java.time.LocalDate estimatedEndDate) {
        if (startDate != null && estimatedEndDate != null && estimatedEndDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Estimated end date cannot be prior to start date");
        }
    }

    private void validateProgress(Integer progress) {
        if (progress != null && (progress < 0 || progress > 100)) {
            throw new IllegalArgumentException("Progress must be between 0 and 100");
        }
    }
}
