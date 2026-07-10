package com.edumate.backend.dto;

import lombok.Data;
import java.util.List;

@Data
public class SubmitExamRequest {
  private List<AnswerEntry> answers;

  @Data
  public static class AnswerEntry {
    private Long questionId;
    private String answerText;
  }
}
