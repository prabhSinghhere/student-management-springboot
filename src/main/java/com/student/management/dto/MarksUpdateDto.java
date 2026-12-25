package com.student.management.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record MarksUpdateDto(
        @Min(value = 0, message = "Marks cannot be less than 0")
        @Max(value = 100, message = "Marks cannot be greater than 100")
        int marks
) {
}
