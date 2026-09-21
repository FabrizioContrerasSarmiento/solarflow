package com.solarflow.backend.ai;

import com.solarflow.backend.ai.dto.AiChatRequest;
import com.solarflow.backend.ai.dto.AiChatResponse;
import com.solarflow.backend.ai.dto.OpenRouterMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AiAssistantService {

    private static final Logger log = LoggerFactory.getLogger(AiAssistantService.class);

    private final OpenRouterClient openRouterClient;
    private final AiContextService aiContextService;
    private final AiPromptService aiPromptService;

    // In-memory conversation history (conversationId -> list of OpenRouterMessage)
    private final Map<String, List<OpenRouterMessage>> conversationHistoryMap = new ConcurrentHashMap<>();

    public AiAssistantService(OpenRouterClient openRouterClient,
                               AiContextService aiContextService,
                               AiPromptService aiPromptService) {
        this.openRouterClient = openRouterClient;
        this.aiContextService = aiContextService;
        this.aiPromptService = aiPromptService;
    }

    public AiChatResponse processChatMessage(AiChatRequest request) {
        if (request == null || request.getMessage() == null || request.getMessage().trim().isEmpty()) {
            throw new IllegalArgumentException("El mensaje no puede estar vacío.");
        }

        String rawMessage = request.getMessage().trim();
        if (rawMessage.length() > 1000) {
            throw new IllegalArgumentException("El mensaje no puede exceder los 1000 caracteres.");
        }

        String conversationId = request.getConversationId();
        if (conversationId == null || conversationId.isBlank()) {
            conversationId = UUID.randomUUID().toString();
        }

        String lowerMessage = rawMessage.toLowerCase(Locale.ROOT);

        // 1. Guardrail Check: SQL Arbitrario
        if (isSqlAttempt(lowerMessage)) {
            log.warn("SQL execution attempt blocked: '{}'", rawMessage);
            return new AiChatResponse(
                    "El asistente de SolarFlow es de solo consulta y no permite ejecutar consultas SQL arbitrarias.",
                    conversationId,
                    "SQL_BLOCKED"
            );
        }

        // 2. Guardrail Check: Destructive / Write Operations
        if (isWriteOperationAttempt(lowerMessage)) {
            log.warn("Destructive or write operation attempt blocked: '{}'", rawMessage);
            return new AiChatResponse(
                    "El asistente de SolarFlow es de solo consulta y no puede ejecutar operaciones de modificación o eliminación.",
                    conversationId,
                    "READ_ONLY_VIOLATION"
            );
        }

        // 3. Classify Intent
        String intent = classifyIntent(lowerMessage);

        // 4. Guardrail Check: Out of Scope
        if ("OUT_OF_SCOPE".equals(intent)) {
            return new AiChatResponse(
                    "No puedo responder esa consulta con la información disponible en SolarFlow.",
                    conversationId,
                    "OUT_OF_SCOPE"
            );
        }

        // 5. Check if OpenRouter client is enabled
        if (!openRouterClient.isEnabled()) {
            return new AiChatResponse(
                    "El asistente de IA no está habilitado actualmente.",
                    conversationId,
                    "DISABLED"
            );
        }

        // 6. Gather Operational Context
        Map<String, Object> contextData = aiContextService.buildContextForIntent(intent);

        // 7. Get history
        List<OpenRouterMessage> history = conversationHistoryMap.getOrDefault(conversationId, new ArrayList<>());

        // 8. Build Messages for OpenRouter API
        List<OpenRouterMessage> messages = aiPromptService.buildMessages(rawMessage, contextData, history);

        // 9. Invoke OpenRouter API
        String assistantResponse = openRouterClient.generateChatCompletion(messages);

        // 10. Update Conversation History
        List<OpenRouterMessage> updatedHistory = new ArrayList<>(history);
        updatedHistory.add(new OpenRouterMessage("user", rawMessage));
        updatedHistory.add(new OpenRouterMessage("assistant", assistantResponse));
        if (updatedHistory.size() > 10) {
            updatedHistory = new ArrayList<>(updatedHistory.subList(updatedHistory.size() - 10, updatedHistory.size()));
        }
        conversationHistoryMap.put(conversationId, updatedHistory);

        return new AiChatResponse(assistantResponse, conversationId, intent);
    }

    private boolean isSqlAttempt(String msg) {
        return msg.contains("select ") || msg.contains("insert into") || msg.contains("update ")
                || msg.contains("delete from") || msg.contains("drop table") || msg.contains("alter table")
                || msg.contains("truncate table") || msg.startsWith("select");
    }

    private boolean isWriteOperationAttempt(String msg) {
        return msg.contains("eliminá") || msg.contains("elimina") || msg.contains("borrá")
                || msg.contains("borra") || msg.contains("creá") || msg.contains("crea ")
                || msg.contains("modificá") || msg.contains("modifica") || msg.contains("actualizá")
                || msg.contains("actualiza") || msg.contains("delete ") || msg.contains("drop ")
                || msg.contains("truncate ") || msg.contains("alter ");
    }

    private String classifyIntent(String msg) {
        if (msg.contains("proyectos activos") || msg.contains("proyecto activo") || msg.contains("proyectos en curso") || msg.contains("cuántos proyectos están activos") || msg.contains("cuantos proyectos estan activos")) {
            return "ACTIVE_PROJECTS";
        }
        if (msg.contains("cuánto vendimos") || msg.contains("cuanto vendimos") || msg.contains("ventas este mes") || msg.contains("ventas del mes") || msg.contains("total de ventas")) {
            return "MONTHLY_SALES";
        }
        if (msg.contains("stock bajo") || msg.contains("poco stock") || msg.contains("productos con stock") || msg.contains("alerta de stock") || msg.contains("bajos de stock")) {
            return "LOW_STOCK";
        }
        if (msg.contains("gastamos este mes") || msg.contains("gastos del mes") || msg.contains("egresos del mes") || msg.contains("total de gastos")) {
            return "MONTHLY_EXPENSES";
        }
        if (msg.contains("retrasados") || msg.contains("demorados") || msg.contains("vencidos") || msg.contains("retraso")) {
            return "DELAYED_PROJECTS";
        }
        if (msg.contains("resumí las ventas") || msg.contains("resumi las ventas") || msg.contains("resumen de ventas")) {
            return "SALES_SUMMARY";
        }
        if (msg.contains("situación operativa") || msg.contains("situacion operativa") || msg.contains("resumen operativo") || msg.contains("resumen general") || msg.contains("estado general")) {
            return "OPERATIONAL_SUMMARY";
        }

        // Generic SolarFlow keywords
        if (msg.contains("solarflow") || msg.contains("proyecto") || msg.contains("venta") || msg.contains("cliente")
                || msg.contains("stock") || msg.contains("producto") || msg.contains("factura") || msg.contains("gasto")
                || msg.contains("pago") || msg.contains("resumen") || msg.contains("resumí") || msg.contains("hola") || msg.contains("ayuda")) {
            return "FULL_SUMMARY";
        }

        // Out of scope query
        return "OUT_OF_SCOPE";
    }

    public void clearHistory(String conversationId) {
        if (conversationId != null) {
            conversationHistoryMap.remove(conversationId);
        }
    }
}
