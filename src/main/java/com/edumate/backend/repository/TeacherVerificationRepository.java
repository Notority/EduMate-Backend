package com.edumate.backend.repository;

import com.edumate.backend.entity.TeacherVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TeacherVerificationRepository extends JpaRepository<TeacherVerification, Long> {
    Optional<TeacherVerification> findByUserId(Long userId);
}
