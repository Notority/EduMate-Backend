package com.edumate.backend.repository;

import com.edumate.backend.entity.SessionInvitation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SessionInvitationRepository extends JpaRepository<SessionInvitation, Long> {
    List<SessionInvitation> findBySessionIdOrderByInvitedAtAsc(Long sessionId);
    List<SessionInvitation> findByStudentIdOrderByInvitedAtDesc(Long studentId);
    Optional<SessionInvitation> findBySessionIdAndStudentId(Long sessionId, Long studentId);
}
