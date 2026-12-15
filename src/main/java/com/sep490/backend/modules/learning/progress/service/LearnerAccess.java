package com.sep490.backend.modules.learning.progress.service;
import com.sep490.backend.modules.learning.course.enums.CourseStatus;
import com.sep490.backend.modules.learning.course.repository.CourseRepository;
import com.sep490.backend.modules.learning.course.enums.EnrollmentStatus;
import com.sep490.backend.modules.learning.course.model.Enrollment;
import com.sep490.backend.modules.learning.course.repository.EnrollmentRepository;



import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import com.sep490.backend.common.exception.LearningException;
import static com.sep490.backend.common.exception.LearningException.Kind.*;
/**
 * Kiểm tra quyền truy cập khóa học của học viên.
 */
@Component @RequiredArgsConstructor
public class LearnerAccess {
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;
    /** Bắt buộc đã đăng ký khóa học. */
    public Enrollment requireEnrollment(Long userId, Long courseId, boolean lock) {
        var course = courses.findById(courseId).filter(c -> c.status() == CourseStatus.PUBLISHED || c.status() == CourseStatus.ARCHIVED)
            .orElseThrow(() -> LearningException.notFound("Available course"));
        return (lock ? enrollments.findForUpdate(userId, course.id()) : enrollments.find(userId, course.id()))
            .filter(e -> e.status() != EnrollmentStatus.CANCELLED && e.status() != EnrollmentStatus.DROPPED)
            .orElseThrow(() -> new LearningException(FORBIDDEN, "ENROLLMENT_REQUIRED", "Enroll in this course to access its lessons."));
    }
}
