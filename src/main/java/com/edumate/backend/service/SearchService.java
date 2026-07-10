package com.edumate.backend.service;

import com.edumate.backend.dto.SearchResponse;
import com.edumate.backend.dto.SearchResultItem;
import com.edumate.backend.entity.Course;
import com.edumate.backend.entity.Resource;
import com.edumate.backend.entity.User;
import com.edumate.backend.repository.CourseRepository;
import com.edumate.backend.repository.ResourceRepository;
import com.edumate.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SearchService {

    private final CourseRepository courseRepository;
    private final ResourceRepository resourceRepository;
    private final UserRepository userRepository;

    public SearchResponse searchAll(String query) {
        List<SearchResultItem> courses = searchCourses(query);
        List<SearchResultItem> resources = searchResources(query);
        List<SearchResultItem> teachers = searchTeachers(query);

        int total = courses.size() + resources.size() + teachers.size();

        return SearchResponse.builder()
                .query(query)
                .totalResults(total)
                .courses(courses)
                .resources(resources)
                .teachers(teachers)
                .build();
    }

    public List<SearchResultItem> searchCourses(String query) {
        return courseRepository.searchFiltered(query, null, null).stream()
                .map(this::toCourseResult)
                .collect(Collectors.toList());
    }

    public List<SearchResultItem> searchResources(String query) {
        return resourceRepository.searchByFileName(query).stream()
                .map(r -> SearchResultItem.builder()
                        .id(r.getId())
                        .type("resource")
                        .title(r.getFileName())
                        .description(r.getFileType() + " - " + (r.getFileSize() / 1024) + " KB")
                        .matchField("file name")
                        .subtitle(r.getCourseId() != null ? "Course material" : "General resource")
                        .courseId(r.getCourseId())
                        .build())
                .collect(Collectors.toList());
    }

    public List<SearchResultItem> searchTeachers(String query) {
        return userRepository.searchTeachers(query).stream()
                .map(t -> SearchResultItem.builder()
                        .id(t.getId())
                        .type("teacher")
                        .title(t.getFirstName() + " " + t.getLastName())
                        .description(t.getBio() != null ? t.getBio() : "Instructor at EduMate")
                        .matchField("name")
                        .subtitle(t.getEmail())
                        .build())
                .collect(Collectors.toList());
    }

    private SearchResultItem toCourseResult(Course c) {
        return SearchResultItem.builder()
                .id(c.getId())
                .type("course")
                .title(c.getTitle())
                .description(c.getDescription())
                .matchField("title/description")
                .subtitle(c.getTeacher().getFirstName() + " " + c.getTeacher().getLastName())
                .color(c.getColor())
                .category(c.getCategory())
                .build();
    }
}
