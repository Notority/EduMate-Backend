package com.edumate.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "exam_answers")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ExamAnswer {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "submission_id", nullable = false)
  private Long submissionId;

  @Column(name = "question_id", nullable = false)
  private Long questionId;

  @Column(name = "answer_text", columnDefinition = "TEXT")
  private String answerText;

  @Column(name = "points_awarded")
  private Integer pointsAwarded;
}
