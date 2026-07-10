package com.edumate.backend.controller;

import com.edumate.backend.dto.*;
import com.edumate.backend.entity.User;
import com.edumate.backend.repository.UserRepository;
import com.edumate.backend.service.AssignmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/assignments")
@RequiredArgsConstructor
public class AssignmentController {
  private final AssignmentService assignmentService;
  private final UserRepository userRepository;

  @PostMapping
  public ResponseEntity<AssignmentResponse> create(@Valid @RequestBody CreateAssignmentRequest req) {
    User user = getCurrentUser();
    return ResponseEntity.ok(assignmentService.create(user.getId(), req));
  }

  @GetMapping("/teacher")
  public ResponseEntity<List<AssignmentResponse>> getTeacherAssignments(
      @RequestParam(required = false) Long courseId) {
    User user = getCurrentUser();
    return ResponseEntity.ok(assignmentService.getTeacherAssignments(user.getId(), courseId));
  }

  @GetMapping("/course/{courseId}")
  public ResponseEntity<List<AssignmentResponse>> getCourseAssignments(@PathVariable Long courseId) {
    return ResponseEntity.ok(assignmentService.getCourseAssignments(courseId));
  }

  @GetMapping("/open")
  public ResponseEntity<List<AssignmentResponse>> getOpenAssignments(@RequestParam Long courseId) {
    return ResponseEntity.ok(assignmentService.getOpenAssignments(courseId));
  }

  @GetMapping("/{id}")
  public ResponseEntity<AssignmentResponse> getById(@PathVariable Long id) {
    return ResponseEntity.ok(assignmentService.getById(id));
  }

  @PutMapping("/{id}")
  public ResponseEntity<AssignmentResponse> update(
      @PathVariable Long id, @Valid @RequestBody UpdateAssignmentRequest req) {
    User user = getCurrentUser();
    return ResponseEntity.ok(assignmentService.update(id, user.getId(), req));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    User user = getCurrentUser();
    assignmentService.delete(id, user.getId());
    return ResponseEntity.ok().build();
  }

  @PostMapping("/{assignmentId}/submit")
  public ResponseEntity<AssignmentSubmissionResponse> submit(
      @PathVariable Long assignmentId, @RequestParam("file") MultipartFile file) {
    User user = getCurrentUser();
    return ResponseEntity.ok(assignmentService.submitFile(assignmentId, user.getId(), file));
  }

  @GetMapping("/{assignmentId}/submission")
  public ResponseEntity<AssignmentSubmissionResponse> getMySubmission(@PathVariable Long assignmentId) {
    User user = getCurrentUser();
    return ResponseEntity.ok(assignmentService.getSubmission(assignmentId, user.getId()));
  }

  @GetMapping("/{assignmentId}/submissions")
  public ResponseEntity<List<AssignmentSubmissionResponse>> getSubmissions(@PathVariable Long assignmentId) {
    User user = getCurrentUser();
    return ResponseEntity.ok(assignmentService.getAssignmentSubmissions(assignmentId, user.getId()));
  }

  @GetMapping("/submissions")
  public ResponseEntity<List<AssignmentSubmissionResponse>> getMySubmissions() {
    User user = getCurrentUser();
    return ResponseEntity.ok(assignmentService.getStudentSubmissions(user.getId()));
  }

  @PutMapping("/submissions/{submissionId}/grade")
  public ResponseEntity<AssignmentSubmissionResponse> grade(
      @PathVariable Long submissionId, @Valid @RequestBody GradeAssignmentRequest req) {
    User user = getCurrentUser();
    return ResponseEntity.ok(assignmentService.gradeSubmission(submissionId, user.getId(), req));
  }

  private User getCurrentUser() {
    String email = SecurityContextHolder.getContext().getAuthentication().getName();
    return userRepository.findByEmail(email)
      .orElseThrow(() -> new RuntimeException("User not found"));
  }
}
