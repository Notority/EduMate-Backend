package com.edumate.backend.repository;

import com.edumate.backend.entity.StudyTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface StudyTaskRepository extends JpaRepository<StudyTask, Long> {
    List<StudyTask> findByStudentIdOrderByTaskDateAscStartTimeAsc(Long studentId);
    List<StudyTask> findByStudentIdAndTaskDateBetweenOrderByTaskDateAscStartTimeAsc(Long studentId, LocalDate start, LocalDate end);
    List<StudyTask> findByStudyGoalIdOrderByTaskDateAsc(Long studyGoalId);
    List<StudyTask> findByStudentIdAndTaskDate(Long studentId, LocalDate date);

    @Query("SELECT COALESCE(SUM(t.durationMinutes), 0) FROM StudyTask t WHERE t.student.id = :studentId AND t.taskDate = :date")
    Long getTotalMinutesByDate(@Param("studentId") Long studentId, @Param("date") LocalDate date);

    @Query("SELECT COALESCE(SUM(t.durationMinutes), 0) FROM StudyTask t WHERE t.student.id = :studentId AND t.taskDate BETWEEN :start AND :end")
    Long getTotalMinutesBetween(@Param("studentId") Long studentId, @Param("start") LocalDate start, @Param("end") LocalDate end);
}
