package com.solarflow.backend.dto.project;

import com.solarflow.backend.entity.Project;
import com.solarflow.backend.entity.ProjectStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ProjectResponse {

    private Long id;
    private String name;
    private String description;
    private ProjectStatus status;
    private Integer progress;
    private LocalDate startDate;
    private LocalDate estimatedEndDate;
    private String installationAddress;
    private String installationNotes;
    private Long customerId;
    private String customerName;
    private Long responsibleUserId;
    private String responsibleUserName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ProjectResponse() {}

    public ProjectResponse(Long id, String name, String description, ProjectStatus status, Integer progress, LocalDate startDate, LocalDate estimatedEndDate, String installationAddress, String installationNotes, Long customerId, String customerName, Long responsibleUserId, String responsibleUserName, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.status = status;
        this.progress = progress;
        this.startDate = startDate;
        this.estimatedEndDate = estimatedEndDate;
        this.installationAddress = installationAddress;
        this.installationNotes = installationNotes;
        this.customerId = customerId;
        this.customerName = customerName;
        this.responsibleUserId = responsibleUserId;
        this.responsibleUserName = responsibleUserName;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static ProjectResponse fromEntity(Project project) {
        if (project == null) return null;
        Long custId = project.getCustomer() != null ? project.getCustomer().getId() : null;
        String custName = project.getCustomer() != null ? project.getCustomer().getName() : null;
        Long respId = project.getResponsibleUser() != null ? project.getResponsibleUser().getId() : null;
        String respName = project.getResponsibleUser() != null ? project.getResponsibleUser().getName() : null;

        return new ProjectResponse(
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
                project.getCreatedAt(),
                project.getUpdatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public Integer getProgress() {
        return progress;
    }

    public void setProgress(Integer progress) {
        this.progress = progress;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEstimatedEndDate() {
        return estimatedEndDate;
    }

    public void setEstimatedEndDate(LocalDate estimatedEndDate) {
        this.estimatedEndDate = estimatedEndDate;
    }

    public String getInstallationAddress() {
        return installationAddress;
    }

    public void setInstallationAddress(String installationAddress) {
        this.installationAddress = installationAddress;
    }

    public String getInstallationNotes() {
        return installationNotes;
    }

    public void setInstallationNotes(String installationNotes) {
        this.installationNotes = installationNotes;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public Long getResponsibleUserId() {
        return responsibleUserId;
    }

    public void setResponsibleUserId(Long responsibleUserId) {
        this.responsibleUserId = responsibleUserId;
    }

    public String getResponsibleUserName() {
        return responsibleUserName;
    }

    public void setResponsibleUserName(String responsibleUserName) {
        this.responsibleUserName = responsibleUserName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
