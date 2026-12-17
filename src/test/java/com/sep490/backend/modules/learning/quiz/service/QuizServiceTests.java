package com.sep490.backend.modules.learning.quiz.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import com.sep490.backend.common.exception.ContentException;
import com.sep490.backend.modules.learning.authoring.dto.ContentRequests;
import com.sep490.backend.modules.learning.lesson.service.ActivityProgressService;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Kiểm thử quản lý quiz và lượt làm của học viên.
 * Loại kiểm thử: Unit Test với ContentStore giả lập.
 * Bao gồm gắn bài/khóa, điều kiện xuất bản, phiên bản và bỏ dở lượt làm.
 */
class QuizServiceTests {
  private ContentStore db;
  private QuestionScoring scoring;
  private ActivityProgressService progress;
  private QuizService service;

  @BeforeEach
  void setUp() {
    db = mock(ContentStore.class);
    scoring = mock(QuestionScoring.class);
    progress = mock(ActivityProgressService.class);
    service = new QuizService(db, scoring, progress,
        Clock.fixed(Instant.parse("2026-01-02T03:04:05Z"), ZoneOffset.UTC));
  }

  // Trường hợp: Tạo quiz LESSON cho bài ID 21 thuộc khóa ID 9.
  // Mong đợi: Lưu quiz ID 41 với ngưỡng 70%, thời gian 10 phút và nội dung tiếng Việt.
  @Test
  void createsLessonQuizForMatchingCourse() {
    when(db.one("SELECT course_id FROM lessons WHERE id=?", 21L)).thenReturn(Map.of("courseId", 9L));
    when(db.one("SELECT id FROM courses WHERE id=?", 9L)).thenReturn(Map.of("id", 9L));
    when(db.insert(anyString(), any(Object[].class))).thenReturn(41L);

    long id = service.create(quiz("LESSON", 9L, 21L));

    assertThat(id).isEqualTo(41L);
    verify(db).insert(anyString(), eq("Quiz"), eq("Description"), eq("LESSON"), eq(9L),
        eq(21L), eq(BigDecimal.valueOf(70)), eq(10), isNull(), eq(false));
    verify(db).update(anyString(), eq("Bài kiểm tra"), eq("Mô tả"), eq(41L));
  }

  // Trường hợp: Quiz LESSON không có bài hoặc bài thuộc khóa ID 10 khác ID 9.
  // Mong đợi: Cả hai bị từ chối bằng VALIDATION_ERROR.
  @Test
  void rejectsLessonQuizWithoutLessonOrFromDifferentCourse() {
    assertValidation(() -> service.create(quiz("LESSON", 9L, null)), "requires a lesson");
    when(db.one("SELECT course_id FROM lessons WHERE id=?", 21L)).thenReturn(Map.of("courseId", 10L));
    assertValidation(() -> service.create(quiz("LESSON", 9L, 21L)), "lesson's course");
  }

  // Trường hợp: Xuất bản quiz không có câu hoặc chứa câu DRAFT.
  // Mong đợi: Báo thiếu câu hoặc yêu cầu xuất bản câu đã chọn trước.
  @Test
  void publishingQuizRequiresAtLeastOnePublishedValidQuestion() {
    when(db.one("SELECT id FROM quizzes WHERE id=? FOR UPDATE", 41L)).thenReturn(Map.of("id", 41L));
    when(db.rows(anyString(), eq(41L))).thenReturn(List.of());

    assertValidation(() -> service.status(41L, "PUBLISHED"), "at least one question");

    when(db.rows(anyString(), eq(42L))).thenReturn(List.of(Map.of(
        "status", "DRAFT", "questionType", "MULTIPLE_CHOICE",
        "optionsSnapshotJson", "[]", "correctAnswerJson", "{}")));
    when(db.one("SELECT id FROM quizzes WHERE id=? FOR UPDATE", 42L)).thenReturn(Map.of("id", 42L));
    assertValidation(() -> service.status(42L, "PUBLISHED"), "Publish every selected question");
  }

  // Trường hợp: Thêm lại câu ID 70 đã có trong quiz ID 41 với 10 điểm.
  // Mong đợi: Cập nhật điểm, không tạo liên kết trùng và tăng version quiz.
  @Test
  void addingExistingQuestionUpdatesPointsAndBumpsQuizVersion() {
    when(db.one("SELECT id FROM quizzes WHERE id=? FOR UPDATE", 41L)).thenReturn(Map.of("id", 41L));
    when(db.one("SELECT id FROM questions WHERE id=?", 70L)).thenReturn(Map.of("id", 70L));
    when(db.count("SELECT count(*) FROM quiz_questions WHERE quiz_id=? AND question_id=?", 41L, 70L))
        .thenReturn(1L);

    service.addQuestion(41L, new ContentRequests.QuizQuestion(70L, BigDecimal.TEN));

    verify(db).update("UPDATE quiz_questions SET points=? WHERE quiz_id=? AND question_id=?",
        BigDecimal.TEN, 41L, 70L);
    verify(db).update("UPDATE quizzes SET version=version+1,updated_at=CURRENT_TIMESTAMP WHERE id=?", 41L);
  }

