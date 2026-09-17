package com.solarflow.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.solarflow.backend.dto.user.CreateUserRequest;
import com.solarflow.backend.dto.user.UserResponse;
import com.solarflow.backend.entity.UserRole;
import com.solarflow.backend.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserService userService;

    @Test
    void createUserShouldReturn201WithoutExposingPassword() throws Exception {
        CreateUserRequest request = new CreateUserRequest("Alice Admin", "alice@solarflow.com", "secret123", UserRole.ADMIN);
        UserResponse response = new UserResponse(1L, "Alice Admin", "alice@solarflow.com", UserRole.ADMIN, true, LocalDateTime.now());

        given(userService.createUser(any())).willReturn(response);

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("alice@solarflow.com"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }
}

