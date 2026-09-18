package com.solarflow.backend.webhook.service;

import com.solarflow.backend.webhook.dto.WebhookPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Service
public class WebhookPublisherService {

    private static final Logger log = LoggerFactory.getLogger(WebhookPublisherService.class);

    private final RestTemplate restTemplate;

    @Value("${n8n.webhook.base-url:http://localhost:5678/webhook}")
    private String baseUrl;

    @Value("${n8n.webhook.secret:solarflow-secret-key}")
    private String secretKey;

    @Value("${n8n.webhook.enabled:true}")
    private boolean enabled;

    public WebhookPublisherService() {
        this.restTemplate = new RestTemplate();
    }

    public WebhookPublisherService(RestTemplate restTemplate, String baseUrl, String secretKey, boolean enabled) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
        this.secretKey = secretKey;
        this.enabled = enabled;
    }

    public <T> boolean sendEvent(String eventName, T data, String path) {
        if (!enabled) {
            log.info("Webhooks are disabled. Skipping event: {}", eventName);
            return false;
        }

        WebhookPayload<T> payload = new WebhookPayload<>(eventName, data);
        String targetUrl = buildTargetUrl(path);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-SolarFlow-Webhook-Secret", secretKey);

        HttpEntity<WebhookPayload<T>> requestEntity = new HttpEntity<>(payload, headers);

        try {
            log.info("Publishing webhook event [{}] (eventId: {}) to URL: {}", eventName, payload.getEventId(), targetUrl);
            ResponseEntity<String> response = restTemplate.postForEntity(targetUrl, requestEntity, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("Webhook event [{}] delivered successfully (Status: {})", eventName, response.getStatusCode().value());
                return true;
            } else {
                log.warn("Webhook event [{}] received non-2xx response (Status: {})", eventName, response.getStatusCode().value());
                return false;
            }
        } catch (Exception e) {
            log.error("Failed to deliver webhook event [{}] (eventId: {}): {}", eventName, payload.getEventId(), e.getMessage());
            return false;
        }
    }

    private String buildTargetUrl(String path) {
        String base = baseUrl != null ? baseUrl.trim() : "http://localhost:5678/webhook";
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        if (path == null || path.isBlank()) {
            return base;
        }
        String cleanPath = path.startsWith("/") ? path : "/" + path;
        return base + cleanPath;
    }

    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public String getSecretKey() { return secretKey; }
    public void setSecretKey(String secretKey) { this.secretKey = secretKey; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
}

