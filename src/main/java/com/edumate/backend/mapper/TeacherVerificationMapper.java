package com.edumate.backend.mapper;

import com.edumate.backend.dto.TeacherVerificationResponse;
import com.edumate.backend.entity.TeacherVerification;
import com.edumate.backend.entity.User;
import org.springframework.stereotype.Component;

@Component
public class TeacherVerificationMapper {
    public TeacherVerificationResponse toResponse(TeacherVerification verification, User user) {
        return TeacherVerificationResponse.builder()
                .id(verification.getId())
                .userId(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .status(verification.getStatus().name())
                .documentUrl(verification.getDocumentUrl())
                .notes(verification.getNotes())
                .submittedAt(verification.getSubmittedAt())
                .reviewedAt(verification.getReviewedAt())
                .build();
    }
}
