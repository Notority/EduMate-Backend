package com.edumate.backend.repository;

import com.edumate.backend.entity.TeacherEarning;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface TeacherEarningRepository extends JpaRepository<TeacherEarning, Long> {
  List<TeacherEarning> findByTeacherId(Long teacherId);

  @Query("SELECT COALESCE(SUM(e.amount), 0) FROM TeacherEarning e WHERE e.teacher.id = :teacherId")
  Double getTotalEarningsByTeacherId(@Param("teacherId") Long teacherId);

  @Query("SELECT COALESCE(SUM(e.amount), 0) FROM TeacherEarning e WHERE e.teacher.id = :teacherId AND e.course.id = :courseId")
  Double getEarningsByCourseId(@Param("teacherId") Long teacherId, @Param("courseId") Long courseId);
}
