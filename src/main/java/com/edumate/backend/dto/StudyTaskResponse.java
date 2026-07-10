package com.edumate.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StudyTaskResponse {
    private Long id;
    private Long courseId;
    private String courseTitle;
    private String courseColor;
    private Long studyGoalId;
    private String title;
    private String description;
    private LocalDate taskDate;
    private String startTime;
    private Integer durationMinutes;
    private Boolean completed;
    private String category;
    private LocalDateTime createdAt;
}
