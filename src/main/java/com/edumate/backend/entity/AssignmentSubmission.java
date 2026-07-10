package com.edumate.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "assignment_submissions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AssignmentSubmission {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "assignment_id", nullable = false)
  private Long assignmentId;

  @Column(name = "student_id", nullable = false)
  private Long studentId;

  @Column(name = "file_name", nullable = false)
  private String fileName;

  @Column(name = "file_type", nullable = false)
  private String fileType;

  @Column(name = "file_size", nullable = false)
  private Long fileSize;

  @Column(name = "file_url", nullable = false, length = 1024)
  private String fileUrl;

  @Column(name = "public_id", nullable = false)
  private String publicId;

  @Column(name = "submitted_at", nullable = false)
  @Builder.Default
  private LocalDateTime submittedAt = LocalDateTime.now();

  @Column
  private Integer score;

  @Column(nullable = false)
  @Builder.Default
  private String status = "SUBMITTED";

  @Column(name = "graded_at")
  private LocalDateTime gradedAt;

  @Column(name = "teacher_notes", columnDefinition = "TEXT")
  private String teacherNotes;
}
