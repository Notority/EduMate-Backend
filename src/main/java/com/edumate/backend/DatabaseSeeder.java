package com.edumate.backend;

import com.edumate.backend.entity.*;
import com.edumate.backend.repository.*;
import com.edumate.backend.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DatabaseSeeder implements CommandLineRunner {

  private final UserRepository userRepository;
  private final TeacherVerificationRepository verificationRepository;
  private final AuthService authService;

  @Override
  @Transactional
  public void run(String... args) {
    if (userRepository.count() > 0) return;

    com.edumate.backend.dto.RegisterRequest req = new com.edumate.backend.dto.RegisterRequest();
    req.setFirstName("John");
    req.setLastName("Doe");
    req.setEmail("teacher@edumate.com");
    req.setPassword("password123");
    var teacherAuth = authService.register(req);
    User teacher = userRepository.findById(teacherAuth.getId()).orElseThrow();
    teacher.setRole(Role.TEACHER);
    userRepository.save(teacher);

    TeacherVerification verification = TeacherVerification.builder()
      .user(teacher)
      .status(VerificationStatus.APPROVED)
      .submittedAt(LocalDateTime.now().minusDays(1))
      .reviewedAt(LocalDateTime.now())
      .notes("Auto-seeded verified teacher")
      .build();
    verificationRepository.save(verification);

    com.edumate.backend.dto.RegisterRequest studentReq = new com.edumate.backend.dto.RegisterRequest();
    studentReq.setFirstName("Jane");
    studentReq.setLastName("Smith");
    studentReq.setEmail("student@edumate.com");
    studentReq.setPassword("password123");
    authService.register(studentReq);

    System.out.println("=== Seeded ===");
    System.out.println("teacher@edumate.com / password123 (verified teacher)");
    System.out.println("student@edumate.com / password123 (student)");
  }
}
