package com.sep490.backend.modules.learning.progress.dto;
import com.sep490.backend.modules.learning.lesson.enums.LessonStatus;
import com.sep490.backend.modules.learning.course.enums.EnrollmentStatus;



import java.time.Instant;
import java.util.List;
/**
 * Tiến độ khóa học.
 */
public record LearningProgressResponse(Long courseId, int totalLessons, int completedLessons, int progressPercentage,
    Long lastAccessedLessonId, Instant lastAccessedAt, EnrollmentStatus status, List<LessonState> lessons) {
    /** Trạng thái một bài. */
    public record LessonState(Long lessonId, LessonStatus status, Instant startedAt, Instant completedAt) {}
}
