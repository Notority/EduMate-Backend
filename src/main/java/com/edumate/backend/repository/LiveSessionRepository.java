package com.edumate.backend.repository;

import com.edumate.backend.entity.LiveSession;
import com.edumate.backend.entity.LiveSessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LiveSessionRepository extends JpaRepository<LiveSession, Long> {
  List<LiveSession> findByTeacherIdOrderByScheduledAtDesc(Long teacherId);
  List<LiveSession> findByTeacherIdAndCourseIdOrderByScheduledAtDesc(Long teacherId, Long courseId);
  List<LiveSession> findByCourseIdOrderByScheduledAtDesc(Long courseId);
  List<LiveSession> findByCourseIdAndStatusOrderByScheduledAtDesc(Long courseId, LiveSessionStatus status);
  List<LiveSession> findByStatusOrderByScheduledAtAsc(LiveSessionStatus status);
}
