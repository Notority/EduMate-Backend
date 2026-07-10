package com.edumate.backend.controller;

import com.edumate.backend.dto.ChatMessageResponse;
import com.edumate.backend.dto.ChatRequest;
import com.edumate.backend.dto.ChatSessionResponse;
import com.edumate.backend.dto.CreateSessionRequest;
import com.edumate.backend.entity.User;
import com.edumate.backend.repository.UserRepository;
import com.edumate.backend.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;
    private final UserRepository userRepository;

    @GetMapping("/sessions")
    public ResponseEntity<List<ChatSessionResponse>> getSessions(
            @RequestParam(required = false) Long courseId) {
        Long userId = getCurrentUser().getId();
        return ResponseEntity.ok(chatService.getSessions(userId, courseId));
    }

    @PostMapping("/sessions")
    public ResponseEntity<ChatSessionResponse> createSession(
            @Valid @RequestBody CreateSessionRequest request) {
        Long userId = getCurrentUser().getId();
        return ResponseEntity.ok(chatService.createSession(userId, request.getCourseId(), request.getTitle()));
    }

    @DeleteMapping("/sessions/{id}")
    public ResponseEntity<Void> deleteSession(@PathVariable Long id) {
        chatService.deleteSession(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/sessions/{id}/messages")
    public ResponseEntity<List<ChatMessageResponse>> getMessages(@PathVariable Long id) {
        return ResponseEntity.ok(chatService.getMessages(id));
    }

    @PostMapping("/sessions/{id}/messages")
    public ResponseEntity<ChatMessageResponse> sendMessage(
            @PathVariable Long id,
            @Valid @RequestBody ChatRequest request) {
        Long userId = getCurrentUser().getId();
        return ResponseEntity.ok(chatService.sendMessage(id, userId, request.getMessage()));
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
    }
}
