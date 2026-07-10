package com.edumate.backend.repository;

import com.edumate.backend.entity.Exam;
import com.edumate.backend.entity.ExamStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExamRepository extends JpaRepository<Exam, Long> {
  List<Exam> findByTeacherIdOrderByCreatedAtDesc(Long teacherId);
  List<Exam> findByTeacherIdAndCourseIdOrderByCreatedAtDesc(Long teacherId, Long courseId);
  List<Exam> findByCourseIdAndStatusOrderByScheduledAtDesc(Long courseId, ExamStatus status);
  List<Exam> findByCourseIdOrderByCreatedAtDesc(Long courseId);
}
