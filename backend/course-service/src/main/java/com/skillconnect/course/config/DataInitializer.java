package com.skillconnect.course.config;

import com.skillconnect.course.model.Course;
import com.skillconnect.course.repository.CourseRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.util.List;

@Configuration
@Profile("!test")
public class DataInitializer {

    @Bean
    CommandLineRunner seedDefaultCourses(CourseRepository courseRepository) {
        return args -> {
            if (courseRepository.count() == 0) {
                courseRepository.saveAll(List.of(
                        new Course(null, "Spring Boot Microservices Mastery", "Backend",
                                "Build production-ready REST APIs and microservices using Spring Boot 3, Spring Data JPA, Spring Cloud Gateway, and JWT security.",
                                "8 Weeks", "Priya Nair", new BigDecimal("4999.00")),
                        new Course(null, "Modern React & TypeScript", "Frontend",
                                "Master React components, hooks, React Router, form validation, state management, and REST API integration.",
                                "6 Weeks", "Rohan Verma", new BigDecimal("3999.00")),
                        new Course(null, "PostgreSQL Database Engineering", "Database",
                                "Learn relational schema design, indexing, transactions, query optimization, and JPA integration with PostgreSQL.",
                                "4 Weeks", "Ananya Iyer", new BigDecimal("2999.00")),
                        new Course(null, "Full-Stack Java Capstone Workshop", "Full Stack",
                                "End-to-end architecture combining React frontend, Spring Boot microservices, automated testing with JUnit/Mockito, and deployment.",
                                "10 Weeks", "Vikram Kulkarni", new BigDecimal("5999.00")),
                        new Course(null, "Cloud Fundamentals & DevOps", "Cloud",
                                "Understand containerization, CI/CD pipelines, environment configuration, and cloud deployment best practices.",
                                "5 Weeks", "Meera Krishnan", new BigDecimal("3499.00"))
                ));
            }
        };
    }
}
