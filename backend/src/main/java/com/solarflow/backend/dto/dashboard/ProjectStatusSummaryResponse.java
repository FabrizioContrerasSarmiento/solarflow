package com.solarflow.backend.dto.dashboard;

import com.solarflow.backend.entity.ProjectStatus;

public class ProjectStatusSummaryResponse {

    private ProjectStatus status;
    private long count;

    public ProjectStatusSummaryResponse() {}

    public ProjectStatusSummaryResponse(ProjectStatus status, long count) {
        this.status = status;
        this.count = count;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }
}

