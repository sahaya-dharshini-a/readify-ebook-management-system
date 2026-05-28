package com.readify.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.readify.dto.AuthDto;
import com.readify.model.Role;
import com.readify.service.AuthService;
import com.readify.util.TestUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @MockBean
    private com.readify.security.JwtUtil jwtUtil;

    @MockBean
    private com.readify.security.CustomUserDetailsService userDetailsService;

    @Autowired
    private ObjectMapper objectMapper;

@Test
    void register_Success() throws Exception {
        // Given
        AuthDto.RegisterRequest request = TestUtils.createRegisterRequest("test@example.com", Role.USER);
        AuthDto.AuthResponse response = new AuthDto.AuthResponse("token", "test@example.com", "Test User", "USER");
        when(authService.register(any(AuthDto.RegisterRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TestUtils.asJsonString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token"));
    }

@Test
    void login_Success() throws Exception {
        // Given
        AuthDto.LoginRequest request = TestUtils.createLoginRequest("test@example.com");
        AuthDto.AuthResponse response = new AuthDto.AuthResponse("token", "test@example.com", "Test User", "USER");
        when(authService.login(any(AuthDto.LoginRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TestUtils.asJsonString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }
}

