package com.edumate.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateExamRequest {
  @NotBlank
  private String title;

  private String instructions;

  @NotNull
  private Long courseId;

  private String scheduledAt;

  private Integer duration;

  private Integer totalPoints;
}
