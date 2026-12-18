package com.sep490.backend.modules.learning.progress.scheduler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sep490.backend.common.notification.NotificationMessage;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.common.notification.NotificationProperties;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Kiểm thử lịch nhắc học hằng ngày cho ghi danh ít hoạt động.
 * Loại kiểm thử: Unit Test với ContentStore và cổng thông báo giả lập.
 * Bao gồm khóa chống gửi trùng, tên khóa và đường dẫn học tiếp.
 */
@ExtendWith(MockitoExtension.class)
class LearningReminderSchedulerTests {

    @Mock ContentStore db;
    @Mock NotificationPort notifications;

    // Trường hợp: Học viên ID 7 có khóa ID 12 cần nhắc vào ngày 03/11/2026.
    // Mong đợi: Gọi sendOnce với khóa theo ngày, link /learn/12 và tên khóa trong tin.
    @Test
    void createsOneDailyReminderForAnInactiveEnrollment() {
        NotificationProperties properties = new NotificationProperties();
        Clock clock = Clock.fixed(Instant.parse("2026-11-03T12:00:00Z"), ZoneOffset.UTC);
        LearningReminderScheduler scheduler = new LearningReminderScheduler(
                db, notifications, properties, clock);
        when(db.rows(any(String.class), any(), any()))
                .thenReturn(List.of(Map.of("userId", 7L, "courseId", 12L, "courseTitle", "Vietnamese A1")));
        when(notifications.sendOnce(eq(7L), any(NotificationMessage.class), eq("LEARNING_REMINDER:7:2026-11-03")))
                .thenReturn(true);

        scheduler.dispatchDailyReminders();

        ArgumentCaptor<NotificationMessage> message = ArgumentCaptor.forClass(NotificationMessage.class);
        verify(notifications).sendOnce(eq(7L), message.capture(), eq("LEARNING_REMINDER:7:2026-11-03"));
        assertThat(message.getValue().linkUrl()).isEqualTo("/learn/12");
        assertThat(message.getValue().message()).contains("Vietnamese A1");
    }
}
