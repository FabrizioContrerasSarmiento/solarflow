package com.solarflow.backend.webhook.event;

import com.solarflow.backend.webhook.dto.CustomerCreatedData;

public class CustomerCreatedEvent {
    private final CustomerCreatedData data;

    public CustomerCreatedEvent(CustomerCreatedData data) {
        this.data = data;
    }

    public CustomerCreatedData getData() {
        return data;
    }
}

