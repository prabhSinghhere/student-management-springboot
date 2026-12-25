package com.student.management.service;

import com.student.management.dto.StudentRequestDto;
import com.student.management.dto.StudentResponseDto;
import com.student.management.dto.StudentStatsDto;
import com.student.management.entity.Course;
import com.student.management.entity.Student;
import com.student.management.exception.DuplicateResourceException;
import com.student.management.exception.ResourceNotFoundException;
import com.student.management.repository.CourseRepository;
import com.student.management.repository.StudentRepository;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class StudentService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "rollNumber", "name", "email", "marks", "createdAt");

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public StudentService(StudentRepository studentRepository, CourseRepository courseRepository) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    @Transactional
    public StudentResponseDto createStudent(StudentRequestDto dto) {
        String roll = dto.rollNumber().trim().toUpperCase();
        String email = dto.email().trim().toLowerCase();

        if (studentRepository.existsByRollNumberIgnoreCase(roll)) {
            throw new DuplicateResourceException("Student already exists with roll number: " + roll);
        }
        if (studentRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Student already exists with email: " + email);
        }

        Course course = findCourseByCode(dto.courseCode());
        Student student = new Student(
                roll,
                dto.name().trim(),
                email,
                dto.phone() == null ? null : dto.phone().trim(),
                dto.marks(),
                course
        );

        return toDto(studentRepository.save(student));
    }

    public List<StudentResponseDto> getAllStudents(String courseCode, String search) {
        List<Student> students;
        if (courseCode != null && !courseCode.isBlank()) {
            students = studentRepository.findByCourseCodeIgnoreCase(courseCode.trim());
        } else if (search != null && !search.isBlank()) {
            students = studentRepository.findByNameContainingIgnoreCase(search.trim());
        } else {
            students = studentRepository.findAll();
        }
        return students.stream().map(this::toDto).toList();
    }

    public Page<StudentResponseDto> getStudentsPage(int page, int size, String sortBy, String direction) {
        if (page < 0) {
            throw new IllegalArgumentException("Page index must be >= 0");
        }
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("Page size must be between 1 and 100");
        }
        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException("Invalid sort field '" + sortBy + "'. Allowed: " + ALLOWED_SORT_FIELDS);
        }

        Sort sort = "desc".equalsIgnoreCase(direction)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return studentRepository.findAllBy(pageable).map(this::toDto);
    }

    public StudentResponseDto getStudentById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        return toDto(student);
    }

    public StudentResponseDto getStudentByRollNumber(String rollNumber) {
        Student student = studentRepository.findByRollNumberIgnoreCase(rollNumber.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with roll number: " + rollNumber));
        return toDto(student);
    }

    @Transactional
    public StudentResponseDto updateStudent(Long id, StudentRequestDto dto) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));

        String newRoll = dto.rollNumber().trim().toUpperCase();
        String newEmail = dto.email().trim().toLowerCase();

        if (!student.getRollNumber().equalsIgnoreCase(newRoll)
                && studentRepository.existsByRollNumberIgnoreCase(newRoll)) {
            throw new DuplicateResourceException("Student already exists with roll number: " + newRoll);
        }
        if (!student.getEmail().equalsIgnoreCase(newEmail)
                && studentRepository.existsByEmailIgnoreCase(newEmail)) {
            throw new DuplicateResourceException("Student already exists with email: " + newEmail);
        }

        Course course = findCourseByCode(dto.courseCode());

        student.setRollNumber(newRoll);
        student.setName(dto.name().trim());
        student.setEmail(newEmail);
        student.setPhone(dto.phone() == null ? null : dto.phone().trim());
        student.setMarks(dto.marks());
        student.setCourse(course);

        return toDto(studentRepository.save(student));
    }

    @Transactional
    public StudentResponseDto updateMarks(Long id, int marks) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        student.setMarks(marks);
        return toDto(studentRepository.save(student));
    }

    @Transactional
    public void deleteStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        studentRepository.delete(student);
    }

    public List<StudentResponseDto> getTopScorers(int minMarks) {
        if (minMarks < 0 || minMarks > 100) {
            throw new IllegalArgumentException("minMarks must be between 0 and 100");
        }
        return studentRepository.findTopScorers(minMarks).stream()
                .map(this::toDto)
                .toList();
    }

    public StudentStatsDto getStats() {
        List<Student> students = studentRepository.findAll();
        if (students.isEmpty()) {
            return new StudentStatsDto(0, 0.0, 0, 0, Map.of());
        }

        IntSummaryStatistics marksStats = students.stream()
                .mapToInt(Student::getMarks)
                .summaryStatistics();

        double roundedAverage = Math.round(marksStats.getAverage() * 100.0) / 100.0;

        Map<String, Long> countByCourse = students.stream()
                .collect(Collectors.groupingBy(
                        s -> s.getCourse().getCode(),
                        TreeMap::new,
                        Collectors.counting()
                ));

        return new StudentStatsDto(
                marksStats.getCount(),
                roundedAverage,
                marksStats.getMax(),
                marksStats.getMin(),
                countByCourse
        );
    }

    private Course findCourseByCode(String courseCode) {
        String normalizedCode = courseCode.trim().toUpperCase();
        return courseRepository.findByCodeIgnoreCase(normalizedCode)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Course not found with code: " + normalizedCode + ". Please create the course first via POST /api/courses"
                ));
    }

    private StudentResponseDto toDto(Student s) {
        return new StudentResponseDto(
                s.getId(),
                s.getRollNumber(),
                s.getName(),
                s.getEmail(),
                s.getPhone(),
                s.getMarks(),
                s.getCourse().getCode(),
                s.getCourse().getName(),
                s.getCreatedAt(),
                s.getUpdatedAt()
        );
    }
}
