package com.skillconnect.enrollment.service;

import com.skillconnect.enrollment.client.CourseServiceClient;
import com.skillconnect.enrollment.dto.CourseSummaryDto;
import com.skillconnect.enrollment.dto.EnrollmentRequest;
import com.skillconnect.enrollment.dto.EnrollmentResponse;
import com.skillconnect.enrollment.exception.ApiException;
import com.skillconnect.enrollment.model.Enrollment;
import com.skillconnect.enrollment.repository.EnrollmentRepository;
import com.skillconnect.enrollment.security.UserPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseServiceClient courseServiceClient;

    public EnrollmentService(EnrollmentRepository enrollmentRepository, CourseServiceClient courseServiceClient) {
        this.enrollmentRepository = enrollmentRepository;
        this.courseServiceClient = courseServiceClient;
    }

    public EnrollmentResponse enrollStudent(EnrollmentRequest request, UserPrincipal principal) {
        Long targetStudentId = resolveStudentId(request.studentId(), principal);
        CourseSummaryDto course = courseServiceClient.getRequiredCourse(request.courseId());

        if (enrollmentRepository.existsByStudentIdAndCourseId(targetStudentId, request.courseId())) {
            throw new ApiException(HttpStatus.CONFLICT, "You are already enrolled in this course");
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudentId(targetStudentId);
        enrollment.setCourseId(request.courseId());
        enrollment.setStatus("ENROLLED");

        Enrollment saved = enrollmentRepository.save(enrollment);
        return EnrollmentResponse.of(saved, course);
    }

    public List<EnrollmentResponse> getEnrollmentsByStudent(Long studentId, UserPrincipal principal) {
        authorizeStudentAccess(studentId, principal);
        return enrollmentRepository.findByStudentIdOrderByEnrollmentDateDesc(studentId)
                .stream()
                .map(enrollment -> {
                    CourseSummaryDto course = courseServiceClient.getCourseSafely(enrollment.getCourseId()).orElse(null);
                    return EnrollmentResponse.of(enrollment, course);
                })
                .toList();
    }

    public boolean isStudentEnrolled(Long studentId, Long courseId, UserPrincipal principal) {
        authorizeStudentAccess(studentId, principal);
        return enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId);
    }

    private Long resolveStudentId(Long requestedStudentId, UserPrincipal principal) {
        if (principal != null && principal.userId() != null) {
            if (requestedStudentId != null && !requestedStudentId.equals(principal.userId())
                    && !"ADMIN".equalsIgnoreCase(principal.role())) {
                throw new ApiException(HttpStatus.FORBIDDEN, "Students can only enroll themselves");
            }
            return requestedStudentId != null ? requestedStudentId : principal.userId();
        }
        if (requestedStudentId == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Student ID is required");
        }
        return requestedStudentId;
    }

    private void authorizeStudentAccess(Long studentId, UserPrincipal principal) {
        if (principal != null && principal.userId() != null
                && !"ADMIN".equalsIgnoreCase(principal.role())
                && !studentId.equals(principal.userId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only view your own enrollments");
        }
    }
}
