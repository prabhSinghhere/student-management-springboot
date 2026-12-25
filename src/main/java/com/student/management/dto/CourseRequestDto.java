package com.student.management.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CourseRequestDto(
        @NotBlank(message = "Course code is required")
        @Size(max = 30, message = "Course code must be at most 30 characters")
        String code,

        @NotBlank(message = "Course name is required")
        @Size(max = 100, message = "Course name must be at most 100 characters")
        String name,

        @Min(value = 1, message = "Duration must be at least 1 month")
        @Max(value = 96, message = "Duration must be at most 96 months")
        int durationMonths
) {
}
