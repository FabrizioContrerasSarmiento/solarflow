package com.solarflow.backend.webhook.dto;

import java.time.LocalDateTime;

public class ProjectCreatedData {
    private Long projectId;
    private Long customerId;
    private String name;
    private String status;
    private Integer progress;
    private String address;
    private LocalDateTime createdAt;

    public ProjectCreatedData() {}

    public ProjectCreatedData(Long projectId, Long customerId, String name, String status, Integer progress, String address, LocalDateTime createdAt) {
        this.projectId = projectId;
        this.customerId = customerId;
        this.name = name;
        this.status = status;
        this.progress = progress;
        this.address = address;
        this.createdAt = createdAt;
    }

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getProgress() { return progress; }
    public void setProgress(Integer progress) { this.progress = progress; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

