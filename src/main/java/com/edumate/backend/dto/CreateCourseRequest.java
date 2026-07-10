package com.edumate.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateCourseRequest {
    private String title;
    private String description;
    private String color;
    private String category;
    private Boolean isPrivate;
    private Double price;
    private Boolean approvalRequired;
    private Long teacherId;
    private Integer totalModules;
}
