package com.edumate.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "assignments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Assignment {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String title;

  @Column(columnDefinition = "TEXT")
  private String description;

  @Column(name = "course_id", nullable = false)
  private Long courseId;

  @Column(name = "teacher_id", nullable = false)
  private Long teacherId;

  @Column(name = "due_date")
  private LocalDateTime dueDate;

  @Column(name = "total_points")
  @Builder.Default
  private Integer totalPoints = 100;

  @Column(nullable = false)
  @Builder.Default
  private String status = "DRAFT";

  @Column(name = "created_at", nullable = false, updatable = false)
  @Builder.Default
  private LocalDateTime createdAt = LocalDateTime.now();

  @Column(name = "updated_at")
  private LocalDateTime updatedAt;
}
