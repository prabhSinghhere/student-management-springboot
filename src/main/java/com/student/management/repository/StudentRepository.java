package com.student.management.repository;

import com.student.management.entity.Student;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByRollNumberIgnoreCase(String rollNumber);

    boolean existsByCourseId(Long courseId);

    @EntityGraph(attributePaths = "course")
    Optional<Student> findByRollNumberIgnoreCase(String rollNumber);

    @Override
    @EntityGraph(attributePaths = "course")
    Optional<Student> findById(Long id);

    @Override
    @EntityGraph(attributePaths = "course")
    List<Student> findAll();

    @EntityGraph(attributePaths = "course")
    Page<Student> findAllBy(Pageable pageable);

    @EntityGraph(attributePaths = "course")
    List<Student> findByCourseCodeIgnoreCase(String courseCode);

    @EntityGraph(attributePaths = "course")
    List<Student> findByNameContainingIgnoreCase(String keyword);

    @EntityGraph(attributePaths = "course")
    @Query("SELECT s FROM Student s WHERE s.marks >= :minMarks ORDER BY s.marks DESC")
    List<Student> findTopScorers(@Param("minMarks") int minMarks);
}
