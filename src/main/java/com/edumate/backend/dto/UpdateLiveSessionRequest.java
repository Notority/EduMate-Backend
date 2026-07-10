package com.edumate.backend.dto;

import lombok.Data;

@Data
public class UpdateLiveSessionRequest {
  private String title;
  private String description;
  private String meetingUrl;
  private String streamUrl;
  private String streamKey;
  private String playbackUrl;
  private String recordingUrl;
  private String scheduledAt;
  private Integer duration;
  private String status;
}
