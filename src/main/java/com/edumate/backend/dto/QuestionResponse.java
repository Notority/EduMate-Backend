package com.edumate.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QuestionResponse {
    private Long id;
    private Long quizId;
    private String questionText;
    private String options;
    private String correctAnswer;
    private String explanation;
    private LocalDateTime createdAt;
}
