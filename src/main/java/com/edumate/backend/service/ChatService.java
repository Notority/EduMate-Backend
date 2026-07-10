package com.edumate.backend.service;

import com.edumate.backend.dto.ChatMessageResponse;
import com.edumate.backend.dto.ChatSessionResponse;
import com.edumate.backend.entity.ChatMessage;
import com.edumate.backend.entity.ChatSession;
import com.edumate.backend.repository.ChatMessageRepository;
import com.edumate.backend.repository.ChatSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatSessionRepository sessionRepository;
    private final ChatMessageRepository messageRepository;
    private final AIService aiService;

    public List<ChatSessionResponse> getSessions(Long userId, Long courseId) {
        List<ChatSession> sessions;
        if (courseId != null) {
            sessions = sessionRepository.findByUserIdAndCourseIdOrderByUpdatedAtDesc(userId, courseId);
        } else {
            sessions = sessionRepository.findByUserIdOrderByUpdatedAtDesc(userId);
        }
        return sessions.stream().map(this::toSessionResponse).collect(Collectors.toList());
    }

    @Transactional
    public ChatSessionResponse createSession(Long userId, Long courseId, String title) {
        ChatSession session = ChatSession.builder()
            .userId(userId)
            .courseId(courseId)
            .title(title != null ? title : "New Chat")
            .build();
        session = sessionRepository.save(session);
        return toSessionResponse(session);
    }

    @Transactional
    public void deleteSession(Long sessionId) {
        messageRepository.deleteBySessionId(sessionId);
        sessionRepository.deleteById(sessionId);
    }

    public List<ChatMessageResponse> getMessages(Long sessionId) {
        return messageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId).stream()
            .map(this::toMessageResponse).collect(Collectors.toList());
    }

    @Transactional
    public ChatMessageResponse sendMessage(Long sessionId, Long userId, String content) {
        ChatSession session = sessionRepository.findById(sessionId)
            .orElseThrow(() -> new RuntimeException("Session not found"));

        ChatMessage userMsg = ChatMessage.builder()
            .sessionId(sessionId)
            .role("user")
            .content(content)
            .build();
        messageRepository.save(userMsg);

        String aiResponse = aiService.ask(content, session.getCourseId());

        ChatMessage assistantMsg = ChatMessage.builder()
            .sessionId(sessionId)
            .role("assistant")
            .content(aiResponse)
            .build();
        messageRepository.save(assistantMsg);

        if (session.getTitle().equals("New Chat")) {
            String title = content.length() > 60 ? content.substring(0, 57) + "..." : content;
            session.setTitle(title);
        }
        session.setUpdatedAt(LocalDateTime.now());
        sessionRepository.save(session);

        return toMessageResponse(assistantMsg);
    }

    private ChatSessionResponse toSessionResponse(ChatSession s) {
        int count = messageRepository.findBySessionIdOrderByCreatedAtAsc(s.getId()).size();
        return ChatSessionResponse.builder()
            .id(s.getId()).userId(s.getUserId()).courseId(s.getCourseId())
            .title(s.getTitle()).createdAt(s.getCreatedAt()).updatedAt(s.getUpdatedAt())
            .messageCount(count).build();
    }

    private ChatMessageResponse toMessageResponse(ChatMessage m) {
        return ChatMessageResponse.builder()
            .id(m.getId()).sessionId(m.getSessionId()).role(m.getRole())
            .content(m.getContent()).createdAt(m.getCreatedAt()).build();
    }
}
