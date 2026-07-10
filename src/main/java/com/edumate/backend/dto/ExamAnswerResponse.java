package com.edumate.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @AllArgsConstructor @NoArgsConstructor
public class ExamAnswerResponse {
  private Long id;
  private Long submissionId;
  private Long questionId;
  private String questionText;
  private String options;
  private String correctAnswer;
  private String feedback;
  private String answerText;
  private Integer points;
  private Integer pointsAwarded;
}
