package com.solarflow.backend.ai;

import com.solarflow.backend.ai.dto.OpenRouterMessage;
import com.solarflow.backend.ai.dto.OpenRouterRequest;
import com.solarflow.backend.ai.dto.OpenRouterResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class OpenRouterClient {

    private static final Logger log = LoggerFactory.getLogger(OpenRouterClient.class);
    private static final String DEFAULT_BASE_URL = "https://openrouter.ai/api/v1";

    private final RestTemplate restTemplate;

    @Value("${openrouter.api-key:}")
    private String apiKey;

    @Value("${openrouter.model:openrouter/free}")
    private String model;

    @Value("${openrouter.base-url:https://openrouter.ai/api/v1}")
    private String baseUrl;

    @Value("${openrouter.enabled:true}")
    private boolean enabled;

    public OpenRouterClient() {
        this.restTemplate = new RestTemplate();
    }

    public OpenRouterClient(RestTemplate restTemplate, String apiKey, String model, String baseUrl, boolean enabled) {
        this.restTemplate = restTemplate;
        this.apiKey = apiKey;
        this.model = model;
        this.baseUrl = baseUrl;
        this.enabled = enabled;
    }

    public String getEffectiveApiKey() {
        if (apiKey != null && !apiKey.trim().isEmpty()) {
            return apiKey.trim();
        }
        String sysProp = System.getProperty("OPENROUTER_API_KEY");
        if (sysProp != null && !sysProp.trim().isEmpty()) {
            return sysProp.trim();
        }
        String sysPropLower = System.getProperty("openrouter.api-key");
        if (sysPropLower != null && !sysPropLower.trim().isEmpty()) {
            return sysPropLower.trim();
        }
        String sysEnv = System.getenv("OPENROUTER_API_KEY");
        if (sysEnv != null && !sysEnv.trim().isEmpty()) {
            return sysEnv.trim();
        }
        String sysEnvLower = System.getenv("openrouter.api-key");
        if (sysEnvLower != null && !sysEnvLower.trim().isEmpty()) {
            return sysEnvLower.trim();
        }
        return "";
    }

    public String getEffectiveModel() {
        if (model != null && !model.isBlank()) {
            return model.trim();
        }
        return "openrouter/free";
    }

    public String getEffectiveBaseUrl() {
        if (baseUrl != null && !baseUrl.isBlank()) {
            return baseUrl.trim();
        }
        return DEFAULT_BASE_URL;
    }

    @jakarta.annotation.PostConstruct
    public void logSecurityDiagnostic() {
        String effectiveKey = getEffectiveApiKey();
        boolean configured = !effectiveKey.isEmpty();
        int length = effectiveKey.length();
        log.info("[ENV DEBUG] openrouter.api-key resolved: {}", configured);
        log.info("[AI DEBUG] OPENROUTER_API_KEY configured: {}", configured);
        log.info("[AI DEBUG] OPENROUTER_API_KEY length: {}", length);
        log.info("[AI DEBUG] OpenRouter model: {}", getEffectiveModel());
    }

    public String generateChatCompletion(List<OpenRouterMessage> messages) {
        String effectiveKey = getEffectiveApiKey();
        boolean configured = !effectiveKey.isEmpty();
        String effectiveModel = getEffectiveModel();

        log.info("[AI DEBUG] OpenRouter API key configured: {}", configured);
        log.info("[AI DEBUG] OpenRouter model: {}", effectiveModel);

        if (!enabled) {
            throw new IllegalStateException("El asistente de IA no está habilitado actualmente.");
        }

        if (effectiveKey.isEmpty()) {
            throw new IllegalStateException("La API Key de OpenRouter no está configurada en el servidor.");
        }

        String targetUrl = getEffectiveBaseUrl();
        if (!targetUrl.endsWith("/")) {
            targetUrl += "/";
        }
        targetUrl += "chat/completions";

        OpenRouterRequest requestBody = new OpenRouterRequest(effectiveModel, messages);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + effectiveKey);
        headers.set("HTTP-Referer", "https://solarflow.app");
        headers.set("X-Title", "SolarFlow ERP");

        HttpEntity<OpenRouterRequest> entity = new HttpEntity<>(requestBody, headers);

        try {
            log.info("Sending chat completion request to OpenRouter API (model: {})", effectiveModel);
            ResponseEntity<OpenRouterResponse> response = restTemplate.postForEntity(targetUrl, entity, OpenRouterResponse.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                OpenRouterResponse body = response.getBody();
                if (body.getChoices() != null && !body.getChoices().isEmpty()) {
                    OpenRouterResponse.Choice choice = body.getChoices().get(0);
                    if (choice.getMessage() != null && choice.getMessage().getContent() != null) {
                        String text = choice.getMessage().getContent();
                        if (text != null && !text.isBlank()) {
                            return text.trim();
                        }
                    }
                }
            }
            throw new RuntimeException("Respuesta vacía o formato inesperado de OpenRouter API.");
        } catch (HttpStatusCodeException e) {
            int statusCode = e.getStatusCode().value();
            String rawResponseBody = e.getResponseBodyAsString();
            // Sanitize rawResponseBody to ensure API key is never present
            String sanitizedBody = rawResponseBody != null ? rawResponseBody.replace(effectiveKey, "[MASKED_KEY]") : "";
            log.error("OpenRouter API returned HTTP error status {}: {}", statusCode, sanitizedBody);

            if (e.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
                throw new RuntimeException("Se ha superado el límite de peticiones de OpenRouter (Rate Limit). Intentá más tarde.");
            } else if (e.getStatusCode() == HttpStatus.UNAUTHORIZED || e.getStatusCode() == HttpStatus.FORBIDDEN) {
                throw new RuntimeException("Error de autenticación con OpenRouter. Verifica la API Key configurada.");
            }
            throw new RuntimeException("Error al comunicarse con la API de OpenRouter. Código: " + statusCode + " - " + sanitizedBody);
        } catch (Exception e) {
            log.error("Error invoking OpenRouter API: {}", e.getMessage());
            throw new RuntimeException("Error al procesar la solicitud con OpenRouter: " + e.getMessage());
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }
}

