package com.skillconnect.enrollment.controller;

import com.skillconnect.enrollment.dto.EnrollmentRequest;
import com.skillconnect.enrollment.dto.EnrollmentResponse;
import com.skillconnect.enrollment.security.UserPrincipal;
import com.skillconnect.enrollment.service.EnrollmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping
    public ResponseEntity<EnrollmentResponse> enroll(
            @Valid @RequestBody EnrollmentRequest request,
            Authentication authentication
    ) {
        UserPrincipal principal = extractPrincipal(authentication);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(enrollmentService.enrollStudent(request, principal));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<EnrollmentResponse>> getEnrollmentsByStudent(
            @PathVariable Long studentId,
            Authentication authentication
    ) {
        UserPrincipal principal = extractPrincipal(authentication);
        return ResponseEntity.ok(enrollmentService.getEnrollmentsByStudent(studentId, principal));
    }

    @GetMapping("/check")
    public ResponseEntity<Map<String, Boolean>> checkEnrollment(
            @RequestParam Long studentId,
            @RequestParam Long courseId,
            Authentication authentication
    ) {
        UserPrincipal principal = extractPrincipal(authentication);
        boolean enrolled = enrollmentService.isStudentEnrolled(studentId, courseId, principal);
        return ResponseEntity.ok(Map.of("enrolled", enrolled));
    }

    private UserPrincipal extractPrincipal(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal principal) {
            return principal;
        }
        return null;
    }
}
