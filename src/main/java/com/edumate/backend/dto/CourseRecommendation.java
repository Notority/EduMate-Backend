package com.edumate.backend.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CourseRecommendation {
    private Long courseId;
    private String title;
    private String description;
    private String color;
    private String category;
    private String teacherName;
    private String reason;
    private double score;
}
