package com.learning.aws_ec2_s3.controller;

import com.learning.aws_ec2_s3.model.Student;
import com.learning.aws_ec2_s3.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequiredArgsConstructor
@Slf4j
public class StudentController {

    private final StudentService studentService;

    /**
     * Home page — redirect to student list.
     */
    @GetMapping("/")
    public String home() {
        return "redirect:/students";
    }

    /**
     * List all students with search, filter, pagination, and sorting.
     */
    @GetMapping("/students")
    public String listStudents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String department,
            Model model) {

        Page<Student> studentPage = studentService.searchStudents(keyword, department, page, size, sortBy, sortDir);
        List<String> departments = studentService.getAllDepartments();

        model.addAttribute("students", studentPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", studentPage.getTotalPages());
        model.addAttribute("totalItems", studentPage.getTotalElements());
        model.addAttribute("pageSize", size);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");
        model.addAttribute("keyword", keyword);
        model.addAttribute("department", department);
        model.addAttribute("departments", departments);
        model.addAttribute("studentCount", studentService.getStudentCount());

        return "students/list";
    }

    /**
     * Show the create student form.
     */
    @GetMapping("/students/new")
    public String showCreateForm(Model model) {
        Student student = new Student();
        student.setEnrollmentDate(LocalDate.now());
        model.addAttribute("student", student);
        model.addAttribute("pageTitle", "Add New Student");
        return "students/form";
    }

    /**
     * Handle student creation.
     */
    @PostMapping("/students")
    public String createStudent(
            @Valid @ModelAttribute("student") Student student,
            BindingResult bindingResult,
            @RequestParam(value = "photo", required = false) MultipartFile photo,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", "Add New Student");
            return "students/form";
        }

        try {
            studentService.createStudent(student, photo);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Student '" + student.getFullName() + "' has been created successfully!");
            return "redirect:/students";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("pageTitle", "Add New Student");
            return "students/form";
        }
    }

    /**
     * View student details.
     */
    @GetMapping("/students/{id}")
    public String viewStudent(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return studentService.getStudentById(id)
                .map(student -> {
                    model.addAttribute("student", student);
                    return "students/view";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage", "Student not found with ID: " + id);
                    return "redirect:/students";
                });
    }

    /**
     * Show the edit student form.
     */
    @GetMapping("/students/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return studentService.getStudentById(id)
                .map(student -> {
                    model.addAttribute("student", student);
                    model.addAttribute("pageTitle", "Edit Student");
                    return "students/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage", "Student not found with ID: " + id);
                    return "redirect:/students";
                });
    }

    /**
     * Handle student update.
     */
    @PostMapping("/students/{id}")
    public String updateStudent(
            @PathVariable Long id,
            @Valid @ModelAttribute("student") Student student,
            BindingResult bindingResult,
            @RequestParam(value = "photo", required = false) MultipartFile photo,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", "Edit Student");
            return "students/form";
        }

        try {
            studentService.updateStudent(id, student, photo);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Student '" + student.getFullName() + "' has been updated successfully!");
            return "redirect:/students";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("pageTitle", "Edit Student");
            return "students/form";
        }
    }

    /**
     * Delete a student.
     */
    @PostMapping("/students/{id}/delete")
    public String deleteStudent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            studentService.deleteStudent(id);
            redirectAttributes.addFlashAttribute("successMessage", "Student has been deleted successfully!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/students";
    }

    @GetMapping("/test-s3")
    @ResponseBody
    public String testS3() {
        try {
            // Check if S3StorageService is available via StudentService (we can't access the private field directly, but we can call a method or autowire it)
            return "Test S3 endpoint reached. Check the console.";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }
}
