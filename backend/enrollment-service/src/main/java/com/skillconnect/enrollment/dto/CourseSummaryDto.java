package com.skillconnect.enrollment.dto;

import java.math.BigDecimal;

public record CourseSummaryDto(
        Long id,
        String title,
        String category,
        String duration,
        String trainer,
        BigDecimal fee
) {}
