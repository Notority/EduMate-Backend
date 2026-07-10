package com.edumate.backend.repository;

import com.edumate.backend.entity.StudyGoal;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StudyGoalRepository extends JpaRepository<StudyGoal, Long> {
    List<StudyGoal> findByStudentIdOrderByCreatedAtDesc(Long studentId);
    List<StudyGoal> findByStudentIdAndStatusOrderByStartDateAsc(Long studentId, String status);
}
