package com.edumate.backend.repository;

import com.edumate.backend.entity.CourseEnquiry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface CourseEnquiryRepository extends JpaRepository<CourseEnquiry, Long> {
  List<CourseEnquiry> findByCourseId(Long courseId);

  List<CourseEnquiry> findByStudentId(Long studentId);

  @Query("SELECT e FROM CourseEnquiry e JOIN FETCH e.course c JOIN FETCH c.teacher t WHERE t.id = :teacherId ORDER BY e.createdAt DESC")
  List<CourseEnquiry> findByTeacherIdOrderByCreatedAtDesc(@Param("teacherId") Long teacherId);

  @Query("SELECT e FROM CourseEnquiry e JOIN FETCH e.course WHERE e.course.id = :courseId AND e.student.id = :studentId")
  java.util.Optional<CourseEnquiry> findByCourseIdAndStudentId(@Param("courseId") Long courseId, @Param("studentId") Long studentId);
}
