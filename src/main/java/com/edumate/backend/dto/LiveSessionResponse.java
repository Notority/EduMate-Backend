package com.edumate.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data @Builder @AllArgsConstructor @NoArgsConstructor
public class LiveSessionResponse {
  private Long id;
  private String title;
  private String description;
  private Long courseId;
  private Long teacherId;
  private String meetingUrl;
  private String streamUrl;
  private String streamKey;
  private String playbackUrl;
  private String recordingUrl;
  private LocalDateTime scheduledAt;
  private Integer duration;
  private String status;
  private LocalDateTime startedAt;
  private LocalDateTime endedAt;
  private int attendeeCount;
  private LocalDateTime createdAt;
}
