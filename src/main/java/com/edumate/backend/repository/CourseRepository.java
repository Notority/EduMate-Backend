package com.edumate.backend.repository;

import com.edumate.backend.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {
    @Query("SELECT c FROM Course c JOIN FETCH c.teacher WHERE c.teacher.id = :teacherId")
    List<Course> findByTeacherId(@Param("teacherId") Long teacherId);
    
    @Query("SELECT c FROM Course c JOIN FETCH c.teacher WHERE " +
           "(:category IS NULL OR c.category = :category) AND " +
           "(:published IS NULL OR c.published = :published)")
    List<Course> findFiltered(@Param("category") String category, @Param("published") Boolean published);

    @Query("SELECT c FROM Course c JOIN FETCH c.teacher WHERE " +
           "(LOWER(c.title) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(c.description) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
           "(:category IS NULL OR c.category = :category) AND " +
           "(:published IS NULL OR c.published = :published)")
    List<Course> searchFiltered(@Param("search") String search, @Param("category") String category, @Param("published") Boolean published);

    @Query("SELECT c FROM Course c JOIN FETCH c.teacher")
    List<Course> findAllWithTeacher();

    @Query("SELECT c FROM Course c JOIN FETCH c.teacher WHERE c.id = :id")
    java.util.Optional<Course> findByIdWithTeacher(@Param("id") Long id);

    @Query("SELECT c FROM Course c JOIN FETCH c.teacher WHERE c.published = :published")
    List<Course> findByPublishedWithTeacher(@Param("published") Boolean published);
}
