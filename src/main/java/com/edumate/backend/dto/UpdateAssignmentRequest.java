package com.edumate.backend.dto;

import lombok.Data;

@Data
public class UpdateAssignmentRequest {
  private String title;
  private String description;
  private String dueDate;
  private Integer totalPoints;
  private String status;
}
