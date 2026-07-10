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
public class ExamScheduleResponse {
    private Long id;
    private Long courseId;
    private String courseTitle;
    private String title;
    private LocalDate examDate;
    private String weight;
    private String notes;
    private LocalDateTime createdAt;
}
