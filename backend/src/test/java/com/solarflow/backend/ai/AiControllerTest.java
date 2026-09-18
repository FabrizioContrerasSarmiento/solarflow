package com.solarflow.backend.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.solarflow.backend.ai.dto.AiChatRequest;
import com.solarflow.backend.ai.dto.AiChatResponse;
import com.solarflow.backend.config.CustomUserDetailsService;
import com.solarflow.backend.config.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AiController.class)
@AutoConfigureMockMvc(addFilters = false)
class AiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AiAssistantService aiAssistantService;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void testChatSuccess() throws Exception {
        AiChatRequest request = new AiChatRequest("¿Cuántos proyectos están activos?", "conv-1");
        AiChatResponse response = new AiChatResponse("Hay 5 proyectos activos.", "conv-1", "ACTIVE_PROJECTS");

        when(aiAssistantService.processChatMessage(any())).thenReturn(response);

        mockMvc.perform(post("/api/ai/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hay 5 proyectos activos."))
                .andExpect(jsonPath("$.intent").value("ACTIVE_PROJECTS"));
    }

    @Test
    void testEmptyMessageReturns400() throws Exception {
        AiChatRequest request = new AiChatRequest("", "conv-1");

        mockMvc.perform(post("/api/ai/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
