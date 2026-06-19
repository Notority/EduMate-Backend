package com.edumate.backend.repository;

import com.edumate.backend.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByTeacherId(Long teacherId);
    
    @Query("SELECT c FROM Course c WHERE " +
           "(:search IS NULL OR LOWER(c.title) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(c.description) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
           "(:category IS NULL OR c.category = :category) AND " +
           "(:published IS NULL OR c.published = :published)")
    List<Course> searchCourses(@Param("search") String search, @Param("category") String category, @Param("published") Boolean published);
    
    List<Course> findByCategory(String category);
    List<Course> findByPublished(Boolean published);
}
