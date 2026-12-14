package com.sep490.backend.modules.learning.course.mapper;
import com.sep490.backend.modules.learning.course.model.Enrollment;
import com.sep490.backend.modules.learning.course.entity.EnrollmentJpaEntity;


/**
 * Chuyển entity đăng ký ↔ model.
 */
public final class EnrollmentMapper {
    private EnrollmentMapper() {}
    public static Enrollment toDomain(EnrollmentJpaEntity e) { return new Enrollment(e.getId(), e.getUser().getId().longValue(), e.getCourse().getId(), e.getEnrolledAt(), e.getStatus(), e.getLastAccessedLessonId(), e.getLastAccessedAt()); }
}
