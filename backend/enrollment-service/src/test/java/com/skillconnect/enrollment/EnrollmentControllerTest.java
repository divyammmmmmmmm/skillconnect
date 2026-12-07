package com.skillconnect.enrollment;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.skillconnect.enrollment.controller.EnrollmentController;
import com.skillconnect.enrollment.dto.EnrollmentRequest;
import com.skillconnect.enrollment.dto.EnrollmentResponse;
import com.skillconnect.enrollment.exception.ApiException;
import com.skillconnect.enrollment.security.JwtAuthFilter;
import com.skillconnect.enrollment.security.SecurityConfig;
import com.skillconnect.enrollment.security.UserPrincipal;
import com.skillconnect.enrollment.service.EnrollmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = EnrollmentController.class)
@Import({SecurityConfig.class, JwtAuthFilter.class})
@ActiveProfiles("test")
class EnrollmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EnrollmentService enrollmentService;

    private UsernamePasswordAuthenticationToken studentAuth() {
        var principal = new UserPrincipal(2L, "student@skillconnect.com", "STUDENT");
        return new UsernamePasswordAuthenticationToken(
                principal,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_STUDENT"))
        );
    }

    @Test
    void enroll_validRequest_returnsCreated() throws Exception {
        var request = new EnrollmentRequest(2L, 1L);
        var response = new EnrollmentResponse(
                100L, 2L, 1L, LocalDateTime.now(), "ENROLLED",
                "Spring Boot Microservices", "Backend", "8 Weeks", "Priya Nair", new BigDecimal("4999.00")
        );
        when(enrollmentService.enrollStudent(any(EnrollmentRequest.class), any())).thenReturn(response);

        mockMvc.perform(post("/api/enrollments")
                        .with(authentication(studentAuth()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(100))
                .andExpect(jsonPath("$.status").value("ENROLLED"))
                .andExpect(jsonPath("$.courseTitle").value("Spring Boot Microservices"));
    }

    @Test
    void enroll_alreadyEnrolled_returnsConflict() throws Exception {
        var request = new EnrollmentRequest(2L, 1L);
        when(enrollmentService.enrollStudent(any(EnrollmentRequest.class), any()))
                .thenThrow(new ApiException(HttpStatus.CONFLICT, "You are already enrolled in this course"));

        mockMvc.perform(post("/api/enrollments")
                        .with(authentication(studentAuth()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("You are already enrolled in this course"));
    }

    @Test
    void getEnrollmentsByStudent_returnsList() throws Exception {
        var response = new EnrollmentResponse(
                100L, 2L, 1L, LocalDateTime.now(), "ENROLLED",
                "Spring Boot Microservices", "Backend", "8 Weeks", "Priya Nair", new BigDecimal("4999.00")
        );
        when(enrollmentService.getEnrollmentsByStudent(eq(2L), any())).thenReturn(List.of(response));

        mockMvc.perform(get("/api/enrollments/student/2")
                        .with(authentication(studentAuth())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].courseId").value(1))
                .andExpect(jsonPath("$[0].status").value("ENROLLED"));
    }
}
