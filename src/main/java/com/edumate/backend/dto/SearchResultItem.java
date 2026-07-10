package com.edumate.backend.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SearchResultItem {
    private Long id;
    private String type;
    private String title;
    private String description;
    private String matchField;
    private String url;
    private String subtitle;
    private String imageUrl;
    private String color;
    private String category;
    private Long courseId;
}
