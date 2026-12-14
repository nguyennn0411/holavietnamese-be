package com.sep490.backend.modules.learning.progress.model;
import com.sep490.backend.modules.learning.lesson.enums.LessonStatus;



import java.time.Instant;
/**
 * Model tiến độ bài học.
 */
public record LessonProgress(Long id, Long enrollmentId, Long lessonId, LessonStatus status, Instant startedAt, Instant completedAt) {
    /** Bắt đầu bài. */
    public static LessonProgress start(Long enrollmentId, Long lessonId, Instant now) {
        return new LessonProgress(null, enrollmentId, lessonId, LessonStatus.IN_PROGRESS, now, null);
    }
    /** Hoàn thành bài. */
    public LessonProgress complete(Instant now) {
        return status == LessonStatus.COMPLETED ? this : new LessonProgress(id, enrollmentId, lessonId, LessonStatus.COMPLETED, startedAt == null ? now : startedAt, now);
    }
}
