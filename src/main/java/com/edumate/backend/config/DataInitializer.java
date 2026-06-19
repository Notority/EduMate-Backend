package com.edumate.backend.config;

import com.edumate.backend.entity.Role;
import com.edumate.backend.entity.User;
import com.edumate.backend.entity.Course;
import com.edumate.backend.repository.UserRepository;
import com.edumate.backend.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (!userRepository.existsByEmail("admin@edumate.com")) {
            User admin = new User();
            admin.setFirstName("Admin");
            admin.setLastName("User");
            admin.setEmail("admin@edumate.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
            System.out.println("Admin account seeded: admin@edumate.com / admin123");
        }

        if (!userRepository.existsByEmail("teacher@edumate.com")) {
            User teacher = new User();
            teacher.setFirstName("John");
            teacher.setLastName("Doe");
            teacher.setEmail("teacher@edumate.com");
            teacher.setPassword(passwordEncoder.encode("teacher123"));
            teacher.setRole(Role.TEACHER);
            userRepository.save(teacher);
            System.out.println("Teacher account seeded: teacher@edumate.com / teacher123");
        }

        if (courseRepository.count() == 0) {
            User teacher = userRepository.findByEmail("teacher@edumate.com").orElseThrow();

            Course course1 = Course.builder()
                    .title("Data Structures")
                    .description("Learn about trees, graphs, linked lists, and more!")
                    .color("#732ee4")
                    .category("Computer Science")
                    .teacher(teacher)
                    .totalModules(12)
                    .published(true)
                    .build();

            Course course2 = Course.builder()
                    .title("Network Security")
                    .description("Explore symmetric & asymmetric ciphers, security protocols, and more!")
                    .color("#ff4da6")
                    .category("Security")
                    .teacher(teacher)
                    .totalModules(10)
                    .published(true)
                    .build();

            Course course3 = Course.builder()
                    .title("Machine Learning")
                    .description("Introduction to ML, regression, classification, and neural networks!")
                    .color("#ffba27")
                    .category("Data Science")
                    .teacher(teacher)
                    .totalModules(15)
                    .published(true)
                    .build();

            courseRepository.save(course1);
            courseRepository.save(course2);
            courseRepository.save(course3);
            System.out.println("Courses seeded: 3 courses added");
        }
    }
}
