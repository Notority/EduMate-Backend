package com.edumate.backend.service;

import com.edumate.backend.dto.*;
import com.edumate.backend.entity.*;
import com.edumate.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentService {
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final UserRepository userRepository;
    private final ResourceRepository resourceRepository;
    private final ResourceService resourceService;
    private final MaterialProgressRepository materialProgressRepository;
    private final StudySessionRepository studySessionRepository;

    private static final int XP_PER_COMPLETED_SYLLABUS = 50;
    private static final int XP_PER_LEVEL = 100;

    public List<CourseResponse> getAllCourses() {
        return courseRepository.findByPublishedWithTeacher(true).stream()
                .map(this::toCourseResponse)
                .collect(Collectors.toList());
    }

    public List<EnrollmentResponse> getStudentEnrollments(Long studentId) {
        return enrollmentRepository.findByStudentId(studentId).stream()
                .map(e -> toEnrollmentResponse(e, studentId))
                .collect(Collectors.toList());
    }

    @Transactional
    public EnrollmentResponse enrollStudent(Long studentId, Long courseId) {
        User student = userRepository.findById(studentId).orElseThrow(() -> new RuntimeException("Student not found"));
        Course course = courseRepository.findById(courseId).orElseThrow(() -> new RuntimeException("Course not found"));

        if (!course.getPublished()) {
            throw new RuntimeException("Course is not published");
        }

        if (enrollmentRepository.findByStudentId(studentId).stream()
                .anyMatch(e -> e.getCourse().getId().equals(courseId))) {
            throw new RuntimeException("You are already enrolled in this course");
        }

        Enrollment enrollment = Enrollment.builder()
                .student(student)
                .course(course)
                .modulesCompleted(0)
                .build();

        enrollment = enrollmentRepository.save(enrollment);
        return toEnrollmentResponse(enrollment, studentId);
    }

    @Transactional
    public void leaveCourse(Long studentId, Long courseId) {
        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(studentId);
        Enrollment enrollment = enrollments.stream()
                .filter(e -> e.getCourse().getId().equals(courseId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("You are not enrolled in this course"));

        enrollmentRepository.delete(enrollment);
    }

    public List<QuizAttemptResponse> getStudentQuizHistory(Long studentId) {
        return quizAttemptRepository.findByStudentIdOrderByAttemptedAtDesc(studentId).stream()
                .map(this::toQuizAttemptResponse)
                .collect(Collectors.toList());
    }

    public List<ResourceResponse> getCourseMaterials(Long studentId, Long courseId) {
        boolean enrolled = enrollmentRepository.findByStudentId(studentId).stream()
                .anyMatch(e -> e.getCourse().getId().equals(courseId));
        if (!enrolled) {
            throw new RuntimeException("You are not enrolled in this course");
        }
        return resourceService.getCourseResources(courseId);
    }

    @Transactional
    public MaterialProgress toggleMaterialCompletion(Long studentId, Long resourceId, Long courseId) {
        MaterialProgress progress = materialProgressRepository
            .findByStudentIdAndResourceId(studentId, resourceId)
            .orElse(MaterialProgress.builder()
                .studentId(studentId)
                .resourceId(resourceId)
                .courseId(courseId)
                .completed(false)
                .build());

        if (progress.getCompleted()) {
            progress.setCompleted(false);
            progress.setCompletedAt(null);
        } else {
            progress.setCompleted(true);
            progress.setCompletedAt(LocalDateTime.now());
        }

        materialProgressRepository.save(progress);

        if (progress.getCompleted()) {
            checkAndAwardSyllabusXp(studentId, courseId);
        }

        return progress;
    }

    public List<MaterialProgress> getCourseMaterialProgress(Long studentId, Long courseId) {
        return materialProgressRepository.findByStudentIdAndCourseId(studentId, courseId);
    }

    private void checkAndAwardSyllabusXp(Long studentId, Long courseId) {
        Enrollment enrollment = enrollmentRepository.findByStudentId(studentId).stream()
            .filter(e -> e.getCourse().getId().equals(courseId))
            .findFirst().orElse(null);

        if (enrollment == null || Boolean.TRUE.equals(enrollment.getSyllabusCompleted())) return;

        long totalMaterials = resourceRepository.findByCourseIdOrderByUploadedAtDesc(courseId).size();
        long completedMaterials = materialProgressRepository
            .countByStudentIdAndCourseIdAndCompletedTrue(studentId, courseId);

        if (totalMaterials > 0 && completedMaterials >= totalMaterials) {
            enrollment.setSyllabusCompleted(true);
            enrollmentRepository.save(enrollment);

            User user = userRepository.findById(studentId).orElse(null);
            if (user != null) {
                int currentXp = user.getXpPoints() != null ? user.getXpPoints() : 0;
                user.setXpPoints(currentXp + XP_PER_COMPLETED_SYLLABUS);
                int newLevel = (user.getXpPoints() / XP_PER_LEVEL) + 1;
                int currentLevel = user.getLevel() != null ? user.getLevel() : 1;
                if (newLevel > currentLevel) {
                    user.setLevel(newLevel);
                }
                userRepository.save(user);
            }
        }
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

        long totalStudyTime = studySessionRepository.getTotalStudyMinutesByStudentId(studentId);

        long completedCourses = enrollments.stream()
                .filter(e -> Boolean.TRUE.equals(e.getSyllabusCompleted()))
                .count();

        int streak = computeStreak(studentId);

        Set<Long> quizCourseIds = quizAttempts.stream()
                .map(qa -> qa.getQuiz().getCourse().getId())
                .collect(Collectors.toSet());
        int quizzesByCourse = quizCourseIds.size();

        return LearningProgressResponse.builder()
                .totalCoursesEnrolled(totalCourses)
                .totalQuizzesCompleted(totalQuizzes)
                .averageScore(averageScore)
                .totalModulesCompleted(totalModulesCompleted)
                .totalModulesAvailable(totalModulesAvailable)
                .totalStudyTimeMinutes(totalStudyTime)
                .completedCourses((int) completedCourses)
                .currentStreak(streak)
                .quizzesByCourse(quizzesByCourse)
                .build();
    }

    public CourseProgressResponse getCourseProgress(Long studentId, Long courseId) {
        Enrollment enrollment = enrollmentRepository.findByStudentId(studentId).stream()
                .filter(e -> e.getCourse().getId().equals(courseId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Not enrolled in this course"));

        Course course = enrollment.getCourse();

        long totalMaterials = resourceRepository.countByCourseId(courseId);
        long completedMaterials = materialProgressRepository
                .countByStudentIdAndCourseIdAndCompletedTrue(studentId, courseId);

        List<QuizAttempt> courseQuizzes = quizAttemptRepository.findByStudentIdOrderByAttemptedAtDesc(studentId)
                .stream()
                .filter(qa -> qa.getQuiz().getCourse().getId().equals(courseId))
                .collect(Collectors.toList());

        double avgQuizScore = courseQuizzes.isEmpty() ? 0.0
                : courseQuizzes.stream().mapToInt(QuizAttempt::getScore).average().orElse(0.0);

        Long studyTime = studySessionRepository.getTotalStudyMinutesByStudentIdAndCourseId(studentId, courseId);

        String teacherName = course.getTeacher() != null
                ? course.getTeacher().getFirstName() + " " + course.getTeacher().getLastName()
                : "";

        double overallProgress = 0.0;
        int weights = 0;
        if (totalMaterials > 0) {
            overallProgress += (double) completedMaterials / totalMaterials * 100;
            weights++;
        }
        if (course.getTotalModules() > 0) {
            overallProgress += (double) enrollment.getModulesCompleted() / course.getTotalModules() * 100;
            weights++;
        }
        if (weights > 0) overallProgress /= weights;

        return CourseProgressResponse.builder()
                .courseId(courseId)
                .courseTitle(course.getTitle())
                .courseColor(course.getColor())
                .teacherName(teacherName)
                .syllabusCompleted(enrollment.getSyllabusCompleted())
                .modulesCompleted(enrollment.getModulesCompleted())
                .totalModules(course.getTotalModules())
                .materialsCompleted(completedMaterials)
                .totalMaterials(totalMaterials)
                .averageQuizScore(avgQuizScore)
                .quizzesCompleted(courseQuizzes.size())
                .totalStudyTimeMinutes(studyTime)
                .overallProgressPercent(Math.round(overallProgress * 100.0) / 100.0)
                .build();
    }

    @Transactional
    public StudySessionResponse startStudySession(Long studentId, Long courseId) {
        User student = userRepository.findById(studentId).orElseThrow();
        Course course = courseRepository.findById(courseId).orElseThrow();
        StudySession session = StudySession.builder()
                .student(student)
                .course(course)
                .startTime(LocalDateTime.now())
                .build();
        session = studySessionRepository.save(session);
        return toStudySessionResponse(session);
    }

    @Transactional
    public StudySessionResponse endStudySession(Long sessionId, Long studentId) {
        StudySession session = studySessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));
        if (!session.getStudent().getId().equals(studentId))
            throw new RuntimeException("Not authorized");
        session.setEndTime(LocalDateTime.now());
        session.setDurationMinutes((int) ChronoUnit.MINUTES.between(session.getStartTime(), session.getEndTime()));
        session = studySessionRepository.save(session);
        return toStudySessionResponse(session);
    }

    public List<StudySessionResponse> getStudySessions(Long studentId) {
        return studySessionRepository.findByStudentIdOrderByStartTimeDesc(studentId).stream()
                .map(this::toStudySessionResponse)
                .collect(Collectors.toList());
    }

    private int computeStreak(Long studentId) {
        List<StudySession> sessions = studySessionRepository.findByStudentIdOrderByStartTimeDesc(studentId);
        if (sessions.isEmpty()) return 0;

        Set<LocalDate> studyDates = sessions.stream()
                .map(s -> s.getStartTime().toLocalDate())
                .collect(Collectors.toSet());

        LocalDate today = LocalDate.now();
        int streak = 0;
        LocalDate check = today;
        while (studyDates.contains(check)) {
            streak++;
            check = check.minusDays(1);
        }
        return streak;
    }

    private StudySessionResponse toStudySessionResponse(StudySession s) {
        return StudySessionResponse.builder()
                .id(s.getId())
                .courseId(s.getCourse().getId())
                .courseTitle(s.getCourse().getTitle())
                .startTime(s.getStartTime())
                .endTime(s.getEndTime())
                .durationMinutes(s.getDurationMinutes())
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
                .isPrivate(course.getIsPrivate())
                .price(course.getPrice())
                .approvalRequired(course.getApprovalRequired())
                .teacherId(course.getTeacher() != null ? course.getTeacher().getId() : null)
                .teacherName(teacherName)
                .totalModules(course.getTotalModules())
                .build();
    }

    private EnrollmentResponse toEnrollmentResponse(Enrollment enrollment, Long studentId) {
        Long courseId = enrollment.getCourse().getId();
        long totalMaterials = resourceRepository.countByCourseId(courseId);
        long materialsCompleted = 0;
        if (totalMaterials > 0) {
            materialsCompleted = materialProgressRepository.countByStudentIdAndCourseIdAndCompletedTrue(studentId, courseId);
        }
        return EnrollmentResponse.builder()
                .id(enrollment.getId())
                .course(toCourseResponse(enrollment.getCourse()))
                .enrolledAt(enrollment.getEnrolledAt())
                .modulesCompleted(enrollment.getModulesCompleted())
                .totalModules(enrollment.getCourse().getTotalModules())
                .materialsCompleted(materialsCompleted)
                .totalMaterials(totalMaterials)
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
