package com.edumate.backend.repository;

import com.edumate.backend.entity.SessionAttendance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SessionAttendanceRepository extends JpaRepository<SessionAttendance, Long> {
    List<SessionAttendance> findBySessionIdOrderByJoinedAtAsc(Long sessionId);
    Optional<SessionAttendance> findBySessionIdAndStudentId(Long sessionId, Long studentId);
    int countBySessionIdAndJoinedAtIsNotNull(Long sessionId);
}
