package com.edumate.backend.service;

import com.edumate.backend.dto.*;
import com.edumate.backend.entity.*;
import com.edumate.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentService {
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final UserRepository userRepository;

    public List<CourseResponse> getAllCourses() {
        return courseRepository.findByPublished(true).stream()
                .map(this::toCourseResponse)
                .collect(Collectors.toList());
    }

    public List<EnrollmentResponse> getStudentEnrollments(Long studentId) {
        return enrollmentRepository.findByStudentId(studentId).stream()
                .map(this::toEnrollmentResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public EnrollmentResponse enrollStudent(Long studentId, Long courseId) {
        User student = userRepository.findById(studentId).orElseThrow();
        Course course = courseRepository.findById(courseId).orElseThrow();
        
        Enrollment enrollment = Enrollment.builder()
                .student(student)
                .course(course)
                .modulesCompleted(0)
                .build();
        
        enrollment = enrollmentRepository.save(enrollment);
        return toEnrollmentResponse(enrollment);
    }

    public List<QuizAttemptResponse> getStudentQuizHistory(Long studentId) {
        return quizAttemptRepository.findByStudentIdOrderByAttemptedAtDesc(studentId).stream()
                .map(this::toQuizAttemptResponse)
                .collect(Collectors.toList());
    }

    public LearningProgressResponse getLearningProgress(Long studentId) {
        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(studentId);
        List<QuizAttempt> quizAttempts = quizAttemptRepository.findByStudentIdOrderByAttemptedAtDesc(studentId);
        
        int totalCourses = enrollments.size();
        int totalQuizzes = quizAttempts.size();
        double averageScore = quizAttempts.isEmpty() ? 0.0 
                : quizAttempts.stream().mapToInt(QuizAttempt::getScore).average().orElse(0.0);
        int totalModulesCompleted = enrollments.stream().mapToInt(Enrollment::getModulesCompleted).sum();
        int totalModulesAvailable = enrollments.stream().mapToInt(e -> e.getCourse().getTotalModules()).sum();
        
        return LearningProgressResponse.builder()
                .totalCoursesEnrolled(totalCourses)
                .totalQuizzesCompleted(totalQuizzes)
                .averageScore(averageScore)
                .totalModulesCompleted(totalModulesCompleted)
                .totalModulesAvailable(totalModulesAvailable)
                .build();
    }

    private CourseResponse toCourseResponse(Course course) {
        String teacherName = course.getTeacher() != null 
                ? course.getTeacher().getFirstName() + " " + course.getTeacher().getLastName() 
                : "No teacher assigned";
        
        return CourseResponse.builder()
                .id(course.getId())
                .title(course.getTitle())
                .description(course.getDescription())
                .color(course.getColor())
                .category(course.getCategory())
                .published(course.getPublished())
                .teacherId(course.getTeacher() != null ? course.getTeacher().getId() : null)
                .teacherName(teacherName)
                .totalModules(course.getTotalModules())
                .build();
    }

    private EnrollmentResponse toEnrollmentResponse(Enrollment enrollment) {
        return EnrollmentResponse.builder()
                .id(enrollment.getId())
                .course(toCourseResponse(enrollment.getCourse()))
                .enrolledAt(enrollment.getEnrolledAt())
                .modulesCompleted(enrollment.getModulesCompleted())
                .totalModules(enrollment.getCourse().getTotalModules())
                .build();
    }

    private QuizAttemptResponse toQuizAttemptResponse(QuizAttempt attempt) {
        return QuizAttemptResponse.builder()
                .id(attempt.getId())
                .quizTitle(attempt.getQuiz().getTitle())
                .courseTitle(attempt.getQuiz().getCourse().getTitle())
                .score(attempt.getScore())
                .attemptedAt(attempt.getAttemptedAt())
                .build();
    }
}
