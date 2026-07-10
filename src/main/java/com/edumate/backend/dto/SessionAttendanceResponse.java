package com.edumate.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data @Builder @AllArgsConstructor @NoArgsConstructor
public class SessionAttendanceResponse {
  private Long id;
  private Long sessionId;
  private Long studentId;
  private String studentName;
  private LocalDateTime joinedAt;
  private LocalDateTime leftAt;
  private Integer duration;
  private String status;
}
