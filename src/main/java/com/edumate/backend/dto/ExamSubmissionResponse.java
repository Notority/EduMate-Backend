package com.edumate.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data @Builder @AllArgsConstructor @NoArgsConstructor
public class ExamSubmissionResponse {
  private Long id;
  private Long examId;
  private Long studentId;
  private LocalDateTime startedAt;
  private LocalDateTime submittedAt;
  private Integer score;
  private String status;
  private Integer remainingSeconds;
  private LocalDateTime gradedAt;
  private String teacherNotes;
  private Boolean isAutoGraded;

  private String studentName;
}
