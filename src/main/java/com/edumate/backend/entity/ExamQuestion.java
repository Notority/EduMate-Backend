package com.edumate.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "exam_questions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ExamQuestion {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "exam_id", nullable = false)
  private Long examId;

  @Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
  private String questionText;

  @Column(columnDefinition = "TEXT")
  private String options;

  @Column(name = "correct_answer", nullable = false, columnDefinition = "TEXT")
  private String correctAnswer;

  @Column(nullable = false)
  @Builder.Default
  private Integer points = 1;

  @Column(name = "order_index", nullable = false)
  @Builder.Default
  private Integer orderIndex = 0;

  @Column(columnDefinition = "TEXT")
  private String feedback;

  @Column(name = "created_at", nullable = false)
  @Builder.Default
  private LocalDateTime createdAt = LocalDateTime.now();
}
