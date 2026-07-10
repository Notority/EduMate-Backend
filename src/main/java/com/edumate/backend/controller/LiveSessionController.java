package com.edumate.backend.controller;

import com.edumate.backend.dto.*;
import com.edumate.backend.entity.User;
import com.edumate.backend.repository.UserRepository;
import com.edumate.backend.service.LiveSessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/live-sessions")
@RequiredArgsConstructor
public class LiveSessionController {
  private final LiveSessionService liveSessionService;
  private final UserRepository userRepository;

  @PostMapping
  public ResponseEntity<LiveSessionResponse> create(@Valid @RequestBody CreateLiveSessionRequest req) {
    User user = getCurrentUser();
    return ResponseEntity.ok(liveSessionService.create(user.getId(), req));
  }

  @GetMapping("/teacher")
  public ResponseEntity<List<LiveSessionResponse>> getTeacherSessions(
      @RequestParam(required = false) Long courseId) {
    User user = getCurrentUser();
    return ResponseEntity.ok(liveSessionService.getTeacherSessions(user.getId(), courseId));
  }

  @GetMapping("/course/{courseId}")
  public ResponseEntity<List<LiveSessionResponse>> getCourseSessions(@PathVariable Long courseId) {
    return ResponseEntity.ok(liveSessionService.getCourseSessions(courseId));
  }

  @GetMapping("/upcoming")
  public ResponseEntity<List<LiveSessionResponse>> getUpcoming(@RequestParam Long courseId) {
    return ResponseEntity.ok(liveSessionService.getUpcomingSessions(courseId));
  }

  @GetMapping("/{id}")
  public ResponseEntity<LiveSessionResponse> getById(@PathVariable Long id) {
    return ResponseEntity.ok(liveSessionService.getById(id));
  }

  @PutMapping("/{id}")
  public ResponseEntity<LiveSessionResponse> update(
      @PathVariable Long id, @Valid @RequestBody UpdateLiveSessionRequest req) {
    User user = getCurrentUser();
    return ResponseEntity.ok(liveSessionService.update(id, user.getId(), req));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    User user = getCurrentUser();
    liveSessionService.delete(id, user.getId());
    return ResponseEntity.ok().build();
  }

  @PostMapping("/{id}/start")
  public ResponseEntity<LiveSessionResponse> start(@PathVariable Long id) {
    User user = getCurrentUser();
    return ResponseEntity.ok(liveSessionService.startSession(id, user.getId()));
  }

  @PostMapping("/{id}/end")
  public ResponseEntity<LiveSessionResponse> end(@PathVariable Long id) {
    User user = getCurrentUser();
    return ResponseEntity.ok(liveSessionService.endSession(id, user.getId()));
  }

  @PostMapping("/{sessionId}/join")
  public ResponseEntity<SessionAttendanceResponse> join(@PathVariable Long sessionId) {
    User user = getCurrentUser();
    return ResponseEntity.ok(liveSessionService.joinSession(sessionId, user.getId()));
  }

  @PostMapping("/{sessionId}/leave")
  public ResponseEntity<SessionAttendanceResponse> leave(@PathVariable Long sessionId) {
    User user = getCurrentUser();
    return ResponseEntity.ok(liveSessionService.leaveSession(sessionId, user.getId()));
  }

  @GetMapping("/{sessionId}/attendance")
  public ResponseEntity<List<SessionAttendanceResponse>> getAttendance(@PathVariable Long sessionId) {
    User user = getCurrentUser();
    return ResponseEntity.ok(liveSessionService.getAttendance(sessionId, user.getId()));
  }

  @GetMapping("/{sessionId}/my-attendance")
  public ResponseEntity<SessionAttendanceResponse> getMyAttendance(@PathVariable Long sessionId) {
    User user = getCurrentUser();
    SessionAttendanceResponse res = liveSessionService.getMyAttendance(sessionId, user.getId());
    return res != null ? ResponseEntity.ok(res) : ResponseEntity.noContent().build();
  }

  private User getCurrentUser() {
    String email = SecurityContextHolder.getContext().getAuthentication().getName();
    return userRepository.findByEmail(email)
      .orElseThrow(() -> new RuntimeException("User not found"));
  }
}
