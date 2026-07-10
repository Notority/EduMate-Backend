package com.edumate.backend.repository;

import com.edumate.backend.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findByQuizIdOrderByCreatedAtAsc(Long quizId);
    void deleteByQuizId(Long quizId);
}
