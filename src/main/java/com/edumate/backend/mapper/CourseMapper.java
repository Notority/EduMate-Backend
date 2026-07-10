package com.edumate.backend.mapper;

import com.edumate.backend.dto.CourseResponse;
import com.edumate.backend.entity.Course;
import org.springframework.stereotype.Component;

@Component
public class CourseMapper {
    public CourseResponse toResponse(Course course) {
        return CourseResponse.builder()
                .id(course.getId())
                .title(course.getTitle())
                .description(course.getDescription())
                .color(course.getColor())
                .category(course.getCategory())
                .published(course.getPublished())
                .isPrivate(course.getIsPrivate())
                .price(course.getPrice())
                .approvalRequired(course.getApprovalRequired())
                .teacherId(course.getTeacher().getId())
                .teacherName(course.getTeacher().getFirstName() + " " + course.getTeacher().getLastName())
                .totalModules(course.getTotalModules())
                .createdAt(course.getCreatedAt())
                .updatedAt(course.getUpdatedAt())
                .build();
    }
}
