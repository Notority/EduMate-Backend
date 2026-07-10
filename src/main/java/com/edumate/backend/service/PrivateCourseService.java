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
public class PrivateCourseService {
  private final CourseRepository courseRepository;
  private final CourseEnquiryRepository enquiryRepository;
  private final TeacherEarningRepository earningRepository;
  private final UserRepository userRepository;

  public List<CourseResponse> getPrivateOffers() {
    return courseRepository.findByPublishedWithTeacher(true).stream()
      .filter(Course::getIsPrivate)
      .map(c -> CourseResponse.builder()
        .id(c.getId()).title(c.getTitle()).description(c.getDescription())
        .color(c.getColor()).category(c.getCategory()).published(c.getPublished())
        .isPrivate(c.getIsPrivate()).price(c.getPrice()).approvalRequired(c.getApprovalRequired())
        .teacherId(c.getTeacher().getId())
        .teacherName(c.getTeacher().getFirstName() + " " + c.getTeacher().getLastName())
        .totalModules(c.getTotalModules()).createdAt(c.getCreatedAt()).updatedAt(c.getUpdatedAt())
        .build())
      .collect(Collectors.toList());
  }

  public List<CourseResponse> getTeacherPrivateCourses(Long teacherId) {
    return courseRepository.findByTeacherId(teacherId).stream()
      .filter(Course::getIsPrivate)
      .map(c -> CourseResponse.builder()
        .id(c.getId()).title(c.getTitle()).description(c.getDescription())
        .color(c.getColor()).category(c.getCategory()).published(c.getPublished())
        .isPrivate(c.getIsPrivate()).price(c.getPrice()).approvalRequired(c.getApprovalRequired())
        .teacherId(c.getTeacher().getId())
        .teacherName(c.getTeacher().getFirstName() + " " + c.getTeacher().getLastName())
        .totalModules(c.getTotalModules()).createdAt(c.getCreatedAt()).updatedAt(c.getUpdatedAt())
        .build())
      .collect(Collectors.toList());
  }

  @Transactional
  public CourseEnquiryResponse sendEnquiry(Long studentId, CourseEnquiryRequest req) {
    Course course = courseRepository.findByIdWithTeacher(req.getCourseId())
      .orElseThrow(() -> new RuntimeException("Course not found"));
    if (!course.getIsPrivate()) throw new RuntimeException("Course is not a private offering");

    User student = userRepository.findById(studentId).orElseThrow(() -> new RuntimeException("Student not found"));

    CourseEnquiry enquiry = CourseEnquiry.builder()
      .course(course).student(student).message(req.getMessage())
      .status(EnquiryStatus.PENDING).build();
    enquiry = enquiryRepository.save(enquiry);
    return toEnquiryResponse(enquiry);
  }

  public List<CourseEnquiryResponse> getMyEnquiries(Long studentId) {
    return enquiryRepository.findByStudentId(studentId).stream()
      .map(this::toEnquiryResponse).collect(Collectors.toList());
  }

  public List<CourseEnquiryResponse> getTeacherEnquiries(Long teacherId) {
    return enquiryRepository.findByTeacherIdOrderByCreatedAtDesc(teacherId).stream()
      .map(this::toEnquiryResponse).collect(Collectors.toList());
  }

  @Transactional
  public CourseEnquiryResponse respondToEnquiry(Long enquiryId, Long teacherId, String decision) {
    CourseEnquiry e = enquiryRepository.findById(enquiryId)
      .orElseThrow(() -> new RuntimeException("Enquiry not found"));
    if (!e.getCourse().getTeacher().getId().equals(teacherId))
      throw new RuntimeException("Not authorized");

    EnquiryStatus status = "APPROVED".equalsIgnoreCase(decision) ? EnquiryStatus.APPROVED : EnquiryStatus.REJECTED;
    e.setStatus(status);
    e.setRespondedAt(LocalDateTime.now());
    e = enquiryRepository.save(e);

    if (status == EnquiryStatus.APPROVED && e.getCourse().getPrice() != null) {
      TeacherEarning earning = TeacherEarning.builder()
        .teacher(e.getCourse().getTeacher())
        .course(e.getCourse())
        .amount(e.getCourse().getPrice())
        .source("ENQUIRY_APPROVAL")
        .build();
      earningRepository.save(earning);
    }

    return toEnquiryResponse(e);
  }

  public List<TeacherEarningResponse> getTeacherEarnings(Long teacherId) {
    return earningRepository.findByTeacherId(teacherId).stream()
      .map(e -> TeacherEarningResponse.builder()
        .id(e.getId()).courseId(e.getCourse().getId())
        .courseTitle(e.getCourse().getTitle())
        .amount(e.getAmount()).source(e.getSource())
        .createdAt(e.getCreatedAt()).build())
      .collect(Collectors.toList());
  }

  public Double getTotalEarnings(Long teacherId) {
    return earningRepository.getTotalEarningsByTeacherId(teacherId);
  }

  private CourseEnquiryResponse toEnquiryResponse(CourseEnquiry e) {
    return CourseEnquiryResponse.builder()
      .id(e.getId()).courseId(e.getCourse().getId())
      .courseTitle(e.getCourse().getTitle())
      .studentId(e.getStudent().getId())
      .studentName(e.getStudent().getFirstName() + " " + e.getStudent().getLastName())
      .message(e.getMessage()).status(e.getStatus().name())
      .createdAt(e.getCreatedAt()).respondedAt(e.getRespondedAt())
      .build();
  }
}
