package com.edumate.backend.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.edumate.backend.dto.*;
import com.edumate.backend.entity.Assignment;
import com.edumate.backend.entity.AssignmentSubmission;
import com.edumate.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AssignmentService {
  private final AssignmentRepository assignmentRepository;
  private final AssignmentSubmissionRepository submissionRepository;
  private final UserRepository userRepository;
  private final Cloudinary cloudinary;

  public AssignmentResponse toResponse(Assignment a) {
    int subCount = submissionRepository.countByAssignmentId(a.getId());
    int gradedCount = (int) submissionRepository.findByAssignmentIdOrderBySubmittedAtDesc(a.getId())
      .stream().filter(s -> "GRADED".equals(s.getStatus())).count();
    return AssignmentResponse.builder()
      .id(a.getId()).title(a.getTitle()).description(a.getDescription())
      .courseId(a.getCourseId()).teacherId(a.getTeacherId())
      .dueDate(a.getDueDate()).totalPoints(a.getTotalPoints())
      .status(a.getStatus()).submissionCount(subCount).gradedCount(gradedCount)
      .createdAt(a.getCreatedAt()).updatedAt(a.getUpdatedAt()).build();
  }

  private AssignmentSubmissionResponse toSubmissionResponse(AssignmentSubmission s) {
    String studentName = userRepository.findById(s.getStudentId())
      .map(u -> u.getFirstName() + " " + u.getLastName()).orElse(null);
    return AssignmentSubmissionResponse.builder()
      .id(s.getId()).assignmentId(s.getAssignmentId()).studentId(s.getStudentId())
      .studentName(studentName).fileName(s.getFileName()).fileType(s.getFileType())
      .fileSize(s.getFileSize()).fileUrl(s.getFileUrl()).submittedAt(s.getSubmittedAt())
      .score(s.getScore()).status(s.getStatus()).gradedAt(s.getGradedAt())
      .teacherNotes(s.getTeacherNotes()).build();
  }

  @Transactional
  public AssignmentResponse create(Long teacherId, CreateAssignmentRequest req) {
    LocalDateTime dueDate = req.getDueDate() != null
      ? LocalDateTime.parse(req.getDueDate()) : null;
    Assignment assignment = Assignment.builder()
      .title(req.getTitle()).description(req.getDescription())
      .courseId(req.getCourseId()).teacherId(teacherId)
      .dueDate(dueDate)
      .totalPoints(req.getTotalPoints() != null ? req.getTotalPoints() : 100)
      .status("DRAFT").build();
    assignment = assignmentRepository.save(assignment);
    return toResponse(assignment);
  }

  public List<AssignmentResponse> getTeacherAssignments(Long teacherId, Long courseId) {
    List<Assignment> list;
    if (courseId != null) {
      list = assignmentRepository.findByTeacherIdAndCourseIdOrderByCreatedAtDesc(teacherId, courseId);
    } else {
      list = assignmentRepository.findByTeacherIdOrderByCreatedAtDesc(teacherId);
    }
    return list.stream().map(this::toResponse).collect(Collectors.toList());
  }

  public List<AssignmentResponse> getCourseAssignments(Long courseId) {
    return assignmentRepository.findByCourseIdOrderByCreatedAtDesc(courseId)
      .stream().map(this::toResponse).collect(Collectors.toList());
  }

  public List<AssignmentResponse> getOpenAssignments(Long courseId) {
    return assignmentRepository.findByCourseIdAndStatusOrderByDueDateAsc(courseId, "OPEN")
      .stream().map(this::toResponse).collect(Collectors.toList());
  }

  public AssignmentResponse getById(Long id) {
    return toResponse(assignmentRepository.findById(id)
      .orElseThrow(() -> new RuntimeException("Assignment not found")));
  }

  @Transactional
  public AssignmentResponse update(Long id, Long teacherId, UpdateAssignmentRequest req) {
    Assignment a = assignmentRepository.findById(id)
      .orElseThrow(() -> new RuntimeException("Assignment not found"));
    if (!a.getTeacherId().equals(teacherId)) throw new RuntimeException("Not authorized");
    if (req.getTitle() != null) a.setTitle(req.getTitle());
    if (req.getDescription() != null) a.setDescription(req.getDescription());
    if (req.getDueDate() != null) a.setDueDate(LocalDateTime.parse(req.getDueDate()));
    if (req.getTotalPoints() != null) a.setTotalPoints(req.getTotalPoints());
    if (req.getStatus() != null) a.setStatus(req.getStatus());
    a.setUpdatedAt(LocalDateTime.now());
    return toResponse(assignmentRepository.save(a));
  }

  @Transactional
  public void delete(Long id, Long teacherId) {
    Assignment a = assignmentRepository.findById(id)
      .orElseThrow(() -> new RuntimeException("Assignment not found"));
    if (!a.getTeacherId().equals(teacherId)) throw new RuntimeException("Not authorized");
    assignmentRepository.delete(a);
  }

  @Transactional
  public AssignmentSubmissionResponse submitFile(Long assignmentId, Long studentId, MultipartFile file) {
    Assignment assignment = assignmentRepository.findById(assignmentId)
      .orElseThrow(() -> new RuntimeException("Assignment not found"));
    if (!"OPEN".equals(assignment.getStatus()))
      throw new RuntimeException("Assignment is not open for submissions");

    if (submissionRepository.existsByAssignmentIdAndStudentId(assignmentId, studentId)) {
      throw new RuntimeException("You already submitted to this assignment");
    }

    try {
      Map<?, ?> uploadResult = cloudinary.uploader().upload(file.getBytes(),
        ObjectUtils.asMap("resource_type", "auto", "folder", "edumate/assignments/" + studentId));
      String url = (String) uploadResult.get("secure_url");
      String publicId = (String) uploadResult.get("public_id");

      AssignmentSubmission submission = AssignmentSubmission.builder()
        .assignmentId(assignmentId).studentId(studentId)
        .fileName(file.getOriginalFilename() != null ? file.getOriginalFilename() : "unknown")
        .fileType(file.getContentType() != null ? file.getContentType() : "application/octet-stream")
        .fileSize(file.getSize()).fileUrl(url).publicId(publicId).build();
      submission = submissionRepository.save(submission);
      return toSubmissionResponse(submission);
    } catch (Exception e) {
      throw new RuntimeException("Failed to upload file: " + e.getMessage());
    }
  }

  public AssignmentSubmissionResponse getSubmission(Long assignmentId, Long studentId) {
    AssignmentSubmission s = submissionRepository.findByAssignmentIdAndStudentId(assignmentId, studentId)
      .orElse(null);
    return s != null ? toSubmissionResponse(s) : null;
  }

  public List<AssignmentSubmissionResponse> getAssignmentSubmissions(Long assignmentId, Long teacherId) {
    Assignment a = assignmentRepository.findById(assignmentId)
      .orElseThrow(() -> new RuntimeException("Assignment not found"));
    if (!a.getTeacherId().equals(teacherId)) throw new RuntimeException("Not authorized");
    return submissionRepository.findByAssignmentIdOrderBySubmittedAtDesc(assignmentId)
      .stream().map(this::toSubmissionResponse).collect(Collectors.toList());
  }

  public List<AssignmentSubmissionResponse> getStudentSubmissions(Long studentId) {
    return submissionRepository.findByStudentIdOrderBySubmittedAtDesc(studentId)
      .stream().map(this::toSubmissionResponse).collect(Collectors.toList());
  }

  @Transactional
  public AssignmentSubmissionResponse gradeSubmission(Long submissionId, Long teacherId, GradeAssignmentRequest req) {
    AssignmentSubmission s = submissionRepository.findById(submissionId)
      .orElseThrow(() -> new RuntimeException("Submission not found"));
    Assignment a = assignmentRepository.findById(s.getAssignmentId())
      .orElseThrow(() -> new RuntimeException("Assignment not found"));
    if (!a.getTeacherId().equals(teacherId)) throw new RuntimeException("Not authorized");

    if (req.getScore() != null) s.setScore(req.getScore());
    if (req.getTeacherNotes() != null) s.setTeacherNotes(req.getTeacherNotes());
    s.setStatus("GRADED");
    s.setGradedAt(LocalDateTime.now());
    s = submissionRepository.save(s);
    return toSubmissionResponse(s);
  }
}
