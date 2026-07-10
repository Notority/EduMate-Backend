package com.edumate.backend.controller;

import com.edumate.backend.dto.*;
import com.edumate.backend.entity.User;
import com.edumate.backend.repository.UserRepository;
import com.edumate.backend.service.ExamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/exams")
@RequiredArgsConstructor
public class ExamController {
  private final ExamService examService;
  private final UserRepository userRepository;

  @PostMapping
  public ResponseEntity<ExamResponse> create(@Valid @RequestBody CreateExamRequest req) {
    User user = getCurrentUser();
    return ResponseEntity.ok(examService.createExam(user.getId(), req));
  }

  @GetMapping("/teacher")
  public ResponseEntity<List<ExamResponse>> getTeacherExams(
      @RequestParam(required = false) Long courseId) {
    User user = getCurrentUser();
    return ResponseEntity.ok(examService.getTeacherExams(user.getId(), courseId));
  }

  @GetMapping("/course/{courseId}")
  public ResponseEntity<List<ExamResponse>> getCourseExams(@PathVariable Long courseId) {
    return ResponseEntity.ok(examService.getCourseExams(courseId));
  }

  @GetMapping("/available")
  public ResponseEntity<List<ExamResponse>> getAvailableExams(@RequestParam Long courseId) {
    return ResponseEntity.ok(examService.getAvailableExams(courseId));
  }

  @GetMapping("/{id}")
  public ResponseEntity<ExamResponse> getById(@PathVariable Long id) {
    return ResponseEntity.ok(examService.getExamById(id));
  }

  @PutMapping("/{id}")
  public ResponseEntity<ExamResponse> update(
      @PathVariable Long id, @Valid @RequestBody UpdateExamRequest req) {
    User user = getCurrentUser();
    return ResponseEntity.ok(examService.updateExam(id, user.getId(), req));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    User user = getCurrentUser();
    examService.deleteExam(id, user.getId());
    return ResponseEntity.ok().build();
  }

  @PostMapping("/{examId}/questions")
  public ResponseEntity<ExamQuestionResponse> addQuestion(
      @PathVariable Long examId, @Valid @RequestBody CreateQuestionRequest req) {
    User user = getCurrentUser();
    return ResponseEntity.ok(examService.addQuestion(examId, user.getId(), req));
  }

  @GetMapping("/{examId}/questions")
  public ResponseEntity<List<ExamQuestionResponse>> getQuestions(@PathVariable Long examId) {
    return ResponseEntity.ok(examService.getQuestions(examId));
  }

  @PutMapping("/{examId}/questions/{questionId}")
  public ResponseEntity<ExamQuestionResponse> updateQuestion(
      @PathVariable Long examId, @PathVariable Long questionId,
      @Valid @RequestBody CreateQuestionRequest req) {
    User user = getCurrentUser();
    return ResponseEntity.ok(examService.updateQuestion(examId, questionId, user.getId(), req));
  }

  @DeleteMapping("/{examId}/questions/{questionId}")
  public ResponseEntity<Void> deleteQuestion(
      @PathVariable Long examId, @PathVariable Long questionId) {
    User user = getCurrentUser();
    examService.deleteQuestion(examId, questionId, user.getId());
    return ResponseEntity.ok().build();
  }

  @PostMapping("/{examId}/start")
  public ResponseEntity<ExamSubmissionResponse> startExam(@PathVariable Long examId) {
    User user = getCurrentUser();
    return ResponseEntity.ok(examService.startExam(examId, user.getId()));
  }

  @PostMapping("/{examId}/submit")
  public ResponseEntity<ExamSubmissionResponse> submitExam(
      @PathVariable Long examId, @Valid @RequestBody SubmitExamRequest req) {
    User user = getCurrentUser();
    return ResponseEntity.ok(examService.submitExam(examId, user.getId(), req));
  }

  @GetMapping("/{examId}/submission")
  public ResponseEntity<ExamSubmissionResponse> getSubmission(@PathVariable Long examId) {
    User user = getCurrentUser();
    return ResponseEntity.ok(examService.getSubmission(examId, user.getId()));
  }

  @GetMapping("/submissions")
  public ResponseEntity<List<ExamSubmissionResponse>> getMySubmissions() {
    User user = getCurrentUser();
    return ResponseEntity.ok(examService.getStudentSubmissions(user.getId()));
  }

  @GetMapping("/submissions/{submissionId}/answers")
  public ResponseEntity<List<ExamAnswerResponse>> getSubmissionAnswers(
      @PathVariable Long submissionId) {
    User user = getCurrentUser();
    return ResponseEntity.ok(examService.getSubmissionAnswers(submissionId, user.getId()));
  }

  @GetMapping("/{examId}/submissions")
  public ResponseEntity<List<ExamSubmissionResponse>> getExamSubmissions(
      @PathVariable Long examId) {
    User user = getCurrentUser();
    return ResponseEntity.ok(examService.getExamSubmissions(examId, user.getId()));
  }

  @PutMapping("/submissions/{submissionId}/grade")
  public ResponseEntity<ExamSubmissionResponse> gradeSubmission(
      @PathVariable Long submissionId, @Valid @RequestBody GradeSubmissionRequest req) {
    User user = getCurrentUser();
    return ResponseEntity.ok(examService.gradeSubmission(submissionId, user.getId(), req));
  }

  @PostMapping("/{examId}/publish-grades")
  public ResponseEntity<List<ExamSubmissionResponse>> publishGrades(@PathVariable Long examId) {
    User user = getCurrentUser();
    return ResponseEntity.ok(examService.publishGrades(examId, user.getId()));
  }

  private User getCurrentUser() {
    String email = SecurityContextHolder.getContext().getAuthentication().getName();
    return userRepository.findByEmail(email)
      .orElseThrow(() -> new RuntimeException("User not found"));
  }
}
