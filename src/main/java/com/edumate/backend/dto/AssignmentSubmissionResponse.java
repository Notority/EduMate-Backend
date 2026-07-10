package com.edumate.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data @Builder @AllArgsConstructor @NoArgsConstructor
public class AssignmentSubmissionResponse {
  private Long id;
  private Long assignmentId;
  private Long studentId;
  private String studentName;
  private String fileName;
  private String fileType;
  private Long fileSize;
  private String fileUrl;
  private LocalDateTime submittedAt;
  private Integer score;
  private String status;
  private LocalDateTime gradedAt;
  private String teacherNotes;
}
