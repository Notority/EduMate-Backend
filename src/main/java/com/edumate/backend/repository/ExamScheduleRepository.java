package com.edumate.backend.repository;

import com.edumate.backend.entity.ExamSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface ExamScheduleRepository extends JpaRepository<ExamSchedule, Long> {
    List<ExamSchedule> findByStudentIdOrderByExamDateAsc(Long studentId);
    List<ExamSchedule> findByStudentIdAndExamDateBetweenOrderByExamDateAsc(Long studentId, LocalDate start, LocalDate end);
}
