package com.edumate.backend.controller;

import com.edumate.backend.dto.SearchResponse;
import com.edumate.backend.dto.SearchResultItem;
import com.edumate.backend.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping
    public ResponseEntity<SearchResponse> search(@RequestParam String q) {
        return ResponseEntity.ok(searchService.searchAll(q));
    }

    @GetMapping("/courses")
    public ResponseEntity<List<SearchResultItem>> searchCourses(@RequestParam String q) {
        return ResponseEntity.ok(searchService.searchCourses(q));
    }

    @GetMapping("/resources")
    public ResponseEntity<List<SearchResultItem>> searchResources(@RequestParam String q) {
        return ResponseEntity.ok(searchService.searchResources(q));
    }

    @GetMapping("/teachers")
    public ResponseEntity<List<SearchResultItem>> searchTeachers(@RequestParam String q) {
        return ResponseEntity.ok(searchService.searchTeachers(q));
    }
}
