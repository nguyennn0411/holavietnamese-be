package com.sep490.backend.modules.learning.course.dto;
import com.sep490.backend.modules.learning.course.enums.EnrollmentStatus;


import java.time.Instant;
/**
 * Thông tin đăng ký khóa học.
 */
public record EnrollmentResponse(Long id, Long courseId, String courseTitle, Instant enrolledAt,
                                 EnrollmentStatus status, int progressPercentage) {}
