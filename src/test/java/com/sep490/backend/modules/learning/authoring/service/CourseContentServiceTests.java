package com.sep490.backend.modules.learning.authoring.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sep490.backend.common.exception.ContentException;
import com.sep490.backend.modules.learning.authoring.dto.ContentRequests;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Kiểm thử tạo/sửa khóa học và điều kiện xuất bản nội dung.
 * Loại kiểm thử: Unit Test với ContentStore giả lập.
 * Bao gồm kiểm tra level/URL, bài học, quiz cuối khóa, thứ tự module và khóa Learning Path.
 */
class CourseContentServiceTests {
  private ContentStore db;
  private CourseContentService service;

  @BeforeEach
  void setUp() {
    db = mock(ContentStore.class);
    service = new CourseContentService(db);
  }

  // Trường hợp: Tạo khóa A1 có ảnh và nội dung tiếng Việt.
  // Mong đợi: Lưu bản nháp thuộc tác giả ID 7 và cập nhật tiêu đề/mô tả tiếng Việt.
  @Test
  void createCourseStartsAsDraftAndStoresVietnameseContent() {
    var request = course("A1", "/media/course.png");
    when(db.insert(anyString(), any(Object[].class))).thenReturn(41L);

    long id = service.create(request, 7L);

    assertThat(id).isEqualTo(41L);
    verify(db).insert(
        anyString(),
        eq("COURSE-A1"),
        eq("course-a1"),
        eq("Vietnamese A1"),
        eq("Description"),
        eq("A1"),
        eq("/media/course.png"),
        eq(60),
        eq("Outcome"),
        eq(true),
        eq(false),
        eq(7L));
    verify(db).update(
        "UPDATE courses SET title_vi=COALESCE(?,title_vi),description_vi=COALESCE(?,description_vi) WHERE id=?",
        "Tiếng Việt A1",
        "Mô tả",
        41L);
  }

  // Trường hợp: Tạo khóa với level BEGINNER hoặc URL ảnh file:///.
  // Mong đợi: Báo VALIDATION_ERROR và không insert khóa.
  @Test
  void createRejectsUnsupportedLevelAndUnsafeThumbnailUrl() {
    assertValidation(() -> service.create(course("BEGINNER", null), 7L), "Unsupported value");
    assertValidation(() -> service.create(course("A1", "file:///secret.png"), 7L), "Media URL");
    verify(db, never()).insert(anyString(), any(Object[].class));
  }

  // Trường hợp: Xuất bản khóa chưa có bài học PUBLISHED.
  // Mong đợi: Báo lỗi thiếu bài học và không cập nhật trạng thái khóa.
  @Test
  void publishingCourseRequiresAtLeastOnePublishedLesson() {
    when(db.one("SELECT id FROM courses WHERE id=? FOR UPDATE", 41L)).thenReturn(Map.of("id", 41L));
    when(db.count("SELECT count(*) FROM lessons WHERE course_id=? AND published=true", 41L))
        .thenReturn(0L);

    assertValidation(() -> service.status(41L, "PUBLISHED"), "at least one lesson");
    verify(db, never()).update(
        "UPDATE courses SET status=?,updated_at=CURRENT_TIMESTAMP WHERE id=?", "PUBLISHED", 41L);
  }

  // Trường hợp: Gắn quiz của khóa khác, quiz bài học và quiz COURSE cùng khóa làm bài cuối.
  // Mong đợi: Hai trường hợp đầu bị từ chối; quiz COURSE ID 72 được gắn vào khóa ID 41.
  @Test
  void finalAssessmentMustBeCourseQuizFromSameCourse() {
    when(db.one("SELECT id FROM courses WHERE id=? FOR UPDATE", 41L)).thenReturn(Map.of("id", 41L));
    when(db.one("SELECT course_id,quiz_type FROM quizzes WHERE id=?", 70L))
        .thenReturn(Map.of("courseId", 42L, "quizType", "COURSE"));
    assertValidation(() -> service.setFinalAssessment(41L, 70L), "from this course");

    when(db.one("SELECT course_id,quiz_type FROM quizzes WHERE id=?", 71L))
        .thenReturn(Map.of("courseId", 41L, "quizType", "LESSON"));
    assertValidation(() -> service.setFinalAssessment(41L, 71L), "course quiz");

    when(db.one("SELECT course_id,quiz_type FROM quizzes WHERE id=?", 72L))
        .thenReturn(Map.of("courseId", 41L, "quizType", "COURSE"));
    service.setFinalAssessment(41L, 72L);
    verify(db).update(
        "UPDATE courses SET final_assessment_quiz_id=?,updated_at=CURRENT_TIMESTAMP WHERE id=?",
        72L,
        41L);
  }

