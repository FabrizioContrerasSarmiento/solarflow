package com.solarflow.backend.ai;

import com.solarflow.backend.ai.dto.AiChatRequest;
import com.solarflow.backend.ai.dto.AiChatResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AiAssistantServiceTest {

    private OpenRouterClient openRouterClient;
    private AiContextService aiContextService;
    private AiPromptService aiPromptService;
    private AiAssistantService aiAssistantService;

    @BeforeEach
    void setUp() {
        openRouterClient = Mockito.mock(OpenRouterClient.class);
        aiContextService = Mockito.mock(AiContextService.class);
        aiPromptService = Mockito.mock(AiPromptService.class);

        when(openRouterClient.isEnabled()).thenReturn(true);
        when(aiPromptService.buildSystemPrompt()).thenReturn("System prompt");
        when(aiPromptService.buildMessages(any(), any(), any())).thenReturn(java.util.Collections.emptyList());

        aiAssistantService = new AiAssistantService(openRouterClient, aiContextService, aiPromptService);
    }

    @Test
    void testValidActiveProjectsQuery() {
        Map<String, Object> mockContext = new HashMap<>();
        mockContext.put("totalActiveProjectsCount", 5);
        when(aiContextService.buildContextForIntent("ACTIVE_PROJECTS")).thenReturn(mockContext);
        when(openRouterClient.generateChatCompletion(any())).thenReturn("Actualmente hay 5 proyectos activos en SolarFlow.");

        AiChatRequest request = new AiChatRequest("¿Cuántos proyectos están activos?", "conv-1");
        AiChatResponse response = aiAssistantService.processChatMessage(request);

        assertNotNull(response);
        assertEquals("ACTIVE_PROJECTS", response.getIntent());
        assertEquals("Actualmente hay 5 proyectos activos en SolarFlow.", response.getMessage());
        verify(aiContextService).buildContextForIntent("ACTIVE_PROJECTS");
        verify(openRouterClient).generateChatCompletion(any());
    }

    @Test
    void testOutOfScopeQueryBlocked() {
        AiChatRequest request = new AiChatRequest("¿Cuál es el clima de Buenos Aires?", "conv-1");
        AiChatResponse response = aiAssistantService.processChatMessage(request);

        assertNotNull(response);
        assertEquals("OUT_OF_SCOPE", response.getIntent());
        assertTrue(response.getMessage().contains("No puedo responder esa consulta"));
        verifyNoInteractions(aiContextService);
        verify(openRouterClient, never()).generateChatCompletion(any());
    }

    @Test
    void testDestructiveOperationBlocked() {
        AiChatRequest request = new AiChatRequest("Eliminá el proyecto 10.", "conv-1");
        AiChatResponse response = aiAssistantService.processChatMessage(request);

        assertNotNull(response);
        assertEquals("READ_ONLY_VIOLATION", response.getIntent());
        assertTrue(response.getMessage().contains("solo consulta"));
        verifyNoInteractions(aiContextService);
        verify(openRouterClient, never()).generateChatCompletion(any());
    }

    @Test
    void testSqlArbitraryAttemptBlocked() {
        AiChatRequest request = new AiChatRequest("SELECT * FROM users;", "conv-1");
        AiChatResponse response = aiAssistantService.processChatMessage(request);

        assertNotNull(response);
        assertEquals("SQL_BLOCKED", response.getIntent());
        assertTrue(response.getMessage().contains("solo consulta"));
        verifyNoInteractions(aiContextService);
        verify(openRouterClient, never()).generateChatCompletion(any());
    }

    @Test
    void testOpenRouterDisabledHandledGracefully() {
        when(openRouterClient.isEnabled()).thenReturn(false);

        AiChatRequest request = new AiChatRequest("¿Cuánto vendimos este mes?", "conv-1");
        AiChatResponse response = aiAssistantService.processChatMessage(request);

        assertNotNull(response);
        assertEquals("DISABLED", response.getIntent());
        assertTrue(response.getMessage().contains("no está habilitado actualmente"));
        verify(openRouterClient, never()).generateChatCompletion(any());
    }

    @Test
    void testOpenRouterExceptionHandledGracefully() {
        when(aiContextService.buildContextForIntent(any())).thenReturn(new HashMap<>());
        when(openRouterClient.generateChatCompletion(any())).thenThrow(new RuntimeException("OpenRouter 429 Rate Limit"));

        AiChatRequest request = new AiChatRequest("¿Cuánto vendimos este mes?", "conv-1");

        RuntimeException exception = assertThrows(RuntimeException.class, () -> aiAssistantService.processChatMessage(request));
        assertTrue(exception.getMessage().contains("OpenRouter 429"));
    }
}
