package com.edumate.backend.repository;

import com.edumate.backend.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
    List<Quiz> findByUserIdAndCourseIdOrderByCreatedAtDesc(Long userId, Long courseId);
}
