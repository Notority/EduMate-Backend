package com.edumate.backend.controller;

import com.edumate.backend.dto.GenerateSummaryRequest;
import com.edumate.backend.dto.SummaryResponse;
import com.edumate.backend.entity.User;
import com.edumate.backend.repository.UserRepository;
import com.edumate.backend.service.SummaryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/summaries")
@RequiredArgsConstructor
public class SummaryController {

    private final SummaryService summaryService;
    private final UserRepository userRepository;

    @PostMapping("/generate")
    public ResponseEntity<SummaryResponse> generate(@Valid @RequestBody GenerateSummaryRequest request) {
        Long userId = getCurrentUser().getId();
        return ResponseEntity.ok(summaryService.generate(userId, request.getCourseId(), request.getType()));
    }

    @GetMapping
    public ResponseEntity<List<SummaryResponse>> getByCourse(@RequestParam Long courseId) {
        Long userId = getCurrentUser().getId();
        return ResponseEntity.ok(summaryService.getByCourse(courseId, userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SummaryResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(summaryService.getById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        summaryService.delete(id);
        return ResponseEntity.ok().build();
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
    }
}