  // Trường hợp: Xóa câu cuối cùng khỏi quiz PUBLISHED.
  // Mong đợi: Báo lỗi giữ ít nhất một câu và không DELETE liên kết câu.
  @Test
  void publishedQuizCannotLoseItsLastQuestion() {
    when(db.one("SELECT id FROM quizzes WHERE id=? FOR UPDATE", 41L)).thenReturn(Map.of("id", 41L));
    when(db.count("SELECT count(*) FROM quiz_questions WHERE quiz_id=?", 41L)).thenReturn(1L);
    when(db.one("SELECT status FROM quizzes WHERE id=?", 41L)).thenReturn(Map.of("status", "PUBLISHED"));

    assertValidation(() -> service.removeQuestion(41L, 70L), "keep at least one question");
    verify(db, never()).update("DELETE FROM quiz_questions WHERE quiz_id=? AND question_id=?", 41L, 70L);
  }

  // Trường hợp: Học viên bắt đầu quiz ID 41 còn DRAFT.
  // Mong đợi: Báo QUIZ_NOT_PUBLISHED sau khi khóa tài khoản học viên.
  @Test
  void learnerCannotStartUnpublishedQuiz() {
    when(db.one("SELECT * FROM quizzes WHERE id=? FOR UPDATE", 41L))
        .thenReturn(Map.of("id", 41L, "status", "DRAFT"));

    assertThatThrownBy(() -> service.start(3L, 41L))
        .isInstanceOfSatisfying(ContentException.class,
            error -> assertThat(error.code).isEqualTo("QUIZ_NOT_PUBLISHED"));
    verify(progress).lockUser(3L);
  }

  // Trường hợp: Sửa quiz cũ có ba lượt làm và cấu hình giới hạn lượt cũ.
  // Mong đợi: Giữ quiz gắn bài/khóa hiện tại, cập nhật max_attempts thành null.
  @Test
  void editingLegacyQuizClearsAttemptLimitWithoutMovingIt() {
    when(db.one("SELECT * FROM quizzes WHERE id=? FOR UPDATE", 41L))
        .thenReturn(Map.of("id", 41L, "lessonId", 21L, "courseId", 9L));
    when(db.one("SELECT course_id FROM lessons WHERE id=?", 21L)).thenReturn(Map.of("courseId", 9L));
    when(db.one("SELECT id FROM courses WHERE id=?", 9L)).thenReturn(Map.of("id", 9L));
    when(db.count("SELECT count(*) FROM quiz_attempts WHERE quiz_id=?", 41L)).thenReturn(3L);

    service.edit(41L, quiz("LESSON", 9L, 21L));

    verify(db).update(contains("max_attempts=?"), eq("Quiz"), eq("Description"), eq("LESSON"),
        eq(9L), eq(21L), eq(BigDecimal.valueOf(70)), eq(10), isNull(), eq(false), eq(41L));
  }

  private static ContentRequests.Quiz quiz(String type, Long course, Long lesson) {
    return new ContentRequests.Quiz("Quiz", "Description", type, course, lesson,
        BigDecimal.valueOf(70), 10, 2, false, "Bài kiểm tra", "Mô tả");
  }

  // Trường hợp: Học viên ID 3 bỏ dở hai lượt quiz IN_PROGRESS.
  // Mong đợi: Khóa học viên, đánh sai/0 điểm mọi đáp án và nộp hai lượt với 0%.
  @Test
  void leavingOpenAttemptsClosesThemAsZeroPercentAttempts() {
    when(db.rows("SELECT id FROM quiz_attempts WHERE user_id=? AND status='IN_PROGRESS' FOR UPDATE", 3L))
        .thenReturn(List.of(Map.of("id", 7L), Map.of("id", 8L)));

    var result = service.forfeitActiveAttempts(3L);

    assertThat(result).containsEntry("forfeitedCount", 2);
    verify(progress).lockUser(3L);
    for (long attempt : List.of(7L, 8L)) {
      verify(db).update("UPDATE quiz_answers SET is_correct=false,score=0 WHERE attempt_id=?", attempt);
      verify(db).update(
          eq("UPDATE quiz_attempts SET status='SUBMITTED',score=0,percentage=0,passed=false,submitted_at=?"
              + " WHERE id=? AND status='IN_PROGRESS'"),
          any(java.sql.Timestamp.class),
          eq(attempt));
    }
  }

  private static void assertValidation(Runnable action, String message) {
    assertThatThrownBy(action::run)
        .isInstanceOfSatisfying(ContentException.class, error -> {
          assertThat(error.code).isEqualTo("VALIDATION_ERROR");
          assertThat(error).hasMessageContaining(message);
        });
  }
}
