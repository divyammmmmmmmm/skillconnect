package com.skillconnect.course.repository;

import com.skillconnect.course.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findAllByOrderByIdDesc();

    List<Course> findByCategoryIgnoreCaseOrderByIdDesc(String category);

    @Query("""
            SELECT c FROM Course c
            WHERE LOWER(c.title) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(c.category) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(c.trainer) LIKE LOWER(CONCAT('%', :search, '%'))
            ORDER BY c.id DESC
            """)
    List<Course> searchByKeyword(@Param("search") String search);

    @Query("""
            SELECT c FROM Course c
            WHERE LOWER(c.category) = LOWER(:category)
              AND (LOWER(c.title) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(c.trainer) LIKE LOWER(CONCAT('%', :search, '%')))
            ORDER BY c.id DESC
            """)
    List<Course> searchByKeywordAndCategory(@Param("search") String search, @Param("category") String category);

    @Query("SELECT DISTINCT c.category FROM Course c ORDER BY c.category ASC")
    List<String> findDistinctCategories();
}
