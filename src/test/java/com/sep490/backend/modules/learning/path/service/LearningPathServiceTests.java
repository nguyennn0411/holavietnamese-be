package com.sep490.backend.modules.learning.path.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import com.sep490.backend.common.exception.ContentException;
import com.sep490.backend.common.exception.LearningException;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.modules.learning.course.service.CourseService;
import com.sep490.backend.modules.learning.path.dto.LearningPathRequests;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Kiểm thử chọn và sắp xếp Learning Path cho học viên.
 * Loại kiểm thử: Unit Test với ContentStore/dịch vụ ghi danh giả lập.
 * Bao gồm mức CEFR, khóa còn thiếu, thứ tự tự nhiên và bảo vệ tiến độ đang học.
 */
class LearningPathServiceTests {
  private ContentStore db;
  private CourseService enrollments;
  private NotificationPort notifications;
  private LearningPathService service;

  @BeforeEach
  void setUp() {
    db = mock(ContentStore.class);
    enrollments = mock(CourseService.class);
    notifications = mock(NotificationPort.class);
    service = new LearningPathService(db, enrollments, notifications);
  }

  // Trường hợp: Cập nhật level mà thiếu source hoặc có source mà thiếu level.
  // Mong đợi: Cả hai yêu cầu bị từ chối để lưu hai giá trị cùng nhau.
  @Test
  void levelAndSourceMustBeUpdatedTogether() {
    var missingSource = new LearningPathRequests.Preferences("A1", null, List.of("travel"), 15, null);
    var missingLevel = new LearningPathRequests.Preferences(null, "PROFILE", List.of(), 15, null);

    assertThatThrownBy(() -> service.updatePreferences(3L, missingSource))
        .isInstanceOf(LearningException.class)
        .hasMessageContaining("cùng nhau");
    assertThatThrownBy(() -> service.updatePreferences(3L, missingLevel))
        .isInstanceOf(LearningException.class);
  }

  // Trường hợp: Áp dụng lộ trình rỗng hoặc chỉ chứa khóa ID 99 chưa xuất bản.
  // Mong đợi: Báo thiếu khóa hoặc COURSE_NOT_PUBLISHED, không ghi danh.
  @Test
  void applyRequiresAtLeastOnePublishedCourse() {
    assertThatThrownBy(() -> service.apply(3L, List.of()))
        .isInstanceOf(LearningException.class)
        .hasMessageContaining("ít nhất một khóa học");

    when(db.rows(anyString(), eq(99L))).thenReturn(List.of());
    assertThatThrownBy(() -> service.apply(3L, List.of(99L)))
        .isInstanceOfSatisfying(ContentException.class,
            error -> assertThat(error.code).isEqualTo("COURSE_NOT_PUBLISHED"));
    verifyNoInteractions(enrollments);
  }

  // Trường hợp: Cấp A1 có khóa bắt buộc 5 (A1) và 6 (A2); học viên 3 chưa chọn khóa 5.
  // Mong đợi: Chỉ khóa 5 bị thiếu; chọn khóa 5 hoặc đã học xong khóa 5 thì không còn thiếu.
  @Test
  void missingRequiredCoursesAreThoseOfTheLevelNotChosenAndNotFinished() {
    when(db.rows(contains("is_required=true"))).thenReturn(List.of(
        Map.of("id", 5L, "code", "A1-CORE", "title", "Core A1", "titleVi", "Nền tảng A1", "level", "A1"),
        Map.of("id", 6L, "code", "A2-CORE", "title", "Core A2", "titleVi", "Nền tảng A2", "level", "A2")));

    assertThat(service.missingRequiredCourses(3L, "A1", List.of(1L)))
        .extracting(course -> course.get("id")).containsExactly(5L);
    assertThat(service.missingRequiredCourses(3L, "A1", List.of(1L, 5L))).isEmpty();
    assertThat(service.missingRequiredCourses(3L, null, List.of())).isEmpty();

    when(db.count(contains("status='COMPLETED'"), eq(3L), eq(5L))).thenReturn(1L);
    assertThat(service.missingRequiredCourses(3L, "A1", List.of(1L))).isEmpty();
  }

  // Trường hợp: Học viên 3 (cấp A1) áp dụng lộ trình chỉ có khóa tự chọn 1, thiếu khóa bắt buộc 5.
  // Mong đợi: Từ chối, nêu tên khóa bắt buộc và không ghi danh khóa nào.
  @Test
  void applyingAPathWithoutTheLevelsRequiredCourseIsRefused() {
    when(db.one("SELECT target_level,learning_goal,daily_learning_goal_minutes FROM users WHERE id=?", 3L))
        .thenReturn(Map.of("targetLevel", "A1", "learningGoal", ""));
    when(db.rows("SELECT * FROM learning_path_preferences WHERE user_id=?", 3L)).thenReturn(List.of());
    when(db.rows(anyString(), eq(1L))).thenReturn(List.of(
        Map.of("id", 1L, "code", "A1-TRAVEL", "title", "Travel", "level", "A1", "isRequired", false)));
    when(db.rows(contains("is_required=true"))).thenReturn(List.of(
        Map.of("id", 5L, "code", "A1-CORE", "title", "Core A1", "titleVi", "Nền tảng A1", "level", "A1")));

    assertThatThrownBy(() -> service.apply(3L, List.of(1L)))
        .isInstanceOf(LearningException.class)
        .hasMessageContaining("Nền tảng A1");
    verifyNoInteractions(enrollments);
  }

