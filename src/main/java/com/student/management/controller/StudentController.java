package com.student.management.controller;

import com.student.management.dto.MarksUpdateDto;
import com.student.management.dto.StudentRequestDto;
import com.student.management.dto.StudentResponseDto;
import com.student.management.dto.StudentStatsDto;
import com.student.management.service.StudentService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping
    public ResponseEntity<StudentResponseDto> createStudent(@Valid @RequestBody StudentRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.createStudent(dto));
    }

    @GetMapping
    public List<StudentResponseDto> getAllStudents(
            @RequestParam(required = false) String course,
            @RequestParam(required = false) String search
    ) {
        return studentService.getAllStudents(course, search);
    }

    @GetMapping("/page")
    public Page<StudentResponseDto> getStudentsPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String dir
    ) {
        return studentService.getStudentsPage(page, size, sortBy, dir);
    }

    @GetMapping("/{id}")
    public StudentResponseDto getStudentById(@PathVariable Long id) {
        return studentService.getStudentById(id);
    }

    @GetMapping("/roll/{rollNumber}")
    public StudentResponseDto getStudentByRollNumber(@PathVariable String rollNumber) {
        return studentService.getStudentByRollNumber(rollNumber);
    }

    @PutMapping("/{id}")
    public StudentResponseDto updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody StudentRequestDto dto
    ) {
        return studentService.updateStudent(id, dto);
    }

    @PatchMapping("/{id}/marks")
    public StudentResponseDto updateMarks(
            @PathVariable Long id,
            @Valid @RequestBody MarksUpdateDto dto
    ) {
        return studentService.updateMarks(id, dto.marks());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/top")
    public List<StudentResponseDto> getTopScorers(@RequestParam(defaultValue = "75") int minMarks) {
        return studentService.getTopScorers(minMarks);
    }

    @GetMapping("/stats")
    public StudentStatsDto getStats() {
        return studentService.getStats();
    }
}
