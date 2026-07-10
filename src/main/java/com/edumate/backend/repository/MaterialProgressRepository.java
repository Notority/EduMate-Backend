package com.edumate.backend.repository;

import com.edumate.backend.entity.MaterialProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MaterialProgressRepository extends JpaRepository<MaterialProgress, Long> {
    List<MaterialProgress> findByStudentIdAndCourseId(Long studentId, Long courseId);
    Optional<MaterialProgress> findByStudentIdAndResourceId(Long studentId, Long resourceId);
    long countByStudentIdAndCourseIdAndCompletedTrue(Long studentId, Long courseId);
}
