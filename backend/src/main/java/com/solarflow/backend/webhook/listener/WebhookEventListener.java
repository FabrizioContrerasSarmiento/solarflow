package com.solarflow.backend.webhook.listener;

import com.solarflow.backend.webhook.event.*;
import com.solarflow.backend.webhook.service.WebhookPublisherService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class WebhookEventListener {

    private final WebhookPublisherService webhookPublisherService;

    public WebhookEventListener(WebhookPublisherService webhookPublisherService) {
        this.webhookPublisherService = webhookPublisherService;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void handleCustomerCreated(CustomerCreatedEvent event) {
        webhookPublisherService.sendEvent("CUSTOMER_CREATED", event.getData(), "/customer-created");
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void handleSaleCreated(SaleCreatedEvent event) {
        webhookPublisherService.sendEvent("SALE_CREATED", event.getData(), "/sale-created");
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void handleProjectCreated(ProjectCreatedEvent event) {
        webhookPublisherService.sendEvent("PROJECT_CREATED", event.getData(), "/project-created");
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void handleProjectCompleted(ProjectCompletedEvent event) {
        webhookPublisherService.sendEvent("PROJECT_COMPLETED", event.getData(), "/project-completed");
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void handlePaymentRegistered(PaymentRegisteredEvent event) {
        webhookPublisherService.sendEvent("PAYMENT_REGISTERED", event.getData(), "/payment-registered");
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void handleLowStock(LowStockEvent event) {
        webhookPublisherService.sendEvent("LOW_STOCK", event.getData(), "/low-stock");
    }
}

