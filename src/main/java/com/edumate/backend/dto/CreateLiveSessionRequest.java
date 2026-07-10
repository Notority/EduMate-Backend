package com.edumate.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateLiveSessionRequest {
  @NotBlank
  private String title;

  private String description;

  @NotNull
  private Long courseId;

  @NotBlank
  private String meetingUrl;

  private String streamUrl;

  private String streamKey;

  private String playbackUrl;

  private String scheduledAt;

  private Integer duration;
}
