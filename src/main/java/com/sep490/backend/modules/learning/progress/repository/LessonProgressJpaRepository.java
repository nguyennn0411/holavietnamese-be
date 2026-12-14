package com.sep490.backend.modules.learning.progress.repository;
import com.sep490.backend.modules.learning.progress.entity.LessonProgressJpaEntity;


import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
/**
 * Truy vấn tiến độ bài học.
 */
public interface LessonProgressJpaRepository extends JpaRepository<LessonProgressJpaEntity, Long> {
    Optional<LessonProgressJpaEntity> findByEnrollmentIdAndLessonId(Long enrollmentId, Long lessonId);
    List<LessonProgressJpaEntity> findByEnrollmentId(Long enrollmentId);
}
