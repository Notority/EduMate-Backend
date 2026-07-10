package com.edumate.backend.service;

import com.edumate.backend.dto.CourseRecommendation;
import com.edumate.backend.entity.Course;
import com.edumate.backend.entity.Enrollment;
import com.edumate.backend.entity.User;
import com.edumate.backend.repository.CourseRepository;
import com.edumate.backend.repository.EnrollmentRepository;
import com.edumate.backend.repository.QuizAttemptRepository;
import com.edumate.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final UserRepository userRepository;
    private final DeepSeekService deepSeekService;

    public List<CourseRecommendation> getRecommendedCourses(Long studentId) {
        User student = userRepository.findById(studentId).orElseThrow();
        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(studentId);
        Set<Long> enrolledCourseIds = enrollments.stream()
                .map(e -> e.getCourse().getId())
                .collect(Collectors.toSet());

        List<Object[]> categoryCounts = quizAttemptRepository.getCategoryPerformance(studentId);
        List<String> strongCategories = new ArrayList<>();
        List<String> weakCategories = new ArrayList<>();
        for (Object[] row : categoryCounts) {
            String cat = (String) row[0];
            double avg = ((Number) row[1]).doubleValue();
            if (avg >= 70) strongCategories.add(cat);
            else weakCategories.add(cat);
        }

        List<Course> allCourses = courseRepository.findAllWithTeacher();
        List<Course> candidates = allCourses.stream()
                .filter(c -> !enrolledCourseIds.contains(c.getId()))
                .filter(Course::getPublished)
                .collect(Collectors.toList());

        if (candidates.isEmpty()) return Collections.emptyList();

        try {
            String profileInfo = buildProfileInfo(student, strongCategories, weakCategories, enrollments);
            String courseInfo = buildCourseInfo(candidates);
            String aiPrompt = buildPrompt(profileInfo, courseInfo);
            String aiResponse = deepSeekService.generate(RECOMMENDATION_SYSTEM_PROMPT, aiPrompt);

            return parseRecommendations(aiResponse, candidates);
        } catch (Exception e) {
            return fallbackRecommendations(candidates, strongCategories, weakCategories, enrolledCourseIds);
        }
    }

    public List<CourseRecommendation> getTrendingCourses() {
        List<Object[]> trending = enrollmentRepository.findTrendingCourses();
        List<Course> courses = courseRepository.findAllWithTeacher();
        Map<Long, Course> courseMap = courses.stream()
                .collect(Collectors.toMap(Course::getId, c -> c));

        return trending.stream()
                .map(row -> {
                    Long courseId = ((Number) row[0]).longValue();
                    Long enrollmentCount = ((Number) row[1]).longValue();
                    Course c = courseMap.get(courseId);
                    if (c == null || !c.getPublished()) return null;
                    return CourseRecommendation.builder()
                            .courseId(c.getId())
                            .title(c.getTitle())
                            .description(c.getDescription())
                            .color(c.getColor())
                            .category(c.getCategory())
                            .teacherName(c.getTeacher().getFirstName() + " " + c.getTeacher().getLastName())
                            .reason(enrollmentCount + " students enrolled")
                            .score(Math.min(enrollmentCount / 10.0, 1.0))
                            .build();
                })
                .filter(Objects::nonNull)
                .limit(10)
                .collect(Collectors.toList());
    }

    private String buildProfileInfo(User student, List<String> strong, List<String> weak,
                                     List<Enrollment> enrollments) {
        StringBuilder sb = new StringBuilder();
        sb.append("Student: ").append(student.getFirstName()).append(" ").append(student.getLastName()).append("\n");
        sb.append("Level: ").append(student.getLevel()).append("\n");
        sb.append("XP: ").append(student.getXpPoints()).append("\n");
        sb.append("Currently enrolled in ").append(enrollments.size()).append(" courses:\n");
        for (Enrollment e : enrollments) {
            sb.append("- ").append(e.getCourse().getTitle())
              .append(" (").append(e.getCourse().getCategory() != null ? e.getCourse().getCategory() : "General").append(")\n");
        }
        if (!strong.isEmpty()) sb.append("Strong categories: ").append(String.join(", ", strong)).append("\n");
        if (!weak.isEmpty()) sb.append("Needs improvement: ").append(String.join(", ", weak)).append("\n");
        return sb.toString();
    }

    private String buildCourseInfo(List<Course> candidates) {
        StringBuilder sb = new StringBuilder();
        sb.append("Available courses:\n");
        for (Course c : candidates) {
            sb.append("ID: ").append(c.getId())
              .append(" | Title: ").append(c.getTitle())
              .append(" | Category: ").append(c.getCategory() != null ? c.getCategory() : "General")
              .append(" | Teacher: ").append(c.getTeacher().getFirstName()).append(" ").append(c.getTeacher().getLastName())
              .append(" | Desc: ").append(c.getDescription() != null ? c.getDescription().substring(0, Math.min(100, c.getDescription().length())) : "N/A")
              .append("\n");
        }
        return sb.toString();
    }

    private String buildPrompt(String profile, String courses) {
        return "Student Profile:\n" + profile + "\n\n" + courses +
               "\n\nRecommend up to 6 courses from the list. For each, provide: courseId, reason (2-3 sentences), and a relevance score (0.0-1.0). " +
               "Format as JSON array: [{\"courseId\": 1, \"reason\": \"...\", \"score\": 0.95}]";
    }

    private List<CourseRecommendation> parseRecommendations(String aiResponse, List<Course> candidates) {
        Map<Long, Course> courseMap = candidates.stream()
                .collect(Collectors.toMap(Course::getId, c -> c));

        int startIdx = aiResponse.indexOf('[');
        int endIdx = aiResponse.lastIndexOf(']');
        if (startIdx == -1 || endIdx == -1) return Collections.emptyList();

        String json = aiResponse.substring(startIdx, endIdx + 1);
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            com.fasterxml.jackson.databind.JavaType type = mapper.getTypeFactory()
                    .constructCollectionType(List.class, com.edumate.backend.dto.CourseRecommendation.class);
            List<com.edumate.backend.dto.CourseRecommendation> recs = mapper.readValue(json, type);

            for (com.edumate.backend.dto.CourseRecommendation rec : recs) {
                Course c = courseMap.get(rec.getCourseId());
                if (c != null) {
                    rec.setTitle(c.getTitle());
                    rec.setDescription(c.getDescription());
                    rec.setColor(c.getColor());
                    rec.setCategory(c.getCategory());
                    rec.setTeacherName(c.getTeacher().getFirstName() + " " + c.getTeacher().getLastName());
                }
            }
            return recs;
        } catch (Exception e) {
            return fallbackRecommendations(candidates, Collections.emptyList(), Collections.emptyList(), Collections.emptySet());
        }
    }

    private List<CourseRecommendation> fallbackRecommendations(List<Course> candidates,
                                                                List<String> strongCategories,
                                                                List<String> weakCategories,
                                                                Set<Long> enrolledIds) {
        return candidates.stream()
                .map(c -> {
                    double score = 0.3;
                    String reason = "Popular course";
                    String cat = c.getCategory();

                    if (cat != null) {
                        if (weakCategories.contains(cat)) {
                            score += 0.4;
                            reason = "Helps strengthen your weak areas in " + cat;
                        } else if (strongCategories.contains(cat)) {
                            score += 0.2;
                            reason = "Build on your strengths in " + cat;
                        }
                    }

                    return CourseRecommendation.builder()
                            .courseId(c.getId())
                            .title(c.getTitle())
                            .description(c.getDescription())
                            .color(c.getColor())
                            .category(c.getCategory())
                            .teacherName(c.getTeacher().getFirstName() + " " + c.getTeacher().getLastName())
                            .reason(reason)
                            .score(Math.min(score, 1.0))
                            .build();
                })
                .sorted((a, b) -> Double.compare(b.getScore(), a.getScore()))
                .limit(6)
                .collect(Collectors.toList());
    }

    private static final String RECOMMENDATION_SYSTEM_PROMPT = """
            You are an AI course recommendation assistant for an educational platform.
            Analyze the student's profile, enrolled courses, quiz performance, and available courses.
            Recommend courses that would benefit the student based on their strengths, weaknesses, and interests.
            Consider complementary topics, skill gaps, and progressive learning paths.
            Return ONLY a valid JSON array. No markdown, no code fences, no additional text.
            """;
}
