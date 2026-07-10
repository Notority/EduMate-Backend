package com.edumate.backend.dto;

import lombok.Data;

@Data
public class UpdateExamRequest {
  private String title;
  private String instructions;
  private String scheduledAt;
  private Integer duration;
  private Integer totalPoints;
  private String status;
}
