package com.solarflow.backend.webhook.event;

import com.solarflow.backend.webhook.dto.ProjectCreatedData;

public class ProjectCreatedEvent {
    private final ProjectCreatedData data;

    public ProjectCreatedEvent(ProjectCreatedData data) {
        this.data = data;
    }

    public ProjectCreatedData getData() {
        return data;
    }
}

