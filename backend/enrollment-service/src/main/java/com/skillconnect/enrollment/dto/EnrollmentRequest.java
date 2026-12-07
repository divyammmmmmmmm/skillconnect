package com.skillconnect.enrollment.dto;

import jakarta.validation.constraints.NotNull;

public record EnrollmentRequest(
        Long studentId,

        @NotNull(message = "Course ID is required")
        Long courseId
) {}
