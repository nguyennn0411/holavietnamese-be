package com.sep490.backend.modules.learning.course.repository;
import com.sep490.backend.modules.learning.course.enums.CourseStatus;
import com.sep490.backend.modules.learning.course.entity.CourseJpaEntity;



import java.util.List;
import org.springframework.data.jpa.repository.*;
/**
 * Truy vấn khóa học.
 */
public interface CourseJpaRepository extends JpaRepository<CourseJpaEntity, Long> {
    List<CourseJpaEntity> findByStatusOrderByIdAsc(CourseStatus status);
    @Query("select count(l) from LessonJpaEntity l where l.course.id = :courseId and l.published = true")
    int countPublishedLessons(Long courseId);
}
