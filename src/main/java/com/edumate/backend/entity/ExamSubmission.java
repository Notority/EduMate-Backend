package com.edumate.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "exam_submissions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ExamSubmission {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "exam_id", nullable = false)
  private Long examId;

  @Column(name = "student_id", nullable = false)
  private Long studentId;

  @Column(name = "started_at", nullable = false)
  @Builder.Default
  private LocalDateTime startedAt = LocalDateTime.now();

  @Column(name = "submitted_at")
  private LocalDateTime submittedAt;

  @Column
  private Integer score;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  @Builder.Default
  private SubmissionStatus status = SubmissionStatus.IN_PROGRESS;

  @Column(name = "graded_at")
  private LocalDateTime gradedAt;

  @Column(name = "teacher_notes", columnDefinition = "TEXT")
  private String teacherNotes;

  @Column(name = "is_auto_graded")
  @Builder.Default
  private Boolean isAutoGraded = true;
}
