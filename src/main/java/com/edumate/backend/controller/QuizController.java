package com.edumate.backend.controller;

import com.edumate.backend.dto.GenerateQuizRequest;
import com.edumate.backend.dto.QuestionResponse;
import com.edumate.backend.dto.QuizResponse;
import com.edumate.backend.entity.User;
import com.edumate.backend.repository.UserRepository;
import com.edumate.backend.service.QuizService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quizzes")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;
    private final UserRepository userRepository;

    @PostMapping("/generate")
    public ResponseEntity<QuizResponse> generate(@Valid @RequestBody GenerateQuizRequest request) {
        Long userId = getCurrentUser().getId();
        return ResponseEntity.ok(quizService.generate(userId, request.getCourseId(), request.getType()));
    }

    @GetMapping
    public ResponseEntity<List<QuizResponse>> getByCourse(@RequestParam Long courseId) {
        Long userId = getCurrentUser().getId();
        return ResponseEntity.ok(quizService.getByCourse(userId, courseId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<QuizResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(quizService.getById(id));
    }

    @GetMapping("/{id}/questions")
    public ResponseEntity<List<QuestionResponse>> getQuestions(@PathVariable Long id) {
        return ResponseEntity.ok(quizService.getQuestions(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        quizService.delete(id);
        return ResponseEntity.ok().build();
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
    }
}
