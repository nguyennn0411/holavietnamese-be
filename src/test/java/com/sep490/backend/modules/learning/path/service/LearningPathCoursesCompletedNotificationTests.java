package com.sep490.backend.modules.learning.path.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sep490.backend.common.notification.NotificationEventCode;
import com.sep490.backend.common.notification.NotificationMessage;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.modules.learning.quiz.service.QuestionScoring;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/**
 * Kiểm thử thông báo khi học viên học xong mọi khóa trong lộ trình đã áp dụng.
 * Loại kiểm thử: Unit Test với ContentStore/lộ trình/cổng thông báo giả lập.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class LearningPathCoursesCompletedNotificationTests {

  @Mock private ContentStore db;
  @Mock private LearningPathService paths;
  @Mock private QuestionScoring scoring;
  @Mock private NotificationPort notifications;

  private LearningPathAssessmentService service;

  @BeforeEach
  void setUp() {
    service = new LearningPathAssessmentService(db, paths, scoring, notifications);
  }

  // Trường hợp: Học viên 7 có lộ trình 1 khóa (ID 3), đã xong mọi bài và bài kiểm tra cuối khóa.
  // Mong đợi: Gửi một lần thông báo, khóa chống trùng theo phiên bản lộ trình.
  @Test
  void finishingEveryPathCourseSendsOneNotificationPerPathRevision() {
    when(db.count(contains("FROM learning_path_courses WHERE user_id=?"), eq(7L))).thenReturn(1L);
    when(paths.me(7L)).thenReturn(Map.of(
        "preferences", Map.of("pathRevision", 5L),
        "activePath", List.of(Map.of("id", 3L))));
    when(db.count(contains("FROM enrollments e"), eq(7L), eq(3L))).thenReturn(1L);
    when(db.count(contains("FROM courses c"), eq(3L), eq(7L), eq(7L))).thenReturn(1L);

    service.notifyIfAllPathCoursesCompleted(7L);

    ArgumentCaptor<NotificationMessage> captor = ArgumentCaptor.forClass(NotificationMessage.class);
    verify(notifications).sendOnce(eq(7L), captor.capture(), eq("LEARNING_PATH_COURSES_COMPLETED:7:5"));
    assertThat(captor.getValue().title()).contains("hoàn thành tất cả khóa học");
    assertThat(captor.getValue().linkUrl()).isEqualTo("/learning-path");
    assertThat(captor.getValue().eventCode()).isEqualTo(NotificationEventCode.LEARNING_PATH_COURSES_COMPLETED);
  }

  // Trường hợp: Khóa 3 trong lộ trình vẫn còn bài chưa học xong.
  // Mong đợi: Không gửi thông báo.
  @Test
  void unfinishedPathCourseSendsNothing() {
    when(db.count(contains("FROM learning_path_courses WHERE user_id=?"), eq(7L))).thenReturn(1L);
    when(paths.me(7L)).thenReturn(Map.of(
        "preferences", Map.of("pathRevision", 5L),
        "activePath", List.of(Map.of("id", 3L))));

    service.notifyIfAllPathCoursesCompleted(7L);

    verify(notifications, never()).sendOnce(any(), any(), any());
  }

  // Trường hợp: Học viên chưa áp dụng lộ trình nào, hoặc đọc lộ trình bị lỗi.
  // Mong đợi: Không gửi thông báo và không ném lỗi ra ngoài.
  @Test
  void noPathOrFailingLookupSendsNothingAndNeverThrows() {
    service.notifyIfAllPathCoursesCompleted(8L);
    verify(paths, never()).me(anyLong());

    when(db.count(contains("FROM learning_path_courses WHERE user_id=?"), eq(9L))).thenReturn(2L);
    when(paths.me(9L)).thenThrow(new IllegalStateException("db down"));
    service.notifyIfAllPathCoursesCompleted(9L);

    verify(notifications, never()).sendOnce(any(), any(), any());
  }
}
