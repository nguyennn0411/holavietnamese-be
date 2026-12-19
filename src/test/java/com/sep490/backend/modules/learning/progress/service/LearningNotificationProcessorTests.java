package com.sep490.backend.modules.learning.progress.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sep490.backend.common.notification.NotificationMessage;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.common.notification.NotificationProperties;
import com.sep490.backend.common.notification.NotificationType;
import com.sep490.backend.modules.auth.repository.UserRepository;
import com.sep490.backend.modules.learning.path.service.LearningPathAssessmentService;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Kiểm thử xử lý sự kiện học tập thành thông báo cho học viên.
 * Loại kiểm thử: Unit Test với ContentStore/cổng thông báo giả lập.
 * Bao gồm hoàn thành khóa/bài, loại sự kiện lạ và quiz đạt/tuyệt đối.
 */
@ExtendWith(MockitoExtension.class)
class LearningNotificationProcessorTests {

    @Mock
    private ContentStore db;

    @Mock
    private NotificationPort notifications;

    @Mock
    private AchievementService achievementService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private LearningPathAssessmentService learningPathAssessments;

    private LearningNotificationProcessor processor;

    @BeforeEach
    void setUp() {
        NotificationProperties props = new NotificationProperties();
        props.setEnabled(true);
        processor = new LearningNotificationProcessor(
                db,
                notifications,
                props,
                Clock.fixed(Instant.parse("2026-10-24T00:00:00Z"), ZoneOffset.UTC),
                achievementService,
                userRepository,
                learningPathAssessments);
    }

    // Trường hợp: Xử lý sự kiện học viên ID 7 hoàn thành khóa ID 3.
    // Mong đợi: Gửi sendOnce với link khóa và đánh dấu sự kiện đã giao.
    @Test
    void courseCompletionCreatesOneIdempotentAchievementNotification() {
        String eventKey = "COURSE_COMPLETED:7:3";
        when(db.rows(contains("FROM learning_events"), eq(eventKey)))
                .thenReturn(List.of(event(eventKey, "COURSE_COMPLETED", 7L, 3L)));
        when(db.rows(contains("FROM courses"), eq(3L)))
                .thenReturn(List.of(Map.of("title", "Tiếng Việt Du Lịch")));

        processor.process(eventKey);

        ArgumentCaptor<NotificationMessage> captor = ArgumentCaptor.forClass(NotificationMessage.class);
        verify(notifications).sendOnce(eq(7L), captor.capture(), eq(eventKey));
        assertThat(captor.getValue().title()).contains("hoàn thành khóa học");
        assertThat(captor.getValue().linkUrl()).isEqualTo("/learn/3");
        verify(db).update(contains("UPDATE learning_events SET delivered_at=?"), any(Timestamp.class), eq(eventKey));
        verify(learningPathAssessments).notifyIfAllPathCoursesCompleted(7L);
    }

    // Trường hợp: Sự kiện học tập có loại UNKNOWN.
    // Mong đợi: Không gửi thông báo hoặc ghi thời điểm delivered_at.
    @Test
    void unsupportedEventIsIgnoredWithoutDeliveredTimestamp() {
        String eventKey = "UNKNOWN:1:1";
        when(db.rows(contains("FROM learning_events"), eq(eventKey)))
                .thenReturn(List.of(event(eventKey, "UNKNOWN", 1L, 1L)));

        processor.process(eventKey);

        verify(notifications, never()).sendOnce(any(), any(), any());
        verify(db, never()).update(contains("UPDATE learning_events SET delivered_at=?"), any(), any());
    }

    // Trường hợp: Xử lý hoàn thành bài sau khi khóa chứa bài đã hoàn tất.
    // Mong đợi: Bỏ thông báo bài riêng nhưng vẫn đánh dấu sự kiện đã xử lý.
    @Test
    void lessonCompletionSkippedIfCourseAlreadyCompleted() {
        String eventKey = "LESSON_COMPLETED:4:12";
        when(db.rows(contains("FROM learning_events"), eq(eventKey)))
                .thenReturn(List.of(event(eventKey, "LESSON_COMPLETED", 4L, 12L)));
        when(db.rows(contains("FROM lessons"), eq(12L)))
                .thenReturn(List.of(Map.of("title", "Bài 1", "courseId", 99L)));
        when(db.count(contains("FROM learning_events WHERE event_type=? AND user_id=? AND entity_id=?"),
                eq("COURSE_COMPLETED"), eq(4L), eq(99L)))
                .thenReturn(1L);

        processor.process(eventKey);

        verify(notifications, never()).sendOnce(any(), any(), any());
        verify(db).update(contains("UPDATE learning_events SET delivered_at=?"), any(Timestamp.class), eq(eventKey));
    }

