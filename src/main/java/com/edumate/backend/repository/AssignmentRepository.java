package com.edumate.backend.repository;

import com.edumate.backend.entity.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
  List<Assignment> findByTeacherIdOrderByCreatedAtDesc(Long teacherId);
  List<Assignment> findByTeacherIdAndCourseIdOrderByCreatedAtDesc(Long teacherId, Long courseId);
  List<Assignment> findByCourseIdAndStatusOrderByDueDateAsc(Long courseId, String status);
  List<Assignment> findByCourseIdOrderByCreatedAtDesc(Long courseId);
}
