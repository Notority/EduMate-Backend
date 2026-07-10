package com.edumate.backend.repository;

import com.edumate.backend.entity.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    @Query("SELECT qa FROM QuizAttempt qa JOIN FETCH qa.quiz q JOIN FETCH q.course WHERE qa.student.id = :studentId ORDER BY qa.attemptedAt DESC")
    List<QuizAttempt> findByStudentIdOrderByAttemptedAtDesc(@Param("studentId") Long studentId);

    @Query("SELECT c.category, AVG(qa.score) FROM QuizAttempt qa JOIN qa.quiz q JOIN q.course c WHERE qa.student.id = :studentId AND c.category IS NOT NULL GROUP BY c.category")
    List<Object[]> getCategoryPerformance(@Param("studentId") Long studentId);
}
