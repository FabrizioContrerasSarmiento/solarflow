package com.solarflow.backend.service;

import com.solarflow.backend.dto.project.CreateProjectRequest;
import com.solarflow.backend.dto.project.ProjectResponse;
import com.solarflow.backend.dto.project.UpdateProjectRequest;
import com.solarflow.backend.entity.Customer;
import com.solarflow.backend.entity.Project;
import com.solarflow.backend.entity.User;
import com.solarflow.backend.exception.ResourceNotFoundException;
import com.solarflow.backend.repository.CustomerRepository;
import com.solarflow.backend.repository.ProjectRepository;
import com.solarflow.backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;

    public ProjectService(ProjectRepository projectRepository, CustomerRepository customerRepository, UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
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

        Project project = new Project();
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setStatus(request.getStatus());
        project.setStartDate(request.getStartDate());
        project.setEstimatedEndDate(request.getEstimatedEndDate());
        project.setCustomer(customer);
        project.setResponsibleUser(responsibleUser);

        Project saved = projectRepository.save(project);
        return ProjectResponse.fromEntity(saved);
    }

    public ProjectResponse updateProject(Long id, UpdateProjectRequest request) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + request.getCustomerId()));

        User responsibleUser = null;
        if (request.getResponsibleUserId() != null) {
            responsibleUser = userRepository.findById(request.getResponsibleUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.getResponsibleUserId()));
        }

        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setStatus(request.getStatus());
        project.setStartDate(request.getStartDate());
        project.setEstimatedEndDate(request.getEstimatedEndDate());
        project.setCustomer(customer);
        project.setResponsibleUser(responsibleUser);

        Project updated = projectRepository.save(project);
        return ProjectResponse.fromEntity(updated);
    }

    public void deleteProject(Long id) {
        if (!projectRepository.existsById(id)) {
            throw new ResourceNotFoundException("Project not found with id: " + id);
        }
        projectRepository.deleteById(id);
    }
}

