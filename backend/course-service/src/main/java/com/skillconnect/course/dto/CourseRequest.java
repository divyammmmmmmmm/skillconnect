package com.skillconnect.course.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CourseRequest(
        @NotBlank(message = "Course title is required")
        @Size(max = 150, message = "Title must not exceed 150 characters")
        String title,

        @NotBlank(message = "Category is required")
        @Size(max = 80, message = "Category must not exceed 80 characters")
        String category,

        @NotBlank(message = "Description is required")
        String description,

        @NotBlank(message = "Duration is required")
        @Size(max = 60, message = "Duration must not exceed 60 characters")
        String duration,

        @NotBlank(message = "Trainer name is required")
        @Size(max = 100, message = "Trainer name must not exceed 100 characters")
        String trainer,

        @NotNull(message = "Fee is required")
        @DecimalMin(value = "0.0", inclusive = true, message = "Fee must be 0 or greater")
        BigDecimal fee
) {}
