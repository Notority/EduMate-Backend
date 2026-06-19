package com.edumate.backend.service;

import com.edumate.backend.dto.*;
import com.edumate.backend.entity.*;
import com.edumate.backend.mapper.*;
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
    private final TeacherProfileMapper profileMapper;
    private final TeacherVerificationMapper verificationMapper;

    public TeacherProfileResponse getTeacherProfile(Long userId) {
        TeacherProfile profile = teacherProfileRepository.findByUserId(userId)
                .orElseGet(() -> createNewProfile(userId));
        User user = userRepository.findById(userId).orElseThrow();
        return profileMapper.toResponse(profile, user);
    }

    @Transactional
    public TeacherProfileResponse updateTeacherProfile(Long userId, TeacherProfileRequest request) {
        User user = userRepository.findById(userId).orElseThrow();
        updateUserFields(user, request);

        TeacherProfile profile = teacherProfileRepository.findByUserId(userId)
                .orElseGet(() -> createNewProfile(userId));
        updateProfileFields(profile, request);

        return profileMapper.toResponse(teacherProfileRepository.save(profile), userRepository.save(user));
    }

    public TeacherVerificationResponse getTeacherVerification(Long userId) {
        TeacherVerification verification = teacherVerificationRepository.findByUserId(userId)
                .orElseGet(() -> createNewVerification(userId));
        return verificationMapper.toResponse(verification, userRepository.findById(userId).orElseThrow());
    }

    @Transactional
    public TeacherVerificationResponse submitVerification(Long userId, TeacherVerificationRequest request) {
        TeacherVerification verification = teacherVerificationRepository.findByUserId(userId)
                .orElseGet(() -> createNewVerification(userId));
        verification.setDocumentUrl(request.getDocumentUrl());
        verification.setStatus(VerificationStatus.PENDING);
        verification.setSubmittedAt(LocalDateTime.now());
        return verificationMapper.toResponse(teacherVerificationRepository.save(verification), userRepository.findById(userId).orElseThrow());
    }

    public List<TeacherVerificationResponse> getAllPendingVerifications() {
        return teacherVerificationRepository.findAll().stream()
                .filter(v -> v.getStatus() == VerificationStatus.PENDING)
                .map(v -> verificationMapper.toResponse(v, v.getUser()))
                .collect(Collectors.toList());
    }

    public List<TeacherVerificationResponse> getAllVerifications() {
        return teacherVerificationRepository.findAll().stream()
                .map(v -> verificationMapper.toResponse(v, v.getUser()))
                .collect(Collectors.toList());
    }

    @Transactional
    public TeacherVerificationResponse reviewVerification(Long verificationId, ReviewVerificationRequest request) {
        TeacherVerification verification = teacherVerificationRepository.findById(verificationId).orElseThrow();
        verification.setStatus(VerificationStatus.valueOf(request.getStatus()));
        verification.setNotes(request.getNotes());
        verification.setReviewedAt(LocalDateTime.now());
        return verificationMapper.toResponse(teacherVerificationRepository.save(verification), verification.getUser());
    }

    public List<TeacherProfileResponse> getAllTeachers() {
        return teacherProfileRepository.findAll().stream()
                .map(p -> profileMapper.toResponse(p, p.getUser()))
                .collect(Collectors.toList());
    }

    public TeacherProfileResponse getPublicTeacherProfile(Long teacherId) {
        TeacherProfile profile = teacherProfileRepository.findById(teacherId).orElseThrow();
        return profileMapper.toResponse(profile, profile.getUser());
    }

    private TeacherProfile createNewProfile(Long userId) {
        TeacherProfile profile = TeacherProfile.builder()
                .user(userRepository.findById(userId).orElseThrow())
                .totalStudents(0)
                .totalCourses(0)
                .totalReviews(0)
                .build();
        return teacherProfileRepository.save(profile);
    }

    private TeacherVerification createNewVerification(Long userId) {
        TeacherVerification verification = TeacherVerification.builder()
                .user(userRepository.findById(userId).orElseThrow())
                .status(VerificationStatus.PENDING)
                .build();
        return teacherVerificationRepository.save(verification);
    }

    private void updateUserFields(User user, TeacherProfileRequest request) {
        if (request.getFirstName() != null) user.setFirstName(request.getFirstName());
        if (request.getLastName() != null) user.setLastName(request.getLastName());
        if (request.getEmail() != null) user.setEmail(request.getEmail());
        if (request.getPhone() != null) user.setPhone(request.getPhone());
    }

    private void updateProfileFields(TeacherProfile profile, TeacherProfileRequest request) {
        if (request.getSubjects() != null) profile.setSubjects(request.getSubjects());
        if (request.getExperienceYears() != null) profile.setExperienceYears(request.getExperienceYears());
        if (request.getEducation() != null) profile.setEducation(request.getEducation());
        if (request.getCertifications() != null) profile.setCertifications(request.getCertifications());
        if (request.getHourlyRate() != null) profile.setHourlyRate(request.getHourlyRate());
        if (request.getAvailability() != null) profile.setAvailability(request.getAvailability());
    }
}
