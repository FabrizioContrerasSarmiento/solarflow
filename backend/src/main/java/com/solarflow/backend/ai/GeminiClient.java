package com.solarflow.backend.ai;

import com.solarflow.backend.ai.dto.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class GeminiClient {

    private static final Logger log = LoggerFactory.getLogger(GeminiClient.class);
    private static final String GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/";

    private final RestTemplate restTemplate;

    @Value("${gemini.api-key:}")
    private String apiKey;

    @Value("${gemini.model:gemini-2.5-flash}")
    private String model;

    @Value("${gemini.enabled:true}")
    private boolean enabled;

    public GeminiClient() {
        this.restTemplate = new RestTemplate();
    }

    public GeminiClient(RestTemplate restTemplate, String apiKey, String model, boolean enabled) {
        this.restTemplate = restTemplate;
        this.apiKey = apiKey;
        this.model = model;
        this.enabled = enabled;
    }

    @jakarta.annotation.PostConstruct
    public void logSecurityDiagnostic() {
        boolean configured = apiKey != null && !apiKey.trim().isEmpty();
        int length = configured ? apiKey.trim().length() : 0;
        log.info("[AI DEBUG] GEMINI_API_KEY configured: {}", configured);
        log.info("[AI DEBUG] GEMINI_API_KEY length: {}", length);
        log.info("[AI DEBUG] GEMINI_MODEL: {}", model != null ? model.trim() : "gemini-2.5-flash");
    }

    public String generateChatCompletion(String systemPrompt, List<GeminiContent> contents) {
        boolean configured = apiKey != null && !apiKey.trim().isEmpty();
        int length = configured ? apiKey.trim().length() : 0;
        String effectiveModel = (model != null && !model.isBlank()) ? model.trim() : "gemini-2.5-flash";

        log.info("[AI DEBUG] Gemini API key configured: {}", configured);
        log.info("[AI DEBUG] Gemini model: {}", effectiveModel);

        if (!enabled) {
            throw new IllegalStateException("El asistente de IA no está habilitado actualmente.");
        }

        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalStateException("La API Key de Gemini no está configurada en el servidor.");
        }

        String url = GEMINI_BASE_URL + effectiveModel + ":generateContent?key=" + apiKey.trim();

        GeminiSystemInstruction systemInstruction = (systemPrompt != null && !systemPrompt.isBlank())
                ? new GeminiSystemInstruction(systemPrompt)
                : null;

        GeminiGenerationConfig config = new GeminiGenerationConfig(0.2, 800);
        GeminiRequest requestBody = new GeminiRequest(systemInstruction, contents, config);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<GeminiRequest> entity = new HttpEntity<>(requestBody, headers);

        try {
            log.info("Sending chat completion request to Google Gemini API (model: {})", effectiveModel);
            ResponseEntity<GeminiResponse> response = restTemplate.postForEntity(url, entity, GeminiResponse.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                GeminiResponse body = response.getBody();
                if (body.getCandidates() != null && !body.getCandidates().isEmpty()) {
                    GeminiResponse.Candidate candidate = body.getCandidates().get(0);
                    if (candidate.getContent() != null && candidate.getContent().getParts() != null && !candidate.getContent().getParts().isEmpty()) {
                        String text = candidate.getContent().getParts().get(0).getText();
                        if (text != null) {
                            return text.trim();
                        }
                    }
                }
            }
            throw new RuntimeException("Respuesta vacía o formato inesperado de Google Gemini API.");
        } catch (HttpStatusCodeException e) {
            log.error("Google Gemini API returned HTTP error status: {}", e.getStatusCode().value());
            if (e.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
                throw new RuntimeException("Se ha superado el límite de peticiones de Google Gemini (Rate Limit). Intentá más tarde.");
            } else if (e.getStatusCode() == HttpStatus.UNAUTHORIZED || e.getStatusCode() == HttpStatus.FORBIDDEN) {
                throw new RuntimeException("Error de autenticación con Google Gemini. Verifica la configuración de API Key.");
            }
            throw new RuntimeException("Error al comunicarse con la API de Google Gemini. Código: " + e.getStatusCode().value());
        } catch (Exception e) {
            log.error("Error invoking Google Gemini API: {}", e.getMessage());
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

