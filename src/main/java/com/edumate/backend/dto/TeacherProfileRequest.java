package com.edumate.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TeacherProfileRequest {
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String subjects;
    private Integer experienceYears;
    private String education;
    private String certifications;
    private Double hourlyRate;
    private String availability;
}
