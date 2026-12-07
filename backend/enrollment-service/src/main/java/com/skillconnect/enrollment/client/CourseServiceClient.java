package com.skillconnect.enrollment.client;

import com.skillconnect.enrollment.dto.CourseSummaryDto;
import com.skillconnect.enrollment.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Optional;

@Component
public class CourseServiceClient {

    private final RestClient restClient;

    public CourseServiceClient(
            RestClient.Builder builder,
            @Value("${course.service.url}") String courseServiceUrl
    ) {
        this.restClient = builder.baseUrl(courseServiceUrl).build();
    }

    public CourseSummaryDto getRequiredCourse(Long courseId) {
        try {
            CourseSummaryDto course = restClient.get()
                    .uri("/api/courses/{id}", courseId)
                    .retrieve()
                    .body(CourseSummaryDto.class);
            if (course == null) {
                throw new ApiException(HttpStatus.NOT_FOUND, "Course not found with id: " + courseId);
            }
            return course;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Course not found with id: " + courseId);
        } catch (RestClientException ex) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Unable to verify course with Course Service");
        }
    }

    public Optional<CourseSummaryDto> getCourseSafely(Long courseId) {
        try {
            return Optional.ofNullable(restClient.get()
                    .uri("/api/courses/{id}", courseId)
                    .retrieve()
                    .body(CourseSummaryDto.class));
        } catch (RestClientException ex) {
            return Optional.empty();
        }
    }
}
