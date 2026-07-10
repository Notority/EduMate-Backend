package com.edumate.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GenerateSummaryRequest {
    @NotNull
    private Long courseId;

    @NotBlank
    private String type;
}
