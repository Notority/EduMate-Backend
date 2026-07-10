package com.edumate.backend.service;

import com.edumate.backend.entity.Resource;
import com.edumate.backend.repository.ResourceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AIService {

    private final ResourceRepository resourceRepository;

    @Value("${deepseek.api.key}")
    private String apiKey;

    @Value("${deepseek.api.url:https://api.deepseek.com/v1}")
    private String baseUrl;

    @Value("${deepseek.model:deepseek-chat}")
    private String model;

    public String ask(String userMessage, Long courseId) {
        List<Resource> materials = resourceRepository.findByCourseIdOrderByUploadedAtDesc(courseId);
        StringBuilder context = new StringBuilder();
        if (materials.isEmpty()) {
            context.append("No study materials are currently available for this course.");
        } else {
            context.append("Here are the study materials for this course:\n");
            for (int i = 0; i < materials.size(); i++) {
                Resource r = materials.get(i);
                context.append(i + 1).append(". ").append(r.getFileName())
                    .append(" (").append(r.getFileType()).append(")\n");
            }
        }

        var systemMessage = Map.of("role", "system", "content",
            "You are an AI study assistant for the EduMate learning platform. " +
            "Answer the student's question based on the study materials provided below. " +
            "Be concise, accurate, and encouraging. If the materials don't contain enough " +
            "information, suggest what the student should look for or ask their instructor.\n\n" +
            context.toString());

        var userMsg = Map.of("role", "user", "content", userMessage);

        var requestBody = Map.of(
            "model", model,
            "messages", List.of(systemMessage, userMsg),
            "temperature", 0.7,
            "max_tokens", 1024
        );

        var headers = new org.springframework.http.HttpHeaders();
        headers.set("Authorization", "Bearer " + apiKey);
        headers.set("Content-Type", "application/json");

        var entity = new org.springframework.http.HttpEntity<>(requestBody, headers);
        var rest = new RestTemplate();
        var response = rest.postForEntity(baseUrl + "/chat/completions", entity, Map.class);

        var body = response.getBody();
        if (body != null && body.containsKey("choices")) {
            var choices = (List<Map<String, Object>>) body.get("choices");
            if (!choices.isEmpty()) {
                var message = (Map<String, Object>) choices.get(0).get("message");
                return (String) message.get("content");
            }
        }
        return "Sorry, I couldn't generate a response. Please try again.";
    }
}
