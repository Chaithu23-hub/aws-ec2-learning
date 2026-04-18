package com.learning.aws_ec2_s3.repository;

import com.learning.aws_ec2_s3.model.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    /**
     * Find student by email (case-insensitive).
     */
    Optional<Student> findByEmailIgnoreCase(String email);

    /**
     * Search students by name or email (case-insensitive, partial match).
     */
    @Query("SELECT s FROM Student s WHERE " +
           "LOWER(s.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.lastName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.email) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Student> searchStudents(@Param("keyword") String keyword, Pageable pageable);

    /**
     * Find students by department with pagination.
     */
    Page<Student> findByDepartment(String department, Pageable pageable);

    /**
     * Search within a specific department.
     */
    @Query("SELECT s FROM Student s WHERE s.department = :department AND (" +
           "LOWER(s.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.lastName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.email) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Student> searchStudentsByDepartment(@Param("keyword") String keyword,
                                             @Param("department") String department,
                                             Pageable pageable);

    /**
     * Get all distinct departments for the filter dropdown.
     */
    @Query("SELECT DISTINCT s.department FROM Student s ORDER BY s.department")
    List<String> findAllDepartments();
}