  // Trường hợp: Xuất bản bài thiếu hoạt động bắt buộc rồi thiếu quiz đã xuất bản.
  // Mong đợi: Lần lượt báo thiếu required activity và attached quizzes.
  @Test
  void publishingLessonRequiresLearningActivityAndPublishedQuiz() {
    when(db.one("SELECT * FROM lessons WHERE id=?", 21L))
        .thenReturn(Map.of("id", 21L, "courseId", 41L));
    when(db.one("SELECT id FROM courses WHERE id=? FOR UPDATE", 41L)).thenReturn(Map.of("id", 41L));
    when(db.count(
            "SELECT count(*) FROM lesson_activities WHERE lesson_id=? AND status='PUBLISHED' AND"
                + " is_required=true",
            21L))
        .thenReturn(0L);
    assertValidation(() -> service.lessonStatus(21L, "PUBLISHED"), "required activity");

    when(db.count(
            "SELECT count(*) FROM lesson_activities WHERE lesson_id=? AND status='PUBLISHED' AND"
                + " is_required=true",
            21L))
        .thenReturn(1L);
    when(db.count(anyString(), any(Object[].class))).thenReturn(1L);
    assertValidation(() -> service.lessonStatus(21L, "PUBLISHED"), "attached quizzes");
  }

  // Trường hợp: Sắp module với ID trùng, ID lạ rồi danh sách đúng [2,1].
  // Mong đợi: Hai yêu cầu đầu bị từ chối; yêu cầu cuối ghi thứ tự 1 cho ID 2,
  // thứ tự 2 cho ID 1.
  @Test
  void reorderModulesMustContainEveryCurrentModuleExactlyOnce() {
    when(db.one("SELECT id FROM courses WHERE id=? FOR UPDATE", 41L)).thenReturn(Map.of("id", 41L));
    when(db.rows("SELECT id FROM course_units WHERE course_id=?", 41L))
        .thenReturn(List.of(Map.of("id", 1L), Map.of("id", 2L)));

    assertValidation(() -> service.reorderModules(41L, List.of(1L, 1L)), "exactly once");
    assertValidation(() -> service.reorderModules(41L, List.of(1L, 3L)), "exactly once");

    service.reorderModules(41L, List.of(2L, 1L));
    verify(db).update(anyString(), eq(1), eq(2L));
    verify(db).update(anyString(), eq(2), eq(1L));
  }

  private static ContentRequests.Course course(String level, String thumbnail) {
    return new ContentRequests.Course(
        "COURSE-A1",
        "course-a1",
        "Vietnamese A1",
        "Description",
        level,
        thumbnail,
        60,
        "Outcome",
        true,
        "Tiếng Việt A1",
        "Mô tả");
  }

  private static void assertValidation(Runnable action, String message) {
    assertThatThrownBy(action::run)
        .isInstanceOfSatisfying(
            ContentException.class,
            error -> {
              assertThat(error.code).isEqualTo("VALIDATION_ERROR");
              assertThat(error).hasMessageContaining(message);
            });
  }
  // Trường hợp: Vị trí cũ đặt A2.2 trước A2.1 nhưng học viên mới xong 3/5 bài A2.1;
  // sau đó hoàn thành đủ 5 bài và không có đánh giá cuối.
  // Mong đợi: A2.2 bị khóa sau A2.1 cho đến khi A2.1 hoàn tất.
  @Test
  void aPathCourseStaysLockedUntilTheCourseBeforeItIsCompleted() {
    when(db.rows(org.mockito.ArgumentMatchers.startsWith("SELECT c.id, c.code, c.slug, c.title, c.title_vi, c.level, p.position"), eq(7L)))
        .thenReturn(List.of(
            Map.of("id", 30L, "code", "BV-A2-02", "title", "A2.2 Food", "titleVi", "A2.2 Ăn uống", "level", "A2", "position", 1),
            Map.of("id", 20L, "code", "BV-A2-01", "title", "A2.1 Everyday life", "titleVi", "A2.1 Sinh hoạt", "level", "A2", "position", 2)));
    when(db.count(org.mockito.ArgumentMatchers.startsWith("SELECT count(*) FROM lessons WHERE course_id=?"), eq(20L)))
        .thenReturn(5L);
    when(db.count(org.mockito.ArgumentMatchers.startsWith("SELECT count(DISTINCT p.lesson_id)"), eq(7L), eq(20L)))
        .thenReturn(3L);

    // Even if legacy DB positions had A2.2 before A2.1, A2.1 is open and A2.2 is locked behind A2.1.
    assertThat(service.blockingPathCourse(7L, 20L)).isEmpty();
    assertThat(service.blockingPathCourse(7L, 30L)).contains(20L);

    // All lessons done and no final assessment: the next course opens.
    when(db.count(org.mockito.ArgumentMatchers.startsWith("SELECT count(DISTINCT p.lesson_id)"), eq(7L), eq(20L)))
        .thenReturn(5L);
    when(db.rows(org.mockito.ArgumentMatchers.startsWith("SELECT q.id FROM courses c"), eq(20L))).thenReturn(List.of());

    assertThat(service.blockingPathCourse(7L, 30L)).isEmpty();
  }

  // Trường hợp: Xem khóa ID 99 không thuộc Learning Path của học viên.
  // Mong đợi: Không trả khóa học chặn đường học.
  @Test
  void aCourseOutsideTheLearningPathIsNeverPathLocked() {
    when(db.rows(org.mockito.ArgumentMatchers.startsWith("SELECT c.id, c.code, c.slug, c.title, c.title_vi, c.level, p.position"), eq(7L)))
        .thenReturn(List.of(
            Map.of("id", 20L, "code", "BV-A2-01", "title", "A2.1 Everyday life", "level", "A2", "position", 1)));

    assertThat(service.blockingPathCourse(7L, 99L)).isEmpty();
  }
}
