package com.edumate.backend.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class SearchResponse {
    private String query;
    private int totalResults;
    private List<SearchResultItem> courses;
    private List<SearchResultItem> resources;
    private List<SearchResultItem> teachers;
}
