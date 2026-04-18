package com.learning.aws_ec2_s3.service;

import com.learning.aws_ec2_s3.model.Student;
import com.learning.aws_ec2_s3.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;
    private final Optional<S3StorageService> s3StorageService;

    /**
     * Get paginated list of all students.
     */
    @Transactional(readOnly = true)
    public Page<Student> getAllStudents(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return studentRepository.findAll(pageable);
    }

    /**
     * Search students by keyword (name or email).
     */
    @Transactional(readOnly = true)
    public Page<Student> searchStudents(String keyword, String department, int page, int size,
                                         String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        boolean hasDepartment = department != null && !department.trim().isEmpty();

        if (hasKeyword && hasDepartment) {
            return studentRepository.searchStudentsByDepartment(keyword.trim(), department.trim(), pageable);
        } else if (hasKeyword) {
            return studentRepository.searchStudents(keyword.trim(), pageable);
        } else if (hasDepartment) {
            return studentRepository.findByDepartment(department.trim(), pageable);
        } else {
            return studentRepository.findAll(pageable);
        }
    }

    /**
     * Get a student by ID.
     */
    @Transactional(readOnly = true)
    public Optional<Student> getStudentById(Long id) {
        return studentRepository.findById(id);
    }

    /**
     * Create a new student with optional photo upload.
     */
    public Student createStudent(Student student, MultipartFile photo) {
        // Check for duplicate email
        if (studentRepository.findByEmailIgnoreCase(student.getEmail()).isPresent()) {
            throw new IllegalArgumentException("A student with email '" + student.getEmail() + "' already exists.");
        }

        // Upload photo to S3 if provided
        if (photo != null && !photo.isEmpty()) {
            uploadStudentPhoto(student, photo);
        }

        Student saved = studentRepository.save(student);
        log.info("Created student: {} (ID: {})", saved.getFullName(), saved.getId());
        return saved;
    }

    /**
     * Update an existing student with optional photo upload.
     */
    public Student updateStudent(Long id, Student updatedStudent, MultipartFile photo) {
        Student existing = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with ID: " + id));

        // Check for duplicate email (exclude current student)
        Optional<Student> emailCheck = studentRepository.findByEmailIgnoreCase(updatedStudent.getEmail());
        if (emailCheck.isPresent() && !emailCheck.get().getId().equals(id)) {
            throw new IllegalArgumentException("A student with email '" + updatedStudent.getEmail() + "' already exists.");
        }

        // Update fields
        existing.setFirstName(updatedStudent.getFirstName());
        existing.setLastName(updatedStudent.getLastName());
        existing.setEmail(updatedStudent.getEmail());
        existing.setPhone(updatedStudent.getPhone());
        existing.setDepartment(updatedStudent.getDepartment());
        existing.setEnrollmentDate(updatedStudent.getEnrollmentDate());

        // Upload new photo if provided
        if (photo != null && !photo.isEmpty()) {
            // Delete old photo from S3
            if (existing.getPhotoKey() != null) {
                s3StorageService.ifPresent(service -> service.deleteFile(existing.getPhotoKey()));
            }
            uploadStudentPhoto(existing, photo);
        }

        Student saved = studentRepository.save(existing);
        log.info("Updated student: {} (ID: {})", saved.getFullName(), saved.getId());
        return saved;
    }

    /**
     * Delete a student and their photo from S3.
     */
    public void deleteStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with ID: " + id));

        // Delete photo from S3
        if (student.getPhotoKey() != null) {
            s3StorageService.ifPresent(service -> service.deleteFile(student.getPhotoKey()));
        }

        studentRepository.delete(student);
        log.info("Deleted student: {} (ID: {})", student.getFullName(), id);
    }

    /**
     * Get all distinct departments.
     */
    @Transactional(readOnly = true)
    public List<String> getAllDepartments() {
        return studentRepository.findAllDepartments();
    }

    /**
     * Get total student count.
     */
    @Transactional(readOnly = true)
    public long getStudentCount() {
        return studentRepository.count();
    }

    /**
     * Upload a photo to S3 and set the URL/key on the student entity.
     */
    private void uploadStudentPhoto(Student student, MultipartFile photo) {
        if (!s3StorageService.isPresent()) {
            log.warn("S3 Storage Service is not available. Skipping photo upload for student: {}", student.getFullName());
            return;
        }
        
        try {
            String key = s3StorageService.get().uploadFile(photo, "students");
            String url = s3StorageService.get().getFileUrl(key);
            student.setPhotoKey(key);
            student.setPhotoUrl(url);
            log.info("Uploaded photo for student: {} -> {}", student.getFullName(), key);
        } catch (Exception e) {
            log.error("Failed to upload photo for student: {}", student.getFullName(), e);
            // Don't fail the whole operation if photo upload fails
        }
    }
}
