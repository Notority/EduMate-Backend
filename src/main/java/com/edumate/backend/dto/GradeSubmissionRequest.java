package com.edumate.backend.dto;

import lombok.Data;
import java.util.List;

@Data
public class GradeSubmissionRequest {
  private List<QuestionGrade> questions;
  private String teacherNotes;

  @Data
  public static class QuestionGrade {
    private Long questionId;
    private Integer pointsAwarded;
  }
}
