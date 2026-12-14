package com.sep490.backend.modules.learning.course.dto;
import com.sep490.backend.modules.learning.course.enums.EnrollmentStatus;



/**
 * Khóa học của tôi (kèm tiến độ).
 */
public record MyCourseResponse(Long enrollmentId, Long courseId, String title, String thumbnailUrl, String level,
                               int totalLessons, int completedLessons, int progressPercentage,
                               EnrollmentStatus status, Long lastAccessedLessonId) {}
