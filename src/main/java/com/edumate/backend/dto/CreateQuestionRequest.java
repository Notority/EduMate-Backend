package com.edumate.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateQuestionRequest {
  @NotBlank
  private String questionText;

  private String options;

  @NotBlank
  private String correctAnswer;

  private Integer points;

  private Integer orderIndex;

  private String feedback;
}
