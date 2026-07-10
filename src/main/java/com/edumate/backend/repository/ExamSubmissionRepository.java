package com.edumate.backend.repository;

import com.edumate.backend.entity.ExamSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ExamSubmissionRepository extends JpaRepository<ExamSubmission, Long> {
  List<ExamSubmission> findByStudentIdOrderByStartedAtDesc(Long studentId);
  List<ExamSubmission> findByExamIdOrderByStartedAtDesc(Long examId);
  Optional<ExamSubmission> findByExamIdAndStudentId(Long examId, Long studentId);
  boolean existsByExamIdAndStudentId(Long examId, Long studentId);
}
