package com.student.management.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record StudentRequestDto(
        @NotBlank(message = "Roll number is required")
        @Size(max = 30, message = "Roll number must be at most 30 characters")
        String rollNumber,

        @NotBlank(message = "Name is required")
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Please provide a valid email address")
        @Size(max = 120, message = "Email must be at most 120 characters")
        String email,

        @Pattern(regexp = "^[0-9+\\-() ]{7,20}$", message = "Please provide a valid phone number")
        String phone,

        @Min(value = 0, message = "Marks cannot be less than 0")
        @Max(value = 100, message = "Marks cannot be greater than 100")
        int marks,

        @NotBlank(message = "Course code is required (e.g. BCA, MCA, BTECH-CS)")
        String courseCode
) {
}
