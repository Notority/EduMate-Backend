package com.edumate.backend.service;

import com.edumate.backend.dto.QuestionResponse;
import com.edumate.backend.dto.QuizResponse;
import com.edumate.backend.entity.Course;
import com.edumate.backend.entity.Question;
import com.edumate.backend.entity.Quiz;
import com.edumate.backend.entity.Resource;
import com.edumate.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuizService {

    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final ResourceRepository resourceRepository;
    private final CourseRepository courseRepository;

    @Value("${agent.api.url:http://localhost:3001}")
    private String agentBaseUrl;

    @Transactional
    public QuizResponse generate(Long userId, Long courseId, String type) {
        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new RuntimeException("Course not found"));

        List<Resource> materials = resourceRepository.findByCourseIdOrderByUploadedAtDesc(courseId);
        var materialList = materials.stream()
            .map(r -> Map.of("fileName", (Object) r.getFileName(), "fileType", r.getFileType()))
            .collect(Collectors.toList());

        var requestBody = Map.of("materials", materialList, "type", type.toUpperCase(), "courseTitle", course.getTitle());
        var rest = new RestTemplate();
        var response = rest.postForEntity(agentBaseUrl + "/api/generate-quiz", requestBody, Map.class);
        var body = response.getBody();
        if (body == null || !body.containsKey("title") || !body.containsKey("questions")) {
            throw new RuntimeException("Failed to generate quiz: invalid response from agent");
        }

        String title = (String) body.get("title");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> questionsData = (List<Map<String, Object>>) body.get("questions");

        Quiz quiz = Quiz.builder()
            .userId(userId)
            .course(course)
            .title(title)
            .type(type.toUpperCase())
            .build();
        quiz = quizRepository.save(quiz);

        for (Map<String, Object> q : questionsData) {
            Question question = Question.builder()
                .quizId(quiz.getId())
                .questionText((String) q.getOrDefault("question", ""))
                .options((String) q.get("options"))
                .correctAnswer((String) q.getOrDefault("answer", ""))
                .explanation((String) q.get("explanation"))
                .build();
            questionRepository.save(question);
        }

        return toResponse(quiz);
    }

    public List<QuizResponse> getByCourse(Long userId, Long courseId) {
        return quizRepository.findByUserIdAndCourseIdOrderByCreatedAtDesc(userId, courseId)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public QuizResponse getById(Long id) {
        Quiz quiz = quizRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Quiz not found"));
        return toResponse(quiz);
    }

    public List<QuestionResponse> getQuestions(Long quizId) {
        return questionRepository.findByQuizIdOrderByCreatedAtAsc(quizId)
            .stream().map(this::toQuestionResponse).collect(Collectors.toList());
    }

    @Transactional
    public void delete(Long id) {
        questionRepository.deleteByQuizId(id);
        quizRepository.deleteById(id);
    }

    private QuizResponse toResponse(Quiz q) {
        int count = questionRepository.findByQuizIdOrderByCreatedAtAsc(q.getId()).size();
        return QuizResponse.builder()
            .id(q.getId()).courseId(q.getCourse().getId()).userId(q.getUserId())
            .title(q.getTitle()).type(q.getType()).questionCount(count)
            .createdAt(q.getCreatedAt()).build();
    }

    private QuestionResponse toQuestionResponse(Question q) {
        return QuestionResponse.builder()
            .id(q.getId()).quizId(q.getQuizId())
            .questionText(q.getQuestionText()).options(q.getOptions())
            .correctAnswer(q.getCorrectAnswer()).explanation(q.getExplanation())
            .createdAt(q.getCreatedAt()).build();
    }
}
