package com.edumate.backend.controller;

import com.edumate.backend.dto.*;
import com.edumate.backend.entity.MaterialProgress;
import com.edumate.backend.entity.User;
import com.edumate.backend.repository.UserRepository;
import com.edumate.backend.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private static final Logger log = LoggerFactory.getLogger(StudentController.class);
    private final StudentService studentService;
    private final UserRepository userRepository;

    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("pong");
    }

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

    @DeleteMapping("/enroll/{courseId}")
    public ResponseEntity<Void> leaveCourse(@PathVariable Long courseId) {
        Long studentId = getCurrentUser().getId();
        studentService.leaveCourse(studentId, courseId);
        return ResponseEntity.ok().build();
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

    @GetMapping("/courses/{courseId}/progress")
    public ResponseEntity<CourseProgressResponse> getCourseProgress(@PathVariable Long courseId) {
        Long studentId = getCurrentUser().getId();
        return ResponseEntity.ok(studentService.getCourseProgress(studentId, courseId));
    }

    @GetMapping("/courses/{courseId}/materials")
    public ResponseEntity<List<ResourceResponse>> getCourseMaterials(@PathVariable Long courseId) {
        Long studentId = getCurrentUser().getId();
        return ResponseEntity.ok(studentService.getCourseMaterials(studentId, courseId));
    }

    @PostMapping("/do-toggle")
    public ResponseEntity<MaterialProgress> toggleMaterial(
            @RequestParam Long resourceId,
            @RequestParam Long courseId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        log.info("TOGGLE: auth={}, resourceId={}, courseId={}", auth != null ? auth.getName() : "null", resourceId, courseId);
        Long studentId = getCurrentUser().getId();
        return ResponseEntity.ok(studentService.toggleMaterialCompletion(studentId, resourceId, courseId));
    }

    @GetMapping("/courses/{courseId}/materials/progress")
    public ResponseEntity<List<MaterialProgress>> getMaterialProgress(@PathVariable Long courseId) {
        Long studentId = getCurrentUser().getId();
        return ResponseEntity.ok(studentService.getCourseMaterialProgress(studentId, courseId));
    }

    @PostMapping("/study/start")
    public ResponseEntity<StudySessionResponse> startStudySession(@RequestBody Map<String, Long> body) {
        Long studentId = getCurrentUser().getId();
        return ResponseEntity.ok(studentService.startStudySession(studentId, body.get("courseId")));
    }

    @PutMapping("/study/{sessionId}/end")
    public ResponseEntity<StudySessionResponse> endStudySession(@PathVariable Long sessionId) {
        Long studentId = getCurrentUser().getId();
        return ResponseEntity.ok(studentService.endStudySession(sessionId, studentId));
    }

    @GetMapping("/study/sessions")
    public ResponseEntity<List<StudySessionResponse>> getStudySessions() {
        Long studentId = getCurrentUser().getId();
        return ResponseEntity.ok(studentService.getStudySessions(studentId));
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
    }
}
