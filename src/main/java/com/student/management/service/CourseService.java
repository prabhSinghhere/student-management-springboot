package com.student.management.service;

import com.student.management.dto.CourseRequestDto;
import com.student.management.dto.CourseResponseDto;
import com.student.management.entity.Course;
import com.student.management.exception.DuplicateResourceException;
import com.student.management.exception.ResourceNotFoundException;
import com.student.management.repository.CourseRepository;
import com.student.management.repository.StudentRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CourseService {

    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;

    public CourseService(CourseRepository courseRepository, StudentRepository studentRepository) {
        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional
    public CourseResponseDto createCourse(CourseRequestDto dto) {
        String normalizedCode = dto.code().trim().toUpperCase();
        if (courseRepository.existsByCodeIgnoreCase(normalizedCode)) {
            throw new DuplicateResourceException("Course already exists with code: " + normalizedCode);
        }

        Course course = new Course(normalizedCode, dto.name().trim(), dto.durationMonths());
        Course saved = courseRepository.save(course);
        return toDto(saved);
    }

    public List<CourseResponseDto> getAllCourses() {
        return courseRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    public CourseResponseDto getCourseById(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));
        return toDto(course);
    }

    @Transactional
    public void deleteCourse(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));

        if (studentRepository.existsByCourseId(id)) {
            throw new IllegalStateException(
                    "Cannot delete course '" + course.getCode() + "' because students are still enrolled in it."
            );
        }
        courseRepository.delete(course);
    }

    private CourseResponseDto toDto(Course course) {
        return new CourseResponseDto(
                course.getId(),
                course.getCode(),
                course.getName(),
                course.getDurationMonths()
        );
    }
}
