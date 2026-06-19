package com.edumate.backend.mapper;

import com.edumate.backend.dto.TeacherProfileResponse;
import com.edumate.backend.entity.TeacherProfile;
import com.edumate.backend.entity.User;
import org.springframework.stereotype.Component;

@Component
public class TeacherProfileMapper {
    public TeacherProfileResponse toResponse(TeacherProfile profile, User user) {
        return TeacherProfileResponse.builder()
                .id(profile.getId())
                .userId(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .profilePicture(user.getProfilePicture())
                .phone(user.getPhone())
                .bio(user.getBio())
                .subjects(profile.getSubjects())
                .experienceYears(profile.getExperienceYears())
                .education(profile.getEducation())
                .certifications(profile.getCertifications())
                .hourlyRate(profile.getHourlyRate())
                .availability(profile.getAvailability())
                .totalStudents(profile.getTotalStudents())
                .totalCourses(profile.getTotalCourses())
                .totalReviews(profile.getTotalReviews())
                .averageRating(profile.getAverageRating())
                .build();
    }
}
