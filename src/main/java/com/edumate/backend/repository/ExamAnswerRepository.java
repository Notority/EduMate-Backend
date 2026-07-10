package com.edumate.backend.repository;

import com.edumate.backend.entity.ExamAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ExamAnswerRepository extends JpaRepository<ExamAnswer, Long> {
  List<ExamAnswer> findBySubmissionId(Long submissionId);
  Optional<ExamAnswer> findBySubmissionIdAndQuestionId(Long submissionId, Long questionId);
  void deleteBySubmissionId(Long submissionId);
}