    // Trường hợp: Lần đậu quiz đầu tiên cũng đạt điểm tuyệt đối.
    // Mong đợi: Hai lần gọi gửi cùng khóa PERFECT_SCORE để chống tin trùng,
    // nội dung thông báo là thành tích tuyệt đối.
    @Test
    void firstPassingAttemptWithPerfectScoreSharesOneNotificationKey() {
        String passedKey = "QUIZ_PASSED:5:21";
        String perfectKey = "QUIZ_PERFECT_SCORE:5:21";
        when(db.rows(contains("FROM learning_events"), eq(passedKey)))
                .thenReturn(List.of(event(passedKey, "QUIZ_PASSED", 5L, 21L)));
        when(db.rows(contains("FROM learning_events"), eq(perfectKey)))
                .thenReturn(List.of(event(perfectKey, "QUIZ_PERFECT_SCORE", 5L, 21L)));
        when(db.rows(contains("FROM quizzes"), eq(21L)))
                .thenReturn(List.of(Map.of(
                        "title", "Kiểm tra cuối bài",
                        "courseId", 8L,
                        "lessonId", 13L)));
        when(db.count(
                contains("FROM learning_events WHERE event_type=? AND user_id=? AND entity_id=?"),
                eq("COURSE_COMPLETED"), eq(5L), eq(8L)))
                .thenReturn(0L);
        when(db.count(
                contains("FROM learning_events WHERE event_type=? AND user_id=? AND entity_id=?"),
                eq("LESSON_COMPLETED"), eq(5L), eq(13L)))
                .thenReturn(0L);
        when(db.count(
                contains("FROM learning_events WHERE event_type=? AND user_id=? AND entity_id=?"),
                eq("QUIZ_PERFECT_SCORE"), eq(5L), eq(21L)))
                .thenReturn(1L);

        processor.process(passedKey);
        processor.process(perfectKey);

        ArgumentCaptor<NotificationMessage> messages =
                ArgumentCaptor.forClass(NotificationMessage.class);
        verify(notifications, org.mockito.Mockito.times(2))
                .sendOnce(eq(5L), messages.capture(), eq(perfectKey));
        assertThat(messages.getAllValues())
                .allSatisfy(message -> {
                    assertThat(message.title()).contains("tuyệt đối");
                    assertThat(message.type()).isEqualTo(NotificationType.ACHIEVEMENT);
                });
    }

    // Trường hợp: Đã đậu quiz rồi lần làm lại mới đạt điểm tuyệt đối.
    // Mong đợi: Gửi hai sự kiện với hai khóa PASSED và PERFECT_SCORE riêng.
    @Test
    void perfectScoreOnRetryUsesASecondNotificationKey() {
        String passedKey = "QUIZ_PASSED:6:22";
        String perfectKey = "QUIZ_PERFECT_SCORE:6:22";
        when(db.rows(contains("FROM learning_events"), eq(passedKey)))
                .thenReturn(List.of(event(passedKey, "QUIZ_PASSED", 6L, 22L)));
        when(db.rows(contains("FROM learning_events"), eq(perfectKey)))
                .thenReturn(List.of(event(perfectKey, "QUIZ_PERFECT_SCORE", 6L, 22L)));
        when(db.rows(contains("FROM quizzes"), eq(22L)))
                .thenReturn(List.of(Map.of(
                        "title", "Kiểm tra luyện tập",
                        "courseId", 9L,
                        "lessonId", 14L)));
        when(db.count(
                contains("FROM learning_events WHERE event_type=? AND user_id=? AND entity_id=?"),
                eq("COURSE_COMPLETED"), eq(6L), eq(9L)))
                .thenReturn(0L);
        when(db.count(
                contains("FROM learning_events WHERE event_type=? AND user_id=? AND entity_id=?"),
                eq("LESSON_COMPLETED"), eq(6L), eq(14L)))
                .thenReturn(0L);
        when(db.count(
                contains("FROM learning_events WHERE event_type=? AND user_id=? AND entity_id=?"),
                eq("QUIZ_PERFECT_SCORE"), eq(6L), eq(22L)))
                .thenReturn(0L);

        processor.process(passedKey);
        processor.process(perfectKey);

        ArgumentCaptor<String> keys = ArgumentCaptor.forClass(String.class);
        verify(notifications, org.mockito.Mockito.times(2))
                .sendOnce(eq(6L), any(NotificationMessage.class), keys.capture());
        assertThat(keys.getAllValues()).containsExactly(passedKey, perfectKey);
    }

    private static Map<String, Object> event(String eventKey, String type, long userId, long entityId) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("eventKey", eventKey);
        row.put("eventType", type);
        row.put("userId", userId);
        row.put("entityId", entityId);
        return row;
    }
}
