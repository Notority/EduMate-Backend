package com.edumate.backend.controller;

import com.edumate.backend.dto.CourseRecommendation;
import com.edumate.backend.entity.User;
import com.edumate.backend.repository.UserRepository;
import com.edumate.backend.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;
    private final UserRepository userRepository;

    @GetMapping("/courses")
    public ResponseEntity<List<CourseRecommendation>> getRecommendedCourses() {
        return ResponseEntity.ok(recommendationService.getRecommendedCourses(getCurrentUser().getId()));
    }

    @GetMapping("/trending")
    public ResponseEntity<List<CourseRecommendation>> getTrendingCourses() {
        return ResponseEntity.ok(recommendationService.getTrendingCourses());
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
    }
}
