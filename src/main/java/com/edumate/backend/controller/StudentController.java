package com.edumate.backend.controller;

import com.edumate.backend.dto.*;
import com.edumate.backend.entity.User;
import com.edumate.backend.repository.UserRepository;
import com.edumate.backend.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StudentController {
    private final StudentService studentService;
    private final UserRepository userRepository;

    @GetMapping("/courses")
    public ResponseEntity<List<CourseResponse>> getAllCourses() {
        return ResponseEntity.ok(studentService.getAllCourses());
    }

    @GetMapping("/enrollments")
    public ResponseEntity<List<EnrollmentResponse>> getStudentEnrollments() {
        Long studentId = getCurrentUser().getId();
        return ResponseEntity.ok(studentService.getStudentEnrollments(studentId));
    }

    @PostMapping("/enroll/{courseId}")
    public ResponseEntity<EnrollmentResponse> enrollInCourse(@PathVariable Long courseId) {
        Long studentId = getCurrentUser().getId();
        return ResponseEntity.ok(studentService.enrollStudent(studentId, courseId));
    }

    @GetMapping("/quiz-history")
    public ResponseEntity<List<QuizAttemptResponse>> getQuizHistory() {
        Long studentId = getCurrentUser().getId();
        return ResponseEntity.ok(studentService.getStudentQuizHistory(studentId));
    }

    @GetMapping("/progress")
    public ResponseEntity<LearningProgressResponse> getLearningProgress() {
        Long studentId = getCurrentUser().getId();
        return ResponseEntity.ok(studentService.getLearningProgress(studentId));
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
    }
}
