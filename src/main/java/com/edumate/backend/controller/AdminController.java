package com.edumate.backend.controller;

import com.edumate.backend.dto.*;
import com.edumate.backend.entity.Role;
import com.edumate.backend.entity.TeacherProfile;
import com.edumate.backend.entity.User;
import com.edumate.backend.repository.TeacherProfileRepository;
import com.edumate.backend.repository.UserRepository;
import com.edumate.backend.service.TeacherService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminController {

  private final TeacherService teacherService;
  private final UserRepository userRepository;
  private final TeacherProfileRepository teacherProfileRepository;
  private final PasswordEncoder passwordEncoder;

  @GetMapping("/teachers")
  public ResponseEntity<List<TeacherProfileResponse>> getAllTeachers() {
    return ResponseEntity.ok(teacherService.getAllTeachers());
  }

  @GetMapping("/verifications")
  public ResponseEntity<List<TeacherVerificationResponse>> getAllVerifications() {
    return ResponseEntity.ok(teacherService.getAllVerifications());
  }

  @GetMapping("/verifications/pending")
  public ResponseEntity<List<TeacherVerificationResponse>> getPendingVerifications() {
    return ResponseEntity.ok(teacherService.getAllPendingVerifications());
  }

  @PostMapping("/verifications/{id}/review")
  public ResponseEntity<TeacherVerificationResponse> reviewVerification(@PathVariable Long id, @RequestBody ReviewVerificationRequest request) {
    return ResponseEntity.ok(teacherService.reviewVerification(id, request));
  }

  @PostMapping("/teachers/create")
  public ResponseEntity<?> createTeacher(@RequestBody CreateTeacherRequest request) {
    if (userRepository.existsByEmail(request.getEmail())) {
      return ResponseEntity.badRequest().body(Map.of("message", "Email already exists"));
    }

    User teacher = new User();
    teacher.setFirstName(request.getFirstName());
    teacher.setLastName(request.getLastName());
    teacher.setEmail(request.getEmail());
    teacher.setPassword(passwordEncoder.encode(request.getPassword()));
    teacher.setRole(Role.TEACHER);
    teacher.setPhone(request.getPhone());

    User saved = userRepository.save(teacher);
    
    // Also create a TeacherProfile for new teacher
    TeacherProfile profile = TeacherProfile.builder()
        .user(saved)
        .totalStudents(0)
        .totalCourses(0)
        .totalReviews(0)
        .build();
    teacherProfileRepository.save(profile);
    
    return ResponseEntity.ok(Map.of(
        "id", saved.getId(),
        "firstName", saved.getFirstName(),
        "lastName", saved.getLastName(),
        "email", saved.getEmail(),
        "phone", saved.getPhone(),
        "role", saved.getRole()
    ));
  }
}
