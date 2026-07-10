package com.edumate.backend.repository;

import com.edumate.backend.entity.ChatSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatSessionRepository extends JpaRepository<ChatSession, Long> {
    List<ChatSession> findByUserIdAndCourseIdOrderByUpdatedAtDesc(Long userId, Long courseId);
    List<ChatSession> findByUserIdOrderByUpdatedAtDesc(Long userId);
}
