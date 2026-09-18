package com.solarflow.backend.ai;

import com.solarflow.backend.ai.dto.OpenAiMessage;
import com.solarflow.backend.ai.dto.OpenAiRequest;
import com.solarflow.backend.ai.dto.OpenAiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class OpenAiClient {

    private static final Logger log = LoggerFactory.getLogger(OpenAiClient.class);
    private static final String OPENAI_URL = "https://api.openai.com/v1/chat/completions";

    private final RestTemplate restTemplate;

    @Value("${openai.api-key:}")
    private String apiKey;

    @Value("${openai.model:gpt-4o-mini}")
    private String model;

    @Value("${openai.enabled:true}")
    private boolean enabled;

    public OpenAiClient() {
        this.restTemplate = new RestTemplate();
    }

    public OpenAiClient(RestTemplate restTemplate, String apiKey, String model, boolean enabled) {
        this.restTemplate = restTemplate;
        this.apiKey = apiKey;
        this.model = model;
        this.enabled = enabled;
    }

    public String generateChatCompletion(List<OpenAiMessage> messages) {
        if (!enabled) {
            throw new IllegalStateException("El asistente de IA no está habilitado actualmente.");
        }

        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalStateException("La API Key de OpenAI no está configurada en el servidor.");
        }

        OpenAiRequest requestBody = new OpenAiRequest(
                model != null && !model.isBlank() ? model : "gpt-4o-mini",
                messages,
                0.3
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey.trim());

        HttpEntity<OpenAiRequest> entity = new HttpEntity<>(requestBody, headers);

        try {
            log.info("Sending chat completion request to OpenAI API (model: {})", requestBody.getModel());
            ResponseEntity<OpenAiResponse> response = restTemplate.postForEntity(OPENAI_URL, entity, OpenAiResponse.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                OpenAiResponse body = response.getBody();
                if (body.getChoices() != null && !body.getChoices().isEmpty()) {
                    OpenAiMessage choiceMessage = body.getChoices().get(0).getMessage();
                    if (choiceMessage != null && choiceMessage.getContent() != null) {
                        return choiceMessage.getContent().trim();
                    }
                }
            }
            throw new RuntimeException("Respuesta vacía o formato inesperado de OpenAI API.");
        } catch (HttpStatusCodeException e) {
            log.error("OpenAI API returned HTTP error status: {}", e.getStatusCode().value());
            if (e.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
                throw new RuntimeException("Se ha superado el límite de peticiones de OpenAI (Rate Limit). Intentá más tarde.");
            } else if (e.getStatusCode() == HttpStatus.UNAUTHORIZED) {
                throw new RuntimeException("Error de autenticación con OpenAI. Verifica la configuración de API Key.");
            }
            throw new RuntimeException("Error al comunicarse con la API de OpenAI. Código: " + e.getStatusCode().value());
        } catch (Exception e) {
            log.error("Error invoking OpenAI API: {}", e.getMessage());
            throw new RuntimeException("Error al procesar la solicitud con el asistente de IA: " + e.getMessage());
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

