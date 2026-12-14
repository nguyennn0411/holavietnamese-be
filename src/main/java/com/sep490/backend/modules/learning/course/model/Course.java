package com.sep490.backend.modules.learning.course.model;
import com.sep490.backend.modules.learning.course.enums.CourseStatus;


/**
 * Model khóa học.
 */
public record Course(Long id, String title, String description, String thumbnailUrl, String level,
                     int estimatedDuration, CourseStatus status) {}
