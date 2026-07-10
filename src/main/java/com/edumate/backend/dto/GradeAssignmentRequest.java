package com.edumate.backend.dto;

import lombok.Data;

@Data
public class GradeAssignmentRequest {
  private Integer score;
  private String teacherNotes;
}
