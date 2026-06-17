package com.edumate.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "teacher_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeacherProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "subjects", nullable = true)
    private String subjects;

    @Column(name = "experience_years", nullable = true)
    private Integer experienceYears;

    @Column(name = "education", nullable = true)
    private String education;

    @Column(name = "certifications", nullable = true)
    private String certifications;

    @Column(name = "hourly_rate", nullable = true)
    private Double hourlyRate;

    @Column(name = "availability", nullable = true)
    private String availability;

    @Column(name = "total_students", nullable = false)
    @Builder.Default
    private Integer totalStudents = 0;

    @Column(name = "total_courses", nullable = false)
    @Builder.Default
    private Integer totalCourses = 0;

    @Column(name = "total_reviews", nullable = false)
    @Builder.Default
    private Integer totalReviews = 0;

    @Column(name = "average_rating", nullable = true)
    private Double averageRating;
}
