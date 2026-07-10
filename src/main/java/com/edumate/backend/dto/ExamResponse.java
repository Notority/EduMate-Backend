package com.edumate.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data @Builder @AllArgsConstructor @NoArgsConstructor
public class ExamResponse {
  private Long id;
  private String title;
  private String instructions;
  private Long courseId;
  private Long teacherId;
  private LocalDateTime scheduledAt;
  private Integer duration;
  private Integer totalPoints;
  private String status;
  private int questionCount;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}
