package com.skillconnect.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.skillconnect.auth.controller.AuthController;
import com.skillconnect.auth.dto.AuthResponse;
import com.skillconnect.auth.dto.LoginRequest;
import com.skillconnect.auth.dto.RegisterRequest;
import com.skillconnect.auth.dto.UserResponse;
import com.skillconnect.auth.exception.ApiException;
import com.skillconnect.auth.model.Role;
import com.skillconnect.auth.security.JwtAuthFilter;
import com.skillconnect.auth.security.JwtService;
import com.skillconnect.auth.security.SecurityConfig;
import com.skillconnect.auth.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AuthController.class)
@Import({SecurityConfig.class, JwtAuthFilter.class})
@ActiveProfiles("test")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtService jwtService;

    @Test
    void register_validRequest_returnsCreatedWithToken() throws Exception {
        var request = new RegisterRequest("Aarav Sharma", "aarav@example.com", "Secret@123");
        var response = new AuthResponse("jwt-token-123", new UserResponse(1L, "Aarav Sharma", "aarav@example.com", Role.STUDENT));
        when(authService.register(any(RegisterRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("jwt-token-123"))
                .andExpect(jsonPath("$.user.email").value("aarav@example.com"))
                .andExpect(jsonPath("$.user.role").value("STUDENT"));
    }

    @Test
    void register_invalidFields_returnsBadRequest() throws Exception {
        var invalidRequest = new RegisterRequest("", "not-an-email", "123");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.password").exists());
    }

    @Test
    void login_validCredentials_returnsOkWithToken() throws Exception {
        var request = new LoginRequest("student@skillconnect.com", "Student@123");
        var response = new AuthResponse("jwt-token-456", new UserResponse(2L, "Aarav Sharma", "student@skillconnect.com", Role.STUDENT));
        when(authService.login(any(LoginRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token-456"))
                .andExpect(jsonPath("$.user.role").value("STUDENT"));
    }

    @Test
    void login_invalidCredentials_returnsUnauthorized() throws Exception {
        var request = new LoginRequest("student@skillconnect.com", "WrongPassword");
        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }
}
