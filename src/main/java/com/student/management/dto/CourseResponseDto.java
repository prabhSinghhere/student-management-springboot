package com.student.management.dto;

public record CourseResponseDto(
        Long id,
        String code,
        String name,
        int durationMonths
) {
}
