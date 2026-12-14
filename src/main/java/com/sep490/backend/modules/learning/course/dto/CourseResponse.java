package com.sep490.backend.modules.learning.course.dto;
import com.sep490.backend.modules.learning.course.enums.CourseStatus;
import com.sep490.backend.modules.learning.course.model.Course;


/**
 * Khóa học trả về FE.
 */
public record CourseResponse(Long id, String title, String description, String thumbnailUrl, String level,
                             int estimatedDuration, int totalLessons, CourseStatus status) {
    public static CourseResponse from(Course c, int count) {
        return new CourseResponse(c.id(), c.title(), c.description(), c.thumbnailUrl(), c.level(), c.estimatedDuration(), count, c.status());
    }
}
