package com.edumate.backend.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.edumate.backend.dto.ResourceResponse;
import com.edumate.backend.entity.Resource;
import com.edumate.backend.entity.User;
import com.edumate.backend.repository.ResourceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ResourceService {

    private final Cloudinary cloudinary;
    private final ResourceRepository resourceRepository;

    public ResourceResponse upload(MultipartFile file, Long courseId, User user) {
        try {
            Map<?, ?> uploadResult = cloudinary.uploader().upload(file.getBytes(),
                ObjectUtils.asMap(
                    "resource_type", "auto",
                    "folder", "edumate/" + user.getId()
                ));

            String url = (String) uploadResult.get("secure_url");
            String publicId = (String) uploadResult.get("public_id");
            String originalName = file.getOriginalFilename();
            String fileType = file.getContentType();
            long fileSize = file.getSize();

            if (originalName == null) originalName = "unknown";
            if (fileType == null) fileType = "application/octet-stream";

            Resource resource = Resource.builder()
                .fileName(originalName)
                .fileType(fileType)
                .fileSize(fileSize)
                .url(url)
                .publicId(publicId)
                .user(user)
                .courseId(courseId)
                .build();

            resource = resourceRepository.save(resource);
            return toResponse(resource);

        } catch (Exception e) {
            throw new RuntimeException("Failed to upload file: " + e.getMessage());
        }
    }

    public List<ResourceResponse> getUserResources(Long userId) {
        return resourceRepository.findByUserIdOrderByUploadedAtDesc(userId)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<ResourceResponse> getCourseResources(Long courseId) {
        return resourceRepository.findByCourseIdOrderByUploadedAtDesc(courseId)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<ResourceResponse> getUserCourseResources(Long userId, Long courseId) {
        return resourceRepository.findByUserIdAndCourseIdOrderByUploadedAtDesc(userId, courseId)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public void delete(Long id, Long userId) {
        Resource resource = resourceRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Resource not found"));

        if (!resource.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized to delete this resource");
        }

        try {
            cloudinary.uploader().destroy(resource.getPublicId(), ObjectUtils.emptyMap());
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete file from cloud: " + e.getMessage());
        }

        resourceRepository.delete(resource);
    }

    public ResourceResponse getResourceById(Long id) {
        Resource resource = resourceRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Resource not found"));
        return toResponse(resource);
    }

    public long getResourceCount(Long userId) {
        return resourceRepository.countByUserId(userId);
    }

    private ResourceResponse toResponse(Resource r) {
        return ResourceResponse.builder()
            .id(r.getId())
            .fileName(r.getFileName())
            .fileType(r.getFileType())
            .fileSize(r.getFileSize())
            .url(r.getUrl())
            .publicId(r.getPublicId())
            .userId(r.getUser().getId())
            .userFullName(r.getUser().getFirstName() + " " + r.getUser().getLastName())
            .courseId(r.getCourseId())
            .uploadedAt(r.getUploadedAt())
            .build();
    }
}
