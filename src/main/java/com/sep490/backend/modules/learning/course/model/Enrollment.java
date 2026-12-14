package com.sep490.backend.modules.learning.course.model;
import com.sep490.backend.modules.learning.course.enums.EnrollmentStatus;


import java.time.Instant;
/**
 * Model đăng ký khóa học.
 */
public record Enrollment(Long id, Long userId, Long courseId, Instant enrolledAt, EnrollmentStatus status,
                         Long lastAccessedLessonId, Instant lastAccessedAt) {
    /** Tiếp tục học (cập nhật trạng thái). */
    public Enrollment resume(Instant now) {
        return new Enrollment(id, userId, courseId, now, EnrollmentStatus.ACTIVE, null, null);
    }
}
