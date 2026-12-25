package com.student.management.dto;

import java.util.Map;

public record StudentStatsDto(
        long totalStudents,
        double averageMarks,
        int highestMarks,
        int lowestMarks,
        Map<String, Long> studentsByCourse
) {
}