  // Trường hợp: Học viên chưa có mức CEFR trong hồ sơ hoặc preference.
  // Mong đợi: Yêu cầu Placement Test, không đoán khóa đề xuất.
  @Test
  void recommendationWithoutResolvedLevelRequestsPlacementInsteadOfGuessing() {
    when(db.one("SELECT target_level,learning_goal,daily_learning_goal_minutes FROM users WHERE id=?", 3L))
        .thenReturn(Map.of("learningGoal", ""));
    when(db.rows("SELECT * FROM learning_path_preferences WHERE user_id=?", 3L))
        .thenReturn(List.of());

    var result = service.recommendation(3L);

    assertThat(result).containsEntry("requiresLevel", true)
        .containsEntry("recommendedCourse", null);
    assertThat((List<?>) result.get("courses")).isEmpty();
  }

  // Trường hợp: Tìm level tiếp theo từ A1 tới C2, kể cả b1 viết thường và giá trị sai.
  // Mong đợi: Theo thứ tự A2/B1/B2/C2; C2, null và INVALID không có level sau.
  @Test
  void resolvesNextCefrLevelAcrossA1ToC2AndStopsAtC2() {
    assertThat(service.nextLevelAfter("A1")).isEqualTo("A2");
    assertThat(service.nextLevelAfter("A2")).isEqualTo("B1");
    assertThat(service.nextLevelAfter("b1")).isEqualTo("B2");
    assertThat(service.nextLevelAfter("C1")).isEqualTo("C2");
    assertThat(service.nextLevelAfter("C2")).isNull();
    assertThat(service.nextLevelAfter(null)).isNull();
    assertThat(service.nextLevelAfter("INVALID")).isNull();
  }

  // Trường hợp: Một khóa A2 đã xong; khóa khác xong bài nhưng chưa đậu quiz cuối.
  // Mong đợi: Chỉ khóa thứ hai còn yêu cầu, 0 bài thiếu và quizPending=true.
  @Test
  void remainingRequirementsTracksIncompleteLessonsAndPendingCourseQuiz() {
    var doneCourse = Map.<String, Object>of(
        "id", 1L, "title", "A2 Intro", "level", "A2",
        "totalLessons", 3L, "completedLessons", 3L,
        "courseCompleted", true);
    var pendingQuizCourse = Map.<String, Object>of(
        "id", 2L, "title", "A2 Conversation", "titleVi", "Hội thoại A2", "level", "A2",
        "totalLessons", 4L, "completedLessons", 4L,
        "finalQuizId", 77L, "finalQuizTitle", "A2 Final Quiz", "finalQuizPassed", false,
        "courseCompleted", false);
    var remaining = service.remainingRequirements(List.of(doneCourse, pendingQuizCourse));

    assertThat(remaining).singleElement().satisfies(item -> {
      assertThat(item.get("id")).isEqualTo(2L);
      assertThat(item.get("remainingLessons")).isEqualTo(0L);
      assertThat(item.get("quizPending")).isEqualTo(true);
      assertThat(item.get("finalQuizId")).isEqualTo(77L);
    });
  }
  // Trường hợp: Danh sách khóa A1/A2 bị đảo thứ tự và có nhãn số 1, 2, 3, 10.
  // Mong đợi: Sắp BV-A1-00 trước BV-A1-01, rồi A2.1, A2.2, A2.3, A2.10.
  @Test
  void recommendedCoursesAreListedInCourseOrder() {
    var path = service.inCourseOrder(List.of(
        Map.<String,Object>of("id", 4L, "level", "A2", "title", "Health and seeing a doctor", "titleVi", "A2.3 Sức khỏe và đi khám bệnh"),
        Map.<String,Object>of("id", 1L, "level", "A2", "title", "Dining, shopping and transport", "titleVi", "A2.2 Ăn uống, mua sắm và đi lại"),
        Map.<String,Object>of("id", 9L, "level", "A2", "title", "A2.10 Review"),
        Map.<String,Object>of("id", 7L, "level", "A1", "code", "BV-A1-01", "title", "A1.1 Meeting People"),
        Map.<String,Object>of("id", 8L, "level", "A1", "code", "BV-A1-00", "title", "Foundation Level 1 (A1)"),
        Map.<String,Object>of("id", 2L, "level", "A2", "title", "Everyday life", "titleVi", "A2.1 Sinh hoạt hằng ngày")));

    assertThat(path).extracting(c -> c.get("id")).containsExactly(8L, 7L, 2L, 1L, 4L, 9L);
  }

