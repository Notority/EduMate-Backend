package com.edumate.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@Builder
public class ResourceResponse {
    private Long id;
    private String fileName;
    private String fileType;
    private Long fileSize;
    private String url;
    private String publicId;
    private Long userId;
    private String userFullName;
    private Long courseId;
    private LocalDateTime uploadedAt;
}
