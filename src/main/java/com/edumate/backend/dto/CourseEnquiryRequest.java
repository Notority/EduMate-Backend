package com.edumate.backend.dto;

import lombok.Data;

@Data
public class CourseEnquiryRequest {
  private Long courseId;
  private String message;
}
