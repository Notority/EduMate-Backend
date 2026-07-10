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
public class EnrollmentResponse {
    private Long id;
    private CourseResponse course;
    private LocalDateTime enrolledAt;
    private Integer modulesCompleted;
    private Integer totalModules;
    private Long materialsCompleted;
    private Long totalMaterials;
}
