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
public class CourseResponse {
    private Long id;
    private String title;
    private String description;
    private String color;
    private String category;
    private Boolean published;
    private Boolean isPrivate;
    private Double price;
    private Boolean approvalRequired;
    private Long teacherId;
    private String teacherName;
    private Integer totalModules;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

