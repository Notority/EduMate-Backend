package com.edumate.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data @Builder @AllArgsConstructor @NoArgsConstructor
public class AssignmentResponse {
  private Long id;
  private String title;
  private String description;
  private Long courseId;
  private Long teacherId;
  private LocalDateTime dueDate;
  private Integer totalPoints;
  private String status;
  private int submissionCount;
  private int gradedCount;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}
