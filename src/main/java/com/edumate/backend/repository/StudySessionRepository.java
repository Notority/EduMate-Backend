package com.edumate.backend.repository;

import com.edumate.backend.entity.StudySession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StudySessionRepository extends JpaRepository<StudySession, Long> {
    List<StudySession> findByStudentIdOrderByStartTimeDesc(Long studentId);

    @Query("SELECT COALESCE(SUM(s.durationMinutes), 0) FROM StudySession s WHERE s.student.id = :studentId")
    Long getTotalStudyMinutesByStudentId(@Param("studentId") Long studentId);

    @Query("SELECT COALESCE(SUM(s.durationMinutes), 0) FROM StudySession s WHERE s.student.id = :studentId AND s.course.id = :courseId")
    Long getTotalStudyMinutesByStudentIdAndCourseId(@Param("studentId") Long studentId, @Param("courseId") Long courseId);

    @Query("SELECT COUNT(DISTINCT CAST(s.startTime AS java.time.LocalDate)) FROM StudySession s WHERE s.student.id = :studentId")
    Long getStudyDaysCount(@Param("studentId") Long studentId);
}
