package com.edumate.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CourseProgressResponse {
    private Long courseId;
    private String courseTitle;
    private String courseColor;
    private String teacherName;
    private Boolean syllabusCompleted;
    private Integer modulesCompleted;
    private Integer totalModules;
    private Long materialsCompleted;
    private Long totalMaterials;
    private Double averageQuizScore;
    private Integer quizzesCompleted;
    private Long totalStudyTimeMinutes;
    private Double overallProgressPercent;
}
