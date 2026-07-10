package com.edumate.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "live_sessions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LiveSession {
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

  @Column(name = "scheduled_at")
  private LocalDateTime scheduledAt;

  @Column(nullable = false)
  @Builder.Default
  private Integer duration = 60;

  @Column(name = "meeting_url", nullable = false)
  private String meetingUrl;

  @Column(name = "stream_url", length = 512)
  private String streamUrl;

  @Column(name = "stream_key", length = 256)
  private String streamKey;

  @Column(name = "playback_url", length = 1024)
  private String playbackUrl;

  @Column(name = "recording_url", length = 1024)
  private String recordingUrl;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  @Builder.Default
  private LiveSessionStatus status = LiveSessionStatus.SCHEDULED;

  @Column(name = "started_at")
  private LocalDateTime startedAt;

  @Column(name = "ended_at")
  private LocalDateTime endedAt;

  @Column(name = "created_at", nullable = false, updatable = false)
  @Builder.Default
  private LocalDateTime createdAt = LocalDateTime.now();

  @Column(name = "updated_at")
  private LocalDateTime updatedAt;
}
