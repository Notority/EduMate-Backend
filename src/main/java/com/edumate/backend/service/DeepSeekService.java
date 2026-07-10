package com.edumate.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class DeepSeekService {

    @Value("${deepseek.api.key}")
    private String apiKey;

    @Value("${deepseek.api.url:https://api.deepseek.com/v1}")
    private String baseUrl;

    @Value("${deepseek.model:deepseek-chat}")
    private String model;

    public String generate(String systemPrompt, String userMessage) {
        var systemMsg = Map.of("role", "system", "content", systemPrompt);
        var userMsg = Map.of("role", "user", "content", userMessage);

        var requestBody = Map.of(
            "model", model,
            "messages", List.of(systemMsg, userMsg),
            "temperature", 0.7,
            "max_tokens", 2048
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
