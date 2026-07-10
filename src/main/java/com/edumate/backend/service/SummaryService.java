package com.edumate.backend.service;

import com.edumate.backend.dto.SummaryResponse;
import com.edumate.backend.entity.Resource;
import com.edumate.backend.entity.Summary;
import com.edumate.backend.repository.ResourceRepository;
import com.edumate.backend.repository.SummaryRepository;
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
public class SummaryService {

    private final SummaryRepository summaryRepository;
    private final ResourceRepository resourceRepository;

    @Value("${agent.api.url:http://localhost:3001}")
    private String agentBaseUrl;

    @Transactional
    public SummaryResponse generate(Long userId, Long courseId, String type) {
        List<Resource> materials = resourceRepository.findByCourseIdOrderByUploadedAtDesc(courseId);
        var materialList = materials.stream()
            .map(r -> Map.of("fileName", (Object) r.getFileName(), "fileType", r.getFileType()))
            .collect(Collectors.toList());

        var requestBody = Map.of("materials", materialList, "type", type.toUpperCase());
        var rest = new RestTemplate();
        var response = rest.postForEntity(agentBaseUrl + "/api/summarize", requestBody, Map.class);
        var body = response.getBody();
        String aiContent = body != null ? (String) body.get("content") : "Failed to generate summary.";

        Summary summary = Summary.builder()
            .userId(userId)
            .courseId(courseId)
            .type(type.toUpperCase())
            .content(aiContent)
            .build();
        summary = summaryRepository.save(summary);

        return toResponse(summary);
    }

    public List<SummaryResponse> getByCourse(Long courseId, Long userId) {
        return summaryRepository.findByCourseIdAndUserIdOrderByCreatedAtDesc(courseId, userId)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public SummaryResponse getById(Long id) {
        Summary summary = summaryRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Summary not found"));
        return toResponse(summary);
    }

    @Transactional
    public void delete(Long id) {
        summaryRepository.deleteById(id);
    }

    private SummaryResponse toResponse(Summary s) {
        return SummaryResponse.builder()
            .id(s.getId()).courseId(s.getCourseId()).userId(s.getUserId())
            .type(s.getType()).content(s.getContent()).createdAt(s.getCreatedAt())
            .build();
    }
}
