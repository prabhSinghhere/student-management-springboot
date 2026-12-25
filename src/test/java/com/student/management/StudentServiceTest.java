package com.student.management;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.student.management.dto.StudentRequestDto;
import com.student.management.dto.StudentResponseDto;
import com.student.management.entity.Course;
import com.student.management.entity.Student;
import com.student.management.exception.DuplicateResourceException;
import com.student.management.exception.ResourceNotFoundException;
import com.student.management.repository.CourseRepository;
import com.student.management.repository.StudentRepository;
import com.student.management.service.StudentService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private StudentService studentService;

    @Test
    void createStudent_success() {
        Course course = new Course("BCA", "Bachelor of Computer Applications", 36);
        course.setId(1L);

        StudentRequestDto req = new StudentRequestDto("BCA-101", "Rahul Verma", "rahul@example.com", "9876543210", 86, "bca");

        when(studentRepository.existsByRollNumberIgnoreCase("BCA-101")).thenReturn(false);
        when(studentRepository.existsByEmailIgnoreCase("rahul@example.com")).thenReturn(false);
        when(courseRepository.findByCodeIgnoreCase("BCA")).thenReturn(Optional.of(course));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> {
            Student s = inv.getArgument(0);
            s.setId(10L);
            return s;
        });

        StudentResponseDto res = studentService.createStudent(req);

        assertEquals(10L, res.id());
        assertEquals("BCA-101", res.rollNumber());
        assertEquals("rahul@example.com", res.email());
        assertEquals("BCA", res.courseCode());
        assertEquals(86, res.marks());
        verify(studentRepository).save(any(Student.class));
    }

    @Test
    void createStudent_duplicateEmail_throwsConflict() {
        StudentRequestDto req = new StudentRequestDto("BCA-102", "Amit", "dup@example.com", "9876543211", 70, "BCA");
        when(studentRepository.existsByRollNumberIgnoreCase("BCA-102")).thenReturn(false);
        when(studentRepository.existsByEmailIgnoreCase("dup@example.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> studentService.createStudent(req));
    }

    @Test
    void getStudentById_notFound_throwsException() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> studentService.getStudentById(99L));
    }
}
