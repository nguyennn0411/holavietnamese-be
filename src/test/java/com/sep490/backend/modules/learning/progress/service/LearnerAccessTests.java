package com.sep490.backend.modules.learning.progress.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import com.sep490.backend.common.exception.LearningException;
import com.sep490.backend.modules.learning.course.enums.CourseStatus;
import com.sep490.backend.modules.learning.course.model.Course;
import com.sep490.backend.modules.learning.course.repository.CourseRepository;
import com.sep490.backend.modules.learning.course.enums.EnrollmentStatus;
import com.sep490.backend.modules.learning.course.model.Enrollment;
import com.sep490.backend.modules.learning.course.repository.EnrollmentRepository;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Kiểm thử quyền học viên truy cập khóa đã ghi danh.
 * Loại kiểm thử: Unit Test với repository giả lập.
 * Bao gồm khóa bản ghi khi cần, khóa lưu trữ và trạng thái không được phép.
 */
class LearnerAccessTests {
  private CourseRepository courses;
  private EnrollmentRepository enrollments;
  private LearnerAccess access;

  @BeforeEach
  void setUp() {
    courses = mock(CourseRepository.class);
    enrollments = mock(EnrollmentRepository.class);
    access = new LearnerAccess(courses, enrollments);
  }

  // Trường hợp: Học viên truy cập khóa PUBLISHED với tùy chọn khóa enrollment để cập nhật.
  // Mong đợi: Trả enrollment IN_PROGRESS và chỉ dùng findForUpdate.
  @Test
  void returnsActiveEnrollmentAndUsesLockingReadWhenRequested() {
    when(courses.findById(9L)).thenReturn(Optional.of(course(CourseStatus.PUBLISHED)));
    Enrollment enrollment = enrollment(EnrollmentStatus.IN_PROGRESS);
    when(enrollments.findForUpdate(3L, 9L)).thenReturn(Optional.of(enrollment));

    assertThat(access.requireEnrollment(3L, 9L, true)).isSameAs(enrollment);
    verify(enrollments).findForUpdate(3L, 9L);
    verify(enrollments, never()).find(3L, 9L);
  }

  // Trường hợp: Khóa đã ARCHIVED nhưng học viên có enrollment COMPLETED từ trước.
  // Mong đợi: Vẫn truy cập được bản ghi hoàn thành cũ.
  @Test
  void archivedCourseRemainsAvailableToExistingLearner() {
    when(courses.findById(9L)).thenReturn(Optional.of(course(CourseStatus.ARCHIVED)));
    when(enrollments.find(3L, 9L)).thenReturn(Optional.of(enrollment(EnrollmentStatus.COMPLETED)));

    assertThat(access.requireEnrollment(3L, 9L, false).status())
        .isEqualTo(EnrollmentStatus.COMPLETED);
  }

  // Trường hợp: Truy cập khóa DRAFT hoặc enrollment đã CANCELLED.
  // Mong đợi: Báo NOT_FOUND cho khóa nháp, FORBIDDEN cho ghi danh đã hủy.
  @Test
  void rejectsDraftCourseAndCancelledEnrollment() {
    when(courses.findById(9L)).thenReturn(Optional.of(course(CourseStatus.DRAFT)));
    assertThatThrownBy(() -> access.requireEnrollment(3L, 9L, false))
        .isInstanceOfSatisfying(LearningException.class,
            error -> assertThat(error.kind()).isEqualTo(LearningException.Kind.NOT_FOUND));

    when(courses.findById(9L)).thenReturn(Optional.of(course(CourseStatus.PUBLISHED)));
    when(enrollments.find(3L, 9L)).thenReturn(Optional.of(enrollment(EnrollmentStatus.CANCELLED)));
    assertThatThrownBy(() -> access.requireEnrollment(3L, 9L, false))
        .isInstanceOfSatisfying(LearningException.class,
            error -> assertThat(error.kind()).isEqualTo(LearningException.Kind.FORBIDDEN));
  }

  private static Course course(CourseStatus status) {
    return new Course(9L, "Course", "Description", null, "A1", 30, status);
  }

  private static Enrollment enrollment(EnrollmentStatus status) {
    return new Enrollment(7L, 3L, 9L, Instant.EPOCH, status, null, null);
  }
}
