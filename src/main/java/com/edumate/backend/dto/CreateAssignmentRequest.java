package com.edumate.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateAssignmentRequest {
  @NotBlank
  private String title;

  private String description;

  @NotNull
  private Long courseId;

  private String dueDate;

  private Integer totalPoints;
}
