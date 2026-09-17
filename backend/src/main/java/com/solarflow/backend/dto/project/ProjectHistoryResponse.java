package com.solarflow.backend.dto.project;

import com.solarflow.backend.dto.material.ProjectMaterialResponse;
import com.solarflow.backend.entity.ProjectStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class ProjectHistoryResponse {

    private Long projectId;
    private String projectName;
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
    private int totalMaterialsCount;
    private List<ProjectMaterialResponse> materials;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ProjectHistoryResponse() {}

    public ProjectHistoryResponse(Long projectId, String projectName, String description, ProjectStatus status, Integer progress, LocalDate startDate, LocalDate estimatedEndDate, String installationAddress, String installationNotes, Long customerId, String customerName, Long responsibleUserId, String responsibleUserName, int totalMaterialsCount, List<ProjectMaterialResponse> materials, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.projectId = projectId;
        this.projectName = projectName;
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
        this.totalMaterialsCount = totalMaterialsCount;
        this.materials = materials;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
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

    public int getTotalMaterialsCount() {
        return totalMaterialsCount;
    }

    public void setTotalMaterialsCount(int totalMaterialsCount) {
        this.totalMaterialsCount = totalMaterialsCount;
    }

    public List<ProjectMaterialResponse> getMaterials() {
        return materials;
    }

    public void setMaterials(List<ProjectMaterialResponse> materials) {
        this.materials = materials;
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

