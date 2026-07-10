package com.edumate.backend.controller;

import com.edumate.backend.dto.*;
import com.edumate.backend.entity.User;
import com.edumate.backend.repository.UserRepository;
import com.edumate.backend.service.PrivateCourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/private-courses")
@RequiredArgsConstructor
public class PrivateCourseController {
  private final PrivateCourseService privateCourseService;
  private final UserRepository userRepository;

  @GetMapping("/offers")
  public ResponseEntity<List<CourseResponse>> getPrivateOffers() {
    return ResponseEntity.ok(privateCourseService.getPrivateOffers());
  }

  @GetMapping("/teacher")
  public ResponseEntity<List<CourseResponse>> getTeacherPrivateCourses() {
    User user = getCurrentUser();
    return ResponseEntity.ok(privateCourseService.getTeacherPrivateCourses(user.getId()));
  }

  @PostMapping("/enquiries")
  public ResponseEntity<CourseEnquiryResponse> sendEnquiry(@RequestBody CourseEnquiryRequest req) {
    User user = getCurrentUser();
    return ResponseEntity.ok(privateCourseService.sendEnquiry(user.getId(), req));
  }

  @GetMapping("/enquiries/mine")
  public ResponseEntity<List<CourseEnquiryResponse>> getMyEnquiries() {
    User user = getCurrentUser();
    return ResponseEntity.ok(privateCourseService.getMyEnquiries(user.getId()));
  }

  @GetMapping("/enquiries/teacher")
  public ResponseEntity<List<CourseEnquiryResponse>> getTeacherEnquiries() {
    User user = getCurrentUser();
    return ResponseEntity.ok(privateCourseService.getTeacherEnquiries(user.getId()));
  }

  @PostMapping("/enquiries/{id}/respond")
  public ResponseEntity<CourseEnquiryResponse> respondToEnquiry(@PathVariable Long id, @RequestBody Map<String, String> body) {
    User user = getCurrentUser();
    return ResponseEntity.ok(privateCourseService.respondToEnquiry(id, user.getId(), body.get("decision")));
  }

  @GetMapping("/earnings")
  public ResponseEntity<List<TeacherEarningResponse>> getEarnings() {
    User user = getCurrentUser();
    return ResponseEntity.ok(privateCourseService.getTeacherEarnings(user.getId()));
  }

  @GetMapping("/earnings/total")
  public ResponseEntity<Map<String, Double>> getTotalEarnings() {
    User user = getCurrentUser();
    return ResponseEntity.ok(Map.of("total", privateCourseService.getTotalEarnings(user.getId())));
  }

  private User getCurrentUser() {
    String email = SecurityContextHolder.getContext().getAuthentication().getName();
    return userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
  }
}
