package com.edumate.backend.controller;

import com.edumate.backend.dto.ResourceResponse;
import com.edumate.backend.entity.User;
import com.edumate.backend.repository.UserRepository;
import com.edumate.backend.service.ResourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/resources")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ResourceController {

    private final ResourceService resourceService;
    private final UserRepository userRepository;

    @PostMapping("/upload")
    public ResponseEntity<ResourceResponse> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "courseId", required = false) Long courseId) {
        User user = getCurrentUser();
        return ResponseEntity.ok(resourceService.upload(file, courseId, user));
    }

    @GetMapping
    public ResponseEntity<List<ResourceResponse>> getMyResources() {
        User user = getCurrentUser();
        return ResponseEntity.ok(resourceService.getUserResources(user.getId()));
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<ResourceResponse>> getCourseResources(@PathVariable Long courseId) {
        User user = getCurrentUser();
        return ResponseEntity.ok(resourceService.getUserCourseResources(user.getId(), courseId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResourceResponse> getResource(@PathVariable Long id) {
        return ResponseEntity.ok(resourceService.getResourceById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteResource(@PathVariable Long id) {
        User user = getCurrentUser();
        resourceService.delete(id, user.getId());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Long> getCount() {
        User user = getCurrentUser();
        return ResponseEntity.ok(resourceService.getResourceCount(user.getId()));
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
