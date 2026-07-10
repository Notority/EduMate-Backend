package com.edumate.backend.service;

import com.edumate.backend.dto.*;
import com.edumate.backend.entity.*;
import com.edumate.backend.mapper.CourseMapper;
import com.edumate.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseService {
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final CourseMapper courseMapper;

    public CourseResponse getCourseById(Long id) {
        Course course = courseRepository.findByIdWithTeacher(id).orElseThrow();
        return courseMapper.toResponse(course);
    }

    public List<CourseResponse> getAllCourses() {
        return courseRepository.findAllWithTeacher().stream()
                .map(courseMapper::toResponse)
                .collect(Collectors.toList());
    }

    public List<CourseResponse> getCoursesByTeacher(Long teacherId) {
        return courseRepository.findByTeacherId(teacherId).stream()
                .map(courseMapper::toResponse)
                .collect(Collectors.toList());
    }

    public List<CourseResponse> searchCourses(String search, String category, Boolean published) {
        if (search != null && !search.isEmpty()) {
            return courseRepository.searchFiltered(search, category, published).stream()
                    .map(courseMapper::toResponse)
                    .collect(Collectors.toList());
        }
        return courseRepository.findFiltered(category, published).stream()
                .map(courseMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public CourseResponse createCourse(CreateCourseRequest request, User currentUser) {
        User teacher = currentUser.getRole() == Role.ADMIN
                ? userRepository.findById(request.getTeacherId()).orElseThrow(() -> new RuntimeException("Teacher not found"))
                : currentUser;

        Course course = Course.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .color(request.getColor() != null ? request.getColor() : "#732ee4")
                .category(request.getCategory())
                .teacher(teacher)
                .totalModules(request.getTotalModules() != null ? request.getTotalModules() : 10)
                .published(false)
                .isPrivate(request.getIsPrivate() != null ? request.getIsPrivate() : false)
                .price(request.getPrice())
                .approvalRequired(request.getApprovalRequired() != null ? request.getApprovalRequired() : true)
                .build();

        course = courseRepository.save(course);
        return courseMapper.toResponse(course);
    }

    @Transactional
    public CourseResponse updateCourse(Long id, UpdateCourseRequest request, User currentUser) {
        Course course = courseRepository.findByIdWithTeacher(id).orElseThrow();
        validatePermission(course, currentUser);

        if (request.getTitle() != null) course.setTitle(request.getTitle());
        if (request.getDescription() != null) course.setDescription(request.getDescription());
        if (request.getColor() != null) course.setColor(request.getColor());
        if (request.getCategory() != null) course.setCategory(request.getCategory());
        if (request.getPublished() != null) course.setPublished(request.getPublished());
        if (request.getTotalModules() != null) course.setTotalModules(request.getTotalModules());
        if (request.getIsPrivate() != null) course.setIsPrivate(request.getIsPrivate());
        if (request.getPrice() != null) course.setPrice(request.getPrice());
        if (request.getApprovalRequired() != null) course.setApprovalRequired(request.getApprovalRequired());

        if (currentUser.getRole() == Role.ADMIN && request.getTeacherId() != null) {
            User newTeacher = userRepository.findById(request.getTeacherId()).orElseThrow(() -> new RuntimeException("Teacher not found"));
            course.setTeacher(newTeacher);
        }

        course.setUpdatedAt(LocalDateTime.now());
        course = courseRepository.save(course);
        return courseMapper.toResponse(course);
    }

    @Transactional
    public void deleteCourse(Long id, User currentUser) {
        Course course = courseRepository.findByIdWithTeacher(id).orElseThrow();
        validatePermission(course, currentUser);
        courseRepository.delete(course);
    }

    @Transactional
    public CourseResponse togglePublish(Long id, User currentUser) {
        Course course = courseRepository.findByIdWithTeacher(id).orElseThrow();
        validatePermission(course, currentUser);
        course.setPublished(!course.getPublished());
        course.setUpdatedAt(LocalDateTime.now());
        return courseMapper.toResponse(courseRepository.save(course));
    }

    private void validatePermission(Course course, User user) {
        if (user.getRole() != Role.ADMIN && !course.getTeacher().getId().equals(user.getId())) {
            throw new RuntimeException("Not authorized");
        }
    }
}
