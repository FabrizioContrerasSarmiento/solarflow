package com.solarflow.backend.webhook.dto;

import java.time.Instant;

public class ProjectCompletedData {
    private Long projectId;
    private Long customerId;
    private String name;
    private String completedAt;
    private String status;

    public ProjectCompletedData() {}

    public ProjectCompletedData(Long projectId, Long customerId, String name, String status) {
        this.projectId = projectId;
        this.customerId = customerId;
        this.name = name;
        this.completedAt = Instant.now().toString();
        this.status = status;
    }

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCompletedAt() { return completedAt; }
    public void setCompletedAt(String completedAt) { this.completedAt = completedAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

