package com.skillconnect.enrollment;

import com.skillconnect.enrollment.client.CourseServiceClient;
import com.skillconnect.enrollment.dto.CourseSummaryDto;
import com.skillconnect.enrollment.dto.EnrollmentRequest;
import com.skillconnect.enrollment.dto.EnrollmentResponse;
import com.skillconnect.enrollment.exception.ApiException;
import com.skillconnect.enrollment.model.Enrollment;
import com.skillconnect.enrollment.repository.EnrollmentRepository;
import com.skillconnect.enrollment.security.UserPrincipal;
import com.skillconnect.enrollment.service.EnrollmentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private CourseServiceClient courseServiceClient;

    @InjectMocks
    private EnrollmentService enrollmentService;

    @Test
    void enrollStudent_verifiesCourseAndSavesEnrollment() {
        var principal = new UserPrincipal(2L, "student@skillconnect.com", "STUDENT");
        var course = new CourseSummaryDto(1L, "Spring Boot", "Backend", "8 Weeks", "Priya Nair", new BigDecimal("4999.00"));
        when(courseServiceClient.getRequiredCourse(1L)).thenReturn(course);
        when(enrollmentRepository.existsByStudentIdAndCourseId(2L, 1L)).thenReturn(false);
        when(enrollmentRepository.save(any(Enrollment.class)))
                .thenReturn(new Enrollment(10L, 2L, 1L, LocalDateTime.now(), "ENROLLED"));

        EnrollmentResponse result = enrollmentService.enrollStudent(new EnrollmentRequest(null, 1L), principal);

        assertEquals(10L, result.id());
        assertEquals(2L, result.studentId());
        assertEquals("Spring Boot", result.courseTitle());
        assertEquals("ENROLLED", result.status());
    }

    @Test
    void enrollStudent_duplicateEnrollment_throwsConflict() {
        var principal = new UserPrincipal(2L, "student@skillconnect.com", "STUDENT");
        var course = new CourseSummaryDto(1L, "Spring Boot", "Backend", "8 Weeks", "Priya Nair", new BigDecimal("4999.00"));
        when(courseServiceClient.getRequiredCourse(1L)).thenReturn(course);
        when(enrollmentRepository.existsByStudentIdAndCourseId(2L, 1L)).thenReturn(true);

        ApiException ex = assertThrows(ApiException.class,
                () -> enrollmentService.enrollStudent(new EnrollmentRequest(2L, 1L), principal));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(enrollmentRepository, never()).save(any());
    }
}
