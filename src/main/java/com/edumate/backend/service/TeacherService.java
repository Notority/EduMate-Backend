package com.edumate.backend.service;

import com.edumate.backend.dto.*;
import com.edumate.backend.entity.*;
import com.edumate.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeacherService {

    private final TeacherProfileRepository teacherProfileRepository;
    private final TeacherVerificationRepository teacherVerificationRepository;
    private final UserRepository userRepository;

    public TeacherProfileResponse getTeacherProfile(Long userId) {
        TeacherProfile profile = teacherProfileRepository.findByUserId(userId)
                .orElseGet(() -> createNewProfile(userId));
        User user = userRepository.findById(userId).orElseThrow();
        return toTeacherProfileResponse(profile, user);
    }

    @Transactional
    public TeacherProfileResponse updateTeacherProfile(Long userId, TeacherProfileRequest request) {
        TeacherProfile profile = teacherProfileRepository.findByUserId(userId)
                .orElseGet(() -> createNewProfile(userId));
        if (request.getSubjects() != null) profile.setSubjects(request.getSubjects());
        if (request.getExperienceYears() != null) profile.setExperienceYears(request.getExperienceYears());
        if (request.getEducation() != null) profile.setEducation(request.getEducation());
        if (request.getCertifications() != null) profile.setCertifications(request.getCertifications());
        if (request.getHourlyRate() != null) profile.setHourlyRate(request.getHourlyRate());
        if (request.getAvailability() != null) profile.setAvailability(request.getAvailability());
        profile = teacherProfileRepository.save(profile);
        User user = userRepository.findById(userId).orElseThrow();
        return toTeacherProfileResponse(profile, user);
    }

    public TeacherVerificationResponse getTeacherVerification(Long userId) {
        TeacherVerification verification = teacherVerificationRepository.findByUserId(userId)
                .orElseGet(() -> createNewVerification(userId));
        User user = userRepository.findById(userId).orElseThrow();
        return toTeacherVerificationResponse(verification, user);
    }

    @Transactional
    public TeacherVerificationResponse submitVerification(Long userId, TeacherVerificationRequest request) {
        TeacherVerification verification = teacherVerificationRepository.findByUserId(userId)
                .orElseGet(() -> createNewVerification(userId));
        verification.setDocumentUrl(request.getDocumentUrl());
        verification.setStatus(VerificationStatus.PENDING);
        verification.setSubmittedAt(LocalDateTime.now());
        verification = teacherVerificationRepository.save(verification);
        User user = userRepository.findById(userId).orElseThrow();
        return toTeacherVerificationResponse(verification, user);
    }

    public List<TeacherVerificationResponse> getAllPendingVerifications() {
        return teacherVerificationRepository.findAll().stream()
                .filter(v -> v.getStatus() == VerificationStatus.PENDING)
                .map(v -> toTeacherVerificationResponse(v, v.getUser()))
                .collect(Collectors.toList());
    }

    public List<TeacherVerificationResponse> getAllVerifications() {
        return teacherVerificationRepository.findAll().stream()
                .map(v -> toTeacherVerificationResponse(v, v.getUser()))
                .collect(Collectors.toList());
    }

    @Transactional
    public TeacherVerificationResponse reviewVerification(Long verificationId, ReviewVerificationRequest request) {
        TeacherVerification verification = teacherVerificationRepository.findById(verificationId).orElseThrow();
        verification.setStatus(VerificationStatus.valueOf(request.getStatus()));
        verification.setNotes(request.getNotes());
        verification.setReviewedAt(LocalDateTime.now());
        verification = teacherVerificationRepository.save(verification);
        return toTeacherVerificationResponse(verification, verification.getUser());
    }

    public List<TeacherProfileResponse> getAllTeachers() {
        return teacherProfileRepository.findAll().stream()
                .map(p -> toTeacherProfileResponse(p, p.getUser()))
                .collect(Collectors.toList());
    }

    public TeacherProfileResponse getPublicTeacherProfile(Long teacherId) {
        TeacherProfile profile = teacherProfileRepository.findById(teacherId).orElseThrow();
        return toTeacherProfileResponse(profile, profile.getUser());
    }

    private TeacherProfile createNewProfile(Long userId) {
        User user = userRepository.findById(userId).orElseThrow();
        TeacherProfile profile = TeacherProfile.builder()
                .user(user)
                .totalStudents(0)
                .totalCourses(0)
                .totalReviews(0)
                .build();
        return teacherProfileRepository.save(profile);
    }

    private TeacherVerification createNewVerification(Long userId) {
        User user = userRepository.findById(userId).orElseThrow();
        TeacherVerification verification = TeacherVerification.builder()
                .user(user)
                .status(VerificationStatus.PENDING)
                .build();
        return teacherVerificationRepository.save(verification);
    }

    private TeacherProfileResponse toTeacherProfileResponse(TeacherProfile profile, User user) {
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

    private TeacherVerificationResponse toTeacherVerificationResponse(TeacherVerification verification, User user) {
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
