package com.edumate.backend.repository;

import com.edumate.backend.entity.Resource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ResourceRepository extends JpaRepository<Resource, Long> {
    List<Resource> findByUserIdOrderByUploadedAtDesc(Long userId);
    List<Resource> findByCourseIdOrderByUploadedAtDesc(Long courseId);
    List<Resource> findByUserIdAndCourseIdOrderByUploadedAtDesc(Long userId, Long courseId);
    long countByUserId(Long userId);
    long countByCourseId(Long courseId);

    @Query("SELECT r FROM Resource r WHERE LOWER(r.fileName) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Resource> searchByFileName(@Param("keyword") String keyword);

    @Query("SELECT r FROM Resource r WHERE r.courseId = :courseId AND LOWER(r.fileName) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Resource> searchByCourseIdAndFileName(@Param("courseId") Long courseId, @Param("keyword") String keyword);
}
