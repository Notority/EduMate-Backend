package com.edumate.backend.controller;

import com.edumate.backend.dto.*;
import com.edumate.backend.entity.User;
import com.edumate.backend.repository.UserRepository;
import com.edumate.backend.service.TeacherService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teachers")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TeacherController {

    private final TeacherService teacherService;
    private final UserRepository userRepository;

    @GetMapping("/profile")
    public ResponseEntity<TeacherProfileResponse> getProfile() {
        Long userId = getCurrentUser().getId();
        return ResponseEntity.ok(teacherService.getTeacherProfile(userId));
    }

    @PutMapping("/profile")
    public ResponseEntity<TeacherProfileResponse> updateProfile(@RequestBody TeacherProfileRequest request) {
        Long userId = getCurrentUser().getId();
        return ResponseEntity.ok(teacherService.updateTeacherProfile(userId, request));
    }

    @GetMapping("/verification")
    public ResponseEntity<TeacherVerificationResponse> getVerification() {
        Long userId = getCurrentUser().getId();
        return ResponseEntity.ok(teacherService.getTeacherVerification(userId));
    }

    @PostMapping("/verification/submit")
    public ResponseEntity<TeacherVerificationResponse> submitVerification(@RequestBody TeacherVerificationRequest request) {
        Long userId = getCurrentUser().getId();
        return ResponseEntity.ok(teacherService.submitVerification(userId, request));
    }

    @GetMapping("/public/{id}")
    public ResponseEntity<TeacherProfileResponse> getPublicProfile(@PathVariable Long id) {
        return ResponseEntity.ok(teacherService.getPublicTeacherProfile(id));
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
    }
}