  // Trường hợp: So A2.9/A2.10, chữ hoa/thường và A2/A2.1.
  // Mong đợi: So phần số theo giá trị, không phân biệt hoa/thường.
  @Test
  void naturalCompareReadsNumbersAsNumbers() {
    assertThat(LearningPathService.naturalCompare("A2.9", "A2.10")).isNegative();
    assertThat(LearningPathService.naturalCompare("a2.1 x", "A2.1 X")).isZero();
    assertThat(LearningPathService.naturalCompare("A2", "A2.1")).isNegative();
  }
  // Trường hợp: Khóa đầu đã xong, khóa thứ hai đang học, khóa thứ ba chưa mở.
  // Mong đợi: Hai khóa đầu không khóa, khóa thứ ba chờ khóa thứ hai.
  @Test
  void pathCoursesOpenOneByOne() {
    var first = new java.util.HashMap<String,Object>(Map.of("id", 1L, "title", "A2.1 Everyday life", "courseCompleted", true, "totalLessons", 5L));
    var second = new java.util.HashMap<String,Object>(Map.of("id", 2L, "title", "A2.2 Food", "courseCompleted", false, "totalLessons", 4L));
    var third = new java.util.HashMap<String,Object>(Map.of("id", 3L, "title", "A2.3 Health", "courseCompleted", false, "totalLessons", 6L));

    LearningPathService.markPathLocks(List.of(first, second, third));

    assertThat(first).containsEntry("pathLocked", false);
    assertThat(second).containsEntry("pathLocked", false);
    assertThat(third).containsEntry("pathLocked", true).containsEntry("unlockAfterCourseId", 2L)
        .containsEntry("unlockAfterTitle", "A2.2 Food");
  }

  // Trường hợp: Thay lộ trình khi khóa A2.2 đã có tiến độ hoạt động;
  // sau đó hoàn thành 4/4 bài và thử bỏ khóa cùng level.
  // Mong đợi: Khi học dở hoặc đã hoàn thành cùng level đều không cho bỏ khóa,
  // không tạo ghi danh mới.
  @Test
  void applyRejectsDroppingInProgressOrSameLevelCompletedCourse() {
    when(db.rows(contains("FROM courses WHERE id=?"), eq(1L)))
        .thenReturn(List.of(new java.util.HashMap<>(Map.of("id", 1L, "title", "A2.1 Daily", "titleVi", "A2.1 Sinh hoạt", "level", "A2"))));
    when(db.rows(contains("FROM courses WHERE id=?"), eq(3L)))
        .thenReturn(List.of(new java.util.HashMap<>(Map.of("id", 3L, "title", "A2.3 Health", "titleVi", "A2.3 Sức khỏe", "level", "A2"))));
    when(db.rows(contains("FROM courses WHERE id=?"), eq(2L)))
        .thenReturn(List.of(new java.util.HashMap<>(Map.of("id", 2L, "title", "A2.2 Food", "titleVi", "A2.2 Ăn uống", "level", "A2"))));
    when(db.one(contains("FROM learning_path_preferences"), eq(7L)))
        .thenReturn(Map.of("activeCourseId", 2L, "preferenceVersion", 1L));
    when(db.rows(contains("FROM learning_path_courses"), eq(7L)))
        .thenReturn(List.of(Map.of("courseId", 2L), Map.of("courseId", 3L)));
    when(db.rows(contains("FROM enrollments"), eq(7L), eq(2L)))
        .thenReturn(List.of(Map.of("id", 50L, "status", "ACTIVE")));
    when(db.count(contains("FROM lessons WHERE course_id=?"), eq(2L))).thenReturn(4L);
    when(db.count(contains("FROM lesson_progress"), eq(50L))).thenReturn(0L);
    when(db.count(contains("FROM activity_progress"), eq(7L), eq(2L))).thenReturn(1L);
    when(db.count(contains("FROM quiz_attempts"), eq(7L), eq(2L))).thenReturn(0L);
    when(db.rows(contains("FROM quizzes"), eq(2L))).thenReturn(List.of());

    // Any path change (even adding course 1 while keeping course 2) is blocked while course 2 is in progress.
    assertThatThrownBy(() -> service.apply(7L, List.of(1L, 2L, 3L)))
        .isInstanceOf(LearningException.class)
        .hasMessageContaining("đang học dở");
    assertThatThrownBy(() -> service.apply(7L, List.of(3L)))
        .isInstanceOf(LearningException.class)
        .hasMessageContaining("đang học dở");
    verifyNoInteractions(enrollments);

    // Once course 2 is completed (4/4 lessons), dropping it on the same level is still blocked.
    when(db.count(contains("FROM lesson_progress p JOIN lessons l ON l.id=p.lesson_id WHERE p.enrollment_id=? AND p.status='COMPLETED'"), eq(50L)))
        .thenReturn(4L);
    assertThatThrownBy(() -> service.apply(7L, List.of(3L)))
        .isInstanceOf(LearningException.class)
        .hasMessageContaining("đã hoàn thành");
  }
}
