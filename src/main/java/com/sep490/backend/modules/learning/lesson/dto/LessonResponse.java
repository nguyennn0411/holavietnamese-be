package com.sep490.backend.modules.learning.lesson.dto;
import com.sep490.backend.modules.learning.lesson.enums.LessonStatus;



import java.time.Instant;
/**
 * Bài học trả về FE.
 */
public record LessonResponse(Long id, Long courseId, String title, String description, int lessonOrder,
    String content, String videoUrl, String audioUrl, int estimatedDuration, LessonStatus learningStatus,
    Long previousLessonId, Long nextLessonId, Instant startedAt, Instant completedAt) {}
