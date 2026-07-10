package com.edumate.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data @Builder @AllArgsConstructor @NoArgsConstructor
public class ExamQuestionResponse {
  private Long id;
  private Long examId;
  private String questionText;
  private String options;
  private String correctAnswer;
  private Integer points;
  private Integer orderIndex;
  private String feedback;
  private LocalDateTime createdAt;
}
