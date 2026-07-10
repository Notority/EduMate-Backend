package com.edumate.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LearningProgressResponse {
    private Integer totalCoursesEnrolled;
    private Integer totalQuizzesCompleted;
    private Double averageScore;
    private Integer totalModulesCompleted;
    private Integer totalModulesAvailable;
    private Long totalStudyTimeMinutes;
    private Integer completedCourses;
    private Integer currentStreak;
    private Integer quizzesByCourse;
}

