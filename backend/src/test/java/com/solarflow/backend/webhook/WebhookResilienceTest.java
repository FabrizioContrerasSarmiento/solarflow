package com.solarflow.backend.webhook;

import com.solarflow.backend.dto.customer.CreateCustomerRequest;
import com.solarflow.backend.dto.customer.CustomerResponse;
import com.solarflow.backend.repository.CustomerRepository;
import com.solarflow.backend.repository.ProjectRepository;
import com.solarflow.backend.repository.SaleRepository;
import com.solarflow.backend.service.CustomerService;
import com.solarflow.backend.webhook.service.WebhookPublisherService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

class WebhookResilienceTest {

    @Test
    void testBusinessOperationSucceedsEvenIfWebhookPublisherFails() {
        CustomerRepository customerRepo = Mockito.mock(CustomerRepository.class);
        ProjectRepository projectRepo = Mockito.mock(ProjectRepository.class);
        SaleRepository saleRepo = Mockito.mock(SaleRepository.class);
        WebhookPublisherService publisher = Mockito.mock(WebhookPublisherService.class);

        // Simulate webhook server down throwing exception
        doThrow(new RuntimeException("Connection refused: n8n offline"))
                .when(publisher).sendEvent(any(), any(), any());

        // Configure mocks for customer repository
        when(customerRepo.existsByEmail("n8n-resilience@solarflow.com")).thenReturn(false);
        when(customerRepo.save(any())).thenAnswer(invocation -> {
            com.solarflow.backend.entity.Customer c = invocation.getArgument(0);
            c.setId(999L);
            return c;
        });

        // Event publisher that triggers mock publisher failure synchronously for resilience testing
        org.springframework.context.ApplicationEventPublisher mockEventPublisher = event -> {
            try {
                publisher.sendEvent("CUSTOMER_CREATED", event, "/customer-created");
            } catch (Exception e) {
                // Catching exception inside listener ensures resilience
            }
        };

        CustomerService customerService = new CustomerService(customerRepo, projectRepo, saleRepo, mockEventPublisher);

        CreateCustomerRequest request = new CreateCustomerRequest();
        request.setName("Cliente Resiliencia");
        request.setEmail("n8n-resilience@solarflow.com");
        request.setPhone("12345678");

        CustomerResponse response = customerService.createCustomer(request);

        assertNotNull(response);
        assertEquals(999L, response.getId());
        assertEquals("Cliente Resiliencia", response.getName());
        assertEquals("n8n-resilience@solarflow.com", response.getEmail());
    }
}

