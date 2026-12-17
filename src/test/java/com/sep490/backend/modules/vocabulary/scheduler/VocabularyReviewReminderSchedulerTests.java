package com.sep490.backend.modules.vocabulary.scheduler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.sep490.backend.common.notification.NotificationEventCode;
import com.sep490.backend.common.notification.NotificationMessage;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.common.notification.NotificationProperties;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

/**
 * Kiểm thử bộ lập lịch nhắc ôn tập từ vựng bằng JDBC và cổng thông báo giả lập.
 * Loại kiểm thử: Unit Test. Bao gồm điều kiện bật tính năng, phân lô,
 * múi giờ, nội dung thông báo và điều kiện lọc người học trong truy vấn.
 */
class VocabularyReviewReminderSchedulerTests {

    // Trường hợp: Tắt riêng nhắc từ vựng hoặc tắt toàn bộ thông báo.
    // Mong đợi: Không truy vấn database và không gửi thông báo trong cả hai trường hợp.
    @Test
    void skipsExecutionWhenFeatureOrGlobalNotificationsDisabled() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        NotificationPort notifications = mock(NotificationPort.class);
        NotificationProperties props = new NotificationProperties();
        props.setVocabularyReminderEnabled(false);

        new VocabularyReviewReminderScheduler(jdbc, notifications, props, Clock.systemUTC())
                .dispatchVocabularyReminders();

        verifyNoInteractions(jdbc, notifications);

        props.setVocabularyReminderEnabled(true);
        props.setEnabled(false);

        new VocabularyReviewReminderScheduler(jdbc, notifications, props, Clock.systemUTC())
                .dispatchVocabularyReminders();

