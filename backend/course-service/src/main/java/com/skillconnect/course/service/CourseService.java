package com.skillconnect.course.service;

import com.skillconnect.course.dto.CourseRequest;
import com.skillconnect.course.dto.CourseResponse;
import com.skillconnect.course.exception.ApiException;
import com.skillconnect.course.model.Course;
import com.skillconnect.course.repository.CourseRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public List<CourseResponse> getCourses(String search, String category) {
        String cleanSearch = (search != null && !search.isBlank()) ? search.trim() : null;
        String cleanCategory = (category != null && !category.isBlank() && !"All".equalsIgnoreCase(category))
                ? category.trim()
                : null;

        List<Course> courses;
        if (cleanSearch != null && cleanCategory != null) {
            courses = courseRepository.searchByKeywordAndCategory(cleanSearch, cleanCategory);
        } else if (cleanSearch != null) {
            courses = courseRepository.searchByKeyword(cleanSearch);
        } else if (cleanCategory != null) {
            courses = courseRepository.findByCategoryIgnoreCaseOrderByIdDesc(cleanCategory);
        } else {
            courses = courseRepository.findAllByOrderByIdDesc();
        }

        return courses.stream().map(CourseResponse::from).toList();
    }

    public CourseResponse getCourseById(Long id) {
        Course course = findCourseOrThrow(id);
        return CourseResponse.from(course);
    }

    public List<String> getCategories() {
        return courseRepository.findDistinctCategories();
    }

    public CourseResponse createCourse(CourseRequest request) {
        Course course = new Course();
        applyRequest(course, request);
        return CourseResponse.from(courseRepository.save(course));
    }

    public CourseResponse updateCourse(Long id, CourseRequest request) {
        Course course = findCourseOrThrow(id);
        applyRequest(course, request);
        return CourseResponse.from(courseRepository.save(course));
    }

    public void deleteCourse(Long id) {
        Course course = findCourseOrThrow(id);
        courseRepository.delete(course);
    }

    private Course findCourseOrThrow(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Course not found with id: " + id));
    }

    private void applyRequest(Course course, CourseRequest request) {
        course.setTitle(request.title().trim());
        course.setCategory(request.category().trim());
        course.setDescription(request.description().trim());
        course.setDuration(request.duration().trim());
        course.setTrainer(request.trainer().trim());
        course.setFee(request.fee());
    }
}
