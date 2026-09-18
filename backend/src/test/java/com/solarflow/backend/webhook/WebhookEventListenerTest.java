package com.solarflow.backend.webhook;

import com.solarflow.backend.webhook.dto.*;
import com.solarflow.backend.webhook.event.*;
import com.solarflow.backend.webhook.listener.WebhookEventListener;
import com.solarflow.backend.webhook.service.WebhookPublisherService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

class WebhookEventListenerTest {

    @Test
    void testCustomerCreatedEventTriggered() {
        WebhookPublisherService publisher = Mockito.mock(WebhookPublisherService.class);
        WebhookEventListener listener = new WebhookEventListener(publisher);

        CustomerCreatedData data = new CustomerCreatedData(1L, "Juan Perez", "juan@test.com", "555-1234", "30123456789", "ACTIVE");
        CustomerCreatedEvent event = new CustomerCreatedEvent(data);

        listener.handleCustomerCreated(event);

        verify(publisher).sendEvent(eq("CUSTOMER_CREATED"), eq(data), eq("/customer-created"));
    }

    @Test
    void testSaleCreatedEventTriggered() {
        WebhookPublisherService publisher = Mockito.mock(WebhookPublisherService.class);
        WebhookEventListener listener = new WebhookEventListener(publisher);

        SaleCreatedData data = new SaleCreatedData(10L, 1L, 2L, new BigDecimal("1000.00"), LocalDate.now(), "COMPLETED");
        SaleCreatedEvent event = new SaleCreatedEvent(data);

        listener.handleSaleCreated(event);

        verify(publisher).sendEvent(eq("SALE_CREATED"), eq(data), eq("/sale-created"));
    }

    @Test
    void testProjectCreatedEventTriggered() {
        WebhookPublisherService publisher = Mockito.mock(WebhookPublisherService.class);
        WebhookEventListener listener = new WebhookEventListener(publisher);

        ProjectCreatedData data = new ProjectCreatedData(2L, 1L, "Proyecto Solar Alpha", "PLANNING", 0, "Calle 123", LocalDateTime.now());
        ProjectCreatedEvent event = new ProjectCreatedEvent(data);

        listener.handleProjectCreated(event);

        verify(publisher).sendEvent(eq("PROJECT_CREATED"), eq(data), eq("/project-created"));
    }

    @Test
    void testProjectCompletedEventTriggered() {
        WebhookPublisherService publisher = Mockito.mock(WebhookPublisherService.class);
        WebhookEventListener listener = new WebhookEventListener(publisher);

        ProjectCompletedData data = new ProjectCompletedData(2L, 1L, "Proyecto Solar Alpha", "COMPLETED");
        ProjectCompletedEvent event = new ProjectCompletedEvent(data);

        listener.handleProjectCompleted(event);

        verify(publisher).sendEvent(eq("PROJECT_COMPLETED"), eq(data), eq("/project-completed"));
    }

    @Test
    void testPaymentRegisteredEventTriggered() {
        WebhookPublisherService publisher = Mockito.mock(WebhookPublisherService.class);
        WebhookEventListener listener = new WebhookEventListener(publisher);

        PaymentRegisteredData data = new PaymentRegisteredData(5L, 3L, new BigDecimal("500.00"), LocalDate.now(), "COMPLETED");
        PaymentRegisteredEvent event = new PaymentRegisteredEvent(data);

        listener.handlePaymentRegistered(event);

        verify(publisher).sendEvent(eq("PAYMENT_REGISTERED"), eq(data), eq("/payment-registered"));
    }

    @Test
    void testLowStockEventTriggered() {
        WebhookPublisherService publisher = Mockito.mock(WebhookPublisherService.class);
        WebhookEventListener listener = new WebhookEventListener(publisher);

        LowStockData data = new LowStockData(99L, "Panel Solar 450W", 2, 10, 1L);
        LowStockEvent event = new LowStockEvent(data);

        listener.handleLowStock(event);

        verify(publisher).sendEvent(eq("LOW_STOCK"), eq(data), eq("/low-stock"));
    }
}

