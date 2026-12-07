package com.skillconnect.course;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.skillconnect.course.controller.CourseController;
import com.skillconnect.course.dto.CourseRequest;
import com.skillconnect.course.dto.CourseResponse;
import com.skillconnect.course.exception.ApiException;
import com.skillconnect.course.security.JwtAuthFilter;
import com.skillconnect.course.security.SecurityConfig;
import com.skillconnect.course.service.CourseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CourseController.class)
@Import({SecurityConfig.class, JwtAuthFilter.class})
@ActiveProfiles("test")
class CourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CourseService courseService;

    @Test
    void getAllCourses_returnsCourseList() throws Exception {
        var course = new CourseResponse(
                1L,
                "Spring Boot Microservices",
                "Backend",
                "Build microservices",
                "8 Weeks",
                "Priya Nair",
                new BigDecimal("4999.00"),
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        when(courseService.getCourses(null, null)).thenReturn(List.of(course));

        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Spring Boot Microservices"));
    }

    @Test
    void getCourseById_notFound_returns404() throws Exception {
        when(courseService.getCourseById(99L))
                .thenThrow(new ApiException(HttpStatus.NOT_FOUND, "Course not found with id: 99"));

        mockMvc.perform(get("/api/courses/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Course not found with id: 99"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createCourse_asAdmin_returnsCreated() throws Exception {
        var request = new CourseRequest(
                "React Fundamentals",
                "Frontend",
                "Learn React JS",
                "6 Weeks",
                "Rohan Verma",
                new BigDecimal("3500.00")
        );
        var response = new CourseResponse(
                10L,
                request.title(),
                request.category(),
                request.description(),
                request.duration(),
                request.trainer(),
                request.fee(),
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        when(courseService.createCourse(any(CourseRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.title").value("React Fundamentals"));
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void createCourse_asStudent_returnsForbidden() throws Exception {
        var request = new CourseRequest(
                "React Fundamentals",
                "Frontend",
                "Learn React JS",
                "6 Weeks",
                "Rohan Verma",
                new BigDecimal("3500.00")
        );

        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createCourse_missingFields_returnsBadRequest() throws Exception {
        var invalidRequest = new CourseRequest("", "", "", "", "", new BigDecimal("-10"));

        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.title").exists())
                .andExpect(jsonPath("$.fieldErrors.fee").exists());
    }
}
