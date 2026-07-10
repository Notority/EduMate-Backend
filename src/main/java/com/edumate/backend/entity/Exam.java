package com.edumate.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "exams")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Exam {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String title;

  @Column(columnDefinition = "TEXT")
  private String instructions;

  @Column(name = "course_id", nullable = false)
  private Long courseId;

  @Column(name = "teacher_id", nullable = false)
  private Long teacherId;

  @Column(name = "scheduled_at")
  private LocalDateTime scheduledAt;

  @Column(nullable = false)
  @Builder.Default
  private Integer duration = 60;

  @Column(name = "total_points")
  @Builder.Default
  private Integer totalPoints = 0;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  @Builder.Default
  private ExamStatus status = ExamStatus.DRAFT;

  @Column(name = "created_at", nullable = false, updatable = false)
  @Builder.Default
  private LocalDateTime createdAt = LocalDateTime.now();

  @Column(name = "updated_at")
  private LocalDateTime updatedAt;
}
