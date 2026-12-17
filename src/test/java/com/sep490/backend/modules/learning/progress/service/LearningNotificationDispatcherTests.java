package com.sep490.backend.modules.learning.progress.service;
import com.sep490.backend.modules.learning.progress.event.LearningEventCreated;

import static org.mockito.Mockito.*;

import com.sep490.backend.common.notification.NotificationProperties;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Kiểm thử bộ phân phối sự kiện học tập chờ thông báo.
 * Loại kiểm thử: Unit Test với ContentStore và processor giả lập.
 * Bao gồm tắt tính năng, giới hạn lô và lỗi xử lý tạm thời.
 */
class LearningNotificationDispatcherTests {
  private ContentStore db;
  private LearningNotificationProcessor processor;
  private NotificationProperties properties;
  private LearningNotificationDispatcher dispatcher;

  @BeforeEach
  void setUp() {
    db = mock(ContentStore.class);
    processor = mock(LearningNotificationProcessor.class);
    properties = new NotificationProperties();
    dispatcher = new LearningNotificationDispatcher(db, processor, properties);
  }

  // Trường hợp: Tắt toàn bộ thông báo rồi chạy phân phối.
  // Mong đợi: Không truy vấn database hoặc gọi processor.
  @Test
  void disabledNotificationsSkipPendingQuery() {
    properties.setEnabled(false);
    dispatcher.dispatchPending();
    verifyNoInteractions(db, processor);
  }

  // Trường hợp: Cấu hình lô 1.000 nhưng nguồn có hai sự kiện chờ.
  // Mong đợi: Truy vấn giới hạn 500 và xử lý cả hai khóa sự kiện.
  @Test
  void dispatchesEveryPendingEventUsingBoundedBatchSize() {
    properties.setLearningEventBatchSize(1000);
    when(db.rows(anyString(), eq(500)))
        .thenReturn(new ArrayList<>(List.of(
            Map.of("eventKey", "LESSON_COMPLETED:3:21"),
            Map.of("eventKey", "COURSE_COMPLETED:3:9"))));

    dispatcher.dispatchPending();

    verify(processor).process("LESSON_COMPLETED:3:21");
    verify(processor).process("COURSE_COMPLETED:3:9");
  }

  // Trường hợp: Processor ném lỗi tạm khi nhận sự kiện EVENT-1.
  // Mong đợi: Listener vẫn đã gọi process cho khóa đó (không làm test ném lỗi).
  @Test
  void eventListenerAndRetryContinueWhenProcessorFails() {
    doThrow(new RuntimeException("temporary")).when(processor).process("EVENT-1");
    dispatcher.onLearningEventCreated(new LearningEventCreated("EVENT-1"));
    verify(processor).process("EVENT-1");
  }
}
