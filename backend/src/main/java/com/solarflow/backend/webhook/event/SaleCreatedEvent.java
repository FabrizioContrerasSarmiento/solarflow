package com.solarflow.backend.webhook.event;

import com.solarflow.backend.webhook.dto.SaleCreatedData;

public class SaleCreatedEvent {
    private final SaleCreatedData data;

    public SaleCreatedEvent(SaleCreatedData data) {
        this.data = data;
    }

    public SaleCreatedData getData() {
        return data;
    }
}

