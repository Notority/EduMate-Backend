package com.edumate.backend.repository;

import com.edumate.backend.entity.AssignmentSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AssignmentSubmissionRepository extends JpaRepository<AssignmentSubmission, Long> {
  List<AssignmentSubmission> findByAssignmentIdOrderBySubmittedAtDesc(Long assignmentId);
  Optional<AssignmentSubmission> findByAssignmentIdAndStudentId(Long assignmentId, Long studentId);
  boolean existsByAssignmentIdAndStudentId(Long assignmentId, Long studentId);
  List<AssignmentSubmission> findByStudentIdOrderBySubmittedAtDesc(Long studentId);
  int countByAssignmentId(Long assignmentId);
}
