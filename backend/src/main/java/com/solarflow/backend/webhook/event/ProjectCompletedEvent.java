package com.solarflow.backend.webhook.event;

import com.solarflow.backend.webhook.dto.ProjectCompletedData;

public class ProjectCompletedEvent {
    private final ProjectCompletedData data;

    public ProjectCompletedEvent(ProjectCompletedData data) {
        this.data = data;
    }

    public ProjectCompletedData getData() {
        return data;
    }
}

