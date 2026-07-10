package com.edumate.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "session_attendance")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SessionAttendance {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "session_id", nullable = false)
  private Long sessionId;

  @Column(name = "student_id", nullable = false)
  private Long studentId;

  @Column(name = "joined_at")
  private LocalDateTime joinedAt;

  @Column(name = "left_at")
  private LocalDateTime leftAt;

  @Builder.Default
  private Integer duration = 0;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  @Builder.Default
  private AttendanceStatus status = AttendanceStatus.PRESENT;
}
