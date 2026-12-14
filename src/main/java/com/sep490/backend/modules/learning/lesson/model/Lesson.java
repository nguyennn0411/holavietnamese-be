package com.sep490.backend.modules.learning.lesson.model;

/**
 * Model bài học.
 */
public record Lesson(Long id, Long courseId, String title, String description, int lessonOrder,
                     String content, String videoUrl, String audioUrl, int estimatedDuration, boolean published) {}
