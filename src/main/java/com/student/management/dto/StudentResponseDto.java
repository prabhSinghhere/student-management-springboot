package com.student.management.dto;

import java.time.LocalDateTime;

public record StudentResponseDto(
        Long id,
        String rollNumber,
        String name,
        String email,
        String phone,
        int marks,
        String courseCode,
        String courseName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
