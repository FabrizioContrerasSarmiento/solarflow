package com.solarflow.backend.webhook.event;

import com.solarflow.backend.webhook.dto.PaymentRegisteredData;

public class PaymentRegisteredEvent {
    private final PaymentRegisteredData data;

    public PaymentRegisteredEvent(PaymentRegisteredData data) {
        this.data = data;
    }

    public PaymentRegisteredData getData() {
        return data;
    }
}

