package com.edumate.backend.repository;

import com.edumate.backend.entity.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    @Query("SELECT e FROM Enrollment e JOIN FETCH e.course WHERE e.student.id = :studentId")
    List<Enrollment> findByStudentId(@Param("studentId") Long studentId);

    @Query("SELECT e.course.id, COUNT(e) FROM Enrollment e GROUP BY e.course.id ORDER BY COUNT(e) DESC")
    List<Object[]> findTrendingCourses();
}
