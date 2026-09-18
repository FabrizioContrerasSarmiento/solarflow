package com.solarflow.backend.webhook;

import com.solarflow.backend.webhook.dto.CustomerCreatedData;
import com.solarflow.backend.webhook.service.WebhookPublisherService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class WebhookPublisherTest {

    private WebhookPublisherService publisherService;
    private MockRestServiceServer mockServer;

    @BeforeEach
    void setUp() {
        RestTemplate restTemplate = new RestTemplate();
        mockServer = MockRestServiceServer.createServer(restTemplate);
        publisherService = new WebhookPublisherService(restTemplate, "http://localhost:5678/webhook", "test-secret-key", true);
    }

    @Test
    void testSendEventSuccessful() {
        mockServer.expect(requestTo("http://localhost:5678/webhook/customer-created"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Content-Type", MediaType.APPLICATION_JSON_VALUE))
                .andExpect(header("X-SolarFlow-Webhook-Secret", "test-secret-key"))
                .andExpect(jsonPath("$.event").value("CUSTOMER_CREATED"))
                .andExpect(jsonPath("$.source").value("solarflow"))
                .andExpect(jsonPath("$.version").value("1"))
                .andExpect(jsonPath("$.eventId").exists())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.data.customerId").value(101))
                .andExpect(jsonPath("$.data.name").value("Cliente Test"))
                .andRespond(withSuccess("OK", MediaType.TEXT_PLAIN));

        CustomerCreatedData data = new CustomerCreatedData(101L, "Cliente Test", "test@customer.com", "123456", "20-12345678-9", "ACTIVE");
        boolean result = publisherService.sendEvent("CUSTOMER_CREATED", data, "/customer-created");

        assertTrue(result);
        mockServer.verify();
    }

    @Test
    void testSendEventHttpErrorHandledGracefully() {
        mockServer.expect(requestTo("http://localhost:5678/webhook/customer-created"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

        CustomerCreatedData data = new CustomerCreatedData(101L, "Cliente Test", "test@customer.com", "123456", "20-12345678-9", "ACTIVE");
        boolean result = publisherService.sendEvent("CUSTOMER_CREATED", data, "/customer-created");

        assertFalse(result, "Should return false on HTTP 500 error without throwing an exception");
        mockServer.verify();
    }

    @Test
    void testSendEventWhenDisabled() {
        publisherService.setEnabled(false);
        CustomerCreatedData data = new CustomerCreatedData(101L, "Cliente Test", "test@customer.com", "123456", "20-12345678-9", "ACTIVE");
        boolean result = publisherService.sendEvent("CUSTOMER_CREATED", data, "/customer-created");

        assertFalse(result);
    }
}

