package com.solarflow.backend.webhook.event;

import com.solarflow.backend.webhook.dto.LowStockData;

public class LowStockEvent {
    private final LowStockData data;

    public LowStockEvent(LowStockData data) {
        this.data = data;
    }

    public LowStockData getData() {
        return data;
    }
}