        verifyNoInteractions(jdbc, notifications);
    }

    // Trường hợp: Ba học viên cần nhắc được đọc theo lô 2 người tại thời điểm sát nửa đêm UTC.
    // Mong đợi: Phân trang theo ID, khóa sự kiện dùng ngày 09/12 tại Việt Nam và nội dung
    // phân biệt một/nhiều từ, kèm đúng số từ cần ôn, tổng số từ và số từ đã thuộc.
    @Test
    void paginatesByKeysetAcrossBatchesAndRespectsZoneAndPluralization() throws Exception {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        NotificationPort notifications = mock(NotificationPort.class);
        NotificationProperties props = new NotificationProperties();
        props.setVocabularyReminderBatchSize(2);
        props.setVocabularyReminderZone("Asia/Ho_Chi_Minh");
        // 2026-12-08T17:30:00Z = 2026-12-09T00:30:00+07:00
        Clock clock = Clock.fixed(Instant.parse("2026-12-08T17:30:00Z"), ZoneOffset.UTC);

        List<Long> seenAfterIds = new ArrayList<>();
        when(jdbc.query(
                anyString(),
                any(RowMapper.class),
                any(Timestamp.class),
                eq(3),
                any(Long.class),
                any(Timestamp.class),
                eq(1),
                eq(2)))
                .thenAnswer(inv -> {
                    @SuppressWarnings("unchecked")
                    RowMapper<Object> mapper = inv.getArgument(1);
                    long afterUserId = inv.getArgument(4);
                    seenAfterIds.add(afterUserId);
                    if (afterUserId == 0L) {
                        return List.of(
                                mapper.mapRow(mockRow(2L, 1L, 4L, 1L), 0),
                                mapper.mapRow(mockRow(5L, 6L, 10L, 4L), 1));
                    }
                    if (afterUserId == 5L) {
                        return List.of(mapper.mapRow(mockRow(9L, 3L, 8L, 2L), 0));
                    }
                    return List.of();
                });

        when(notifications.sendOnce(any(Long.class), any(NotificationMessage.class), anyString()))
                .thenReturn(true);

        new VocabularyReviewReminderScheduler(jdbc, notifications, props, clock)
                .dispatchVocabularyReminders();

        assertThat(seenAfterIds).containsExactly(0L, 5L);

        ArgumentCaptor<Long> userIds = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<NotificationMessage> messages = ArgumentCaptor.forClass(NotificationMessage.class);
        ArgumentCaptor<String> eventKeys = ArgumentCaptor.forClass(String.class);
        verify(notifications, times(3)).sendOnce(userIds.capture(), messages.capture(), eventKeys.capture());

        assertThat(userIds.getAllValues()).containsExactly(2L, 5L, 9L);
        assertThat(eventKeys.getAllValues()).containsExactly(
                "VOCABULARY_REVIEW_REMINDER:2:2026-12-09",
                "VOCABULARY_REVIEW_REMINDER:5:2026-12-09",
                "VOCABULARY_REVIEW_REMINDER:9:2026-12-09");

        NotificationMessage singleWord = messages.getAllValues().get(0);
        assertThat(singleWord.eventCode()).isEqualTo(NotificationEventCode.VOCABULARY_REVIEW_REMINDER);
        assertThat(singleWord.linkUrl()).isEqualTo("/vocabulary/review");
        assertThat(singleWord.messageEn()).contains("1 word ready");
        assertThat(singleWord.metadata()).containsEntry("dueWords", 1L)
                .containsEntry("totalWords", 4L)
                .containsEntry("masteredWords", 1L);

        NotificationMessage multiWords = messages.getAllValues().get(1);
        assertThat(multiWords.messageEn()).contains("6 words ready");
        assertThat(multiWords.metadata()).containsEntry("dueWords", 6L)
                .containsEntry("totalWords", 10L)
                .containsEntry("masteredWords", 4L);
    }

    // Trường hợp: Truy vấn không tìm thấy học viên có từ vựng đến hạn.
    // Mong đợi: Không gửi thông báo nào.
    @Test
    void doesNotDispatchWhenNoUsersHaveDueVocabulary() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        NotificationPort notifications = mock(NotificationPort.class);
        NotificationProperties props = new NotificationProperties();

        when(jdbc.query(anyString(), any(RowMapper.class), any(), any(), any(), any(), any(), any()))
                .thenReturn(List.of());

        new VocabularyReviewReminderScheduler(jdbc, notifications, props, Clock.systemUTC())
                .dispatchVocabularyReminders();

        verifyNoInteractions(notifications);
    }

    // Trường hợp: Kiểm tra cấu trúc SQL chọn học viên cần nhắc ôn.
    // Mong đợi: SQL xét trạng thái ôn, quyền nhận thông báo và tài khoản hợp lệ,
    // sắp theo ID, không yêu cầu học viên đã ghi danh khóa học.
    @Test
    void batchQueryMatchesMasteryDueLogicWithoutRequiringEnrollments() {
        String sql = VocabularyReviewReminderScheduler.DUE_VOCABULARY_BATCH_SQL;
        assertThat(sql)
                .contains("JOIN vocabulary_entries e ON e.user_id = u.id")
                .contains("LEFT JOIN vocabulary_review_states s ON s.vocabulary_entry_id = e.id")
                .contains("s.vocabulary_entry_id IS NULL OR s.next_review_at <= ?")
                .contains("s.repetition_count >= ?")
                .contains("UPPER(u.role) = 'LEARNER'")
                .contains("u.email_verified = true")
                .contains("u.is_removed = false")
                .contains("u.enabled = true")
                .contains("UPPER(u.status) = 'ACTIVE'")
                .contains("vocabulary_reminder_email_enabled")
                .contains("ORDER BY u.id ASC")
                .doesNotContainIgnoringCase("enrollments");
    }

    private static ResultSet mockRow(long userId, long dueWords, long totalWords, long masteredWords)
            throws Exception {
        ResultSet rs = mock(ResultSet.class);
        when(rs.getLong("user_id")).thenReturn(userId);
        when(rs.getLong("due_words")).thenReturn(dueWords);
        when(rs.getLong("total_words")).thenReturn(totalWords);
        when(rs.getLong("mastered_words")).thenReturn(masteredWords);
        return rs;
    }
}
