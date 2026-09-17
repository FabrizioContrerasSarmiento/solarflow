package com.solarflow.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.solarflow.backend.config.CustomUserDetailsService;
import com.solarflow.backend.config.JwtTokenProvider;
import com.solarflow.backend.dto.customer.CreateCustomerRequest;
import com.solarflow.backend.dto.customer.CustomerResponse;
import com.solarflow.backend.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
@AutoConfigureMockMvc(addFilters = false)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CustomerService customerService;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void getAllCustomersShouldReturn200AndPage() throws Exception {
        CustomerResponse customer = new CustomerResponse(1L, "Solar Tech Inc", "contact@solartech.com", "123456789", "123 Solar Way", "TAX-99", true, LocalDateTime.now());
        given(customerService.getAllCustomers(any(), any(), any())).willReturn(new org.springframework.data.domain.PageImpl<>(List.of(customer)));

        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Solar Tech Inc"));
    }

    @Test
    void createCustomerShouldReturn201() throws Exception {
        CreateCustomerRequest request = new CreateCustomerRequest();
        request.setName("Solar Tech Inc");
        request.setEmail("contact@solartech.com");

        CustomerResponse response = new CustomerResponse(1L, "Solar Tech Inc", "contact@solartech.com", null, null, null, true, LocalDateTime.now());
        given(customerService.createCustomer(any())).willReturn(response);

        mockMvc.perform(post("/api/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Solar Tech Inc"));
    }
}
