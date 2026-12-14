package com.sep490.backend.modules.learning.lesson.repository;
import com.sep490.backend.modules.learning.lesson.entity.LessonJpaEntity;



import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
/**
 * Truy vấn bài học.
 */
public interface LessonJpaRepository extends JpaRepository<LessonJpaEntity, Long> {
    List<LessonJpaEntity> findByCourseIdAndPublishedTrueOrderByLessonOrderAscIdAsc(Long courseId);
}
