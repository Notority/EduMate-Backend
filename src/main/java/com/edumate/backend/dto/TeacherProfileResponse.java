package com.edumate.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TeacherProfileResponse {
    private Long id;
    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private String profilePicture;
    private String phone;
    private String bio;
    private String subjects;
    private Integer experienceYears;
    private String education;
    private String certifications;
    private Double hourlyRate;
    private String availability;
    private Integer totalStudents;
    private Integer totalCourses;
    private Integer totalReviews;
    private Double averageRating;
}
