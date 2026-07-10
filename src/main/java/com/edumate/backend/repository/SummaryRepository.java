package com.edumate.backend.repository;

import com.edumate.backend.entity.Summary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SummaryRepository extends JpaRepository<Summary, Long> {
    List<Summary> findByCourseIdAndUserIdOrderByCreatedAtDesc(Long courseId, Long userId);
}
