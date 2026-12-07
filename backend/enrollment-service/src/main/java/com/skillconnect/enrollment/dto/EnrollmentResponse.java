package com.skillconnect.enrollment.dto;

import com.skillconnect.enrollment.model.Enrollment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EnrollmentResponse(
        Long id,
        Long studentId,
        Long courseId,
        LocalDateTime enrollmentDate,
        String status,
        String courseTitle,
        String courseCategory,
        String duration,
        String trainer,
        BigDecimal fee
) {
    public static EnrollmentResponse of(Enrollment enrollment, CourseSummaryDto course) {
        return new EnrollmentResponse(
                enrollment.getId(),
                enrollment.getStudentId(),
                enrollment.getCourseId(),
                enrollment.getEnrollmentDate(),
                enrollment.getStatus(),
                course != null ? course.title() : "Course #" + enrollment.getCourseId(),
                course != null ? course.category() : null,
                course != null ? course.duration() : null,
                course != null ? course.trainer() : null,
                course != null ? course.fee() : null
        );
    }
}
