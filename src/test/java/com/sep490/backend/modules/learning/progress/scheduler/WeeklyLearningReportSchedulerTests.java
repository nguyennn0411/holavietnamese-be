package com.sep490.backend.modules.learning.progress.scheduler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.sep490.backend.common.notification.EmailOutboxPort;
import com.sep490.backend.common.notification.NotificationEventCode;
import com.sep490.backend.common.notification.NotificationMessage;
import com.sep490.backend.common.notification.NotificationProperties;
import java.sql.ResultSet;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.jdbc.core.RowMapper;

/**
 * Kiểm thử lập và gửi báo cáo học tập hằng tuần bằng mock JDBC và hộp thư.
 * Loại kiểm thử: Unit Test; bao gồm điều kiện bật tính năng, thống kê và xử lý lỗi từng người dùng.
 */
class WeeklyLearningReportSchedulerTests {

    // Trường hợp: Tính năng báo cáo tuần giữ cấu hình tắt mặc định.
    // Mong đợi: Không truy vấn dữ liệu hoặc gửi thông báo.
    @Test
    void doesNothingByDefaultWhenWeeklyReportFeatureIsDisabled() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        EmailOutboxPort outbox = mock(EmailOutboxPort.class);
        NotificationProperties props = new NotificationProperties();

        assertThat(props.isWeeklyReportEnabled()).isFalse();

        new WeeklyLearningReportScheduler(jdbc, outbox, props, Clock.systemUTC())
                .dispatchWeeklyReports();

        verifyNoInteractions(jdbc, outbox);
    }

    // Trường hợp: Khoảng báo cáo đi qua ranh giới tháng và năm.
    // Mong đợi: Nhãn ngày thể hiện đúng tháng và năm tương ứng.
    @Test
    void formatsMonthAndYearBoundariesAccurately() {
        assertThat(WeeklyLearningReportScheduler.formatDateRange(
                LocalDate.of(2026, 12, 28), LocalDate.of(2027, 1, 3)))
                .isEqualTo("Dec 28, 2026 - Jan 3, 2027");
        assertThat(WeeklyLearningReportScheduler.formatDateRange(
                LocalDate.of(2026, 2, 23), LocalDate.of(2026, 3, 1)))
                .isEqualTo("Feb 23 - Mar 1, 2026");
    }

    // Trường hợp: Duyệt từng lô qua đầu năm, có người học hoạt động và người không hoạt động.
    // Mong đợi: Chỉ gửi một báo cáo với thống kê, đường dẫn và khóa chống gửi trùng chính xác.
    @Test
    void enqueuesActiveUsersAcrossYearBoundaryAndSkipsZeroActivityWeeks() throws Exception {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        EmailOutboxPort outbox = mock(EmailOutboxPort.class);
        NotificationProperties props = new NotificationProperties();
        props.setWeeklyReportEnabled(true);
        props.setWeeklyReportBatchSize(1);
        props.setWeeklyReportZone("Asia/Ho_Chi_Minh");
        // 2027-01-04T01:00:00Z = Monday 2027-01-04 08:00+07:00
        Clock clock = Clock.fixed(Instant.parse("2027-01-04T01:00:00Z"), ZoneOffset.UTC);

        List<Long> keysetCursors = new ArrayList<>();
        when(jdbc.query(anyString(), any(RowMapper.class), any(Long.class), eq(1)))
                .thenAnswer(inv -> {
                    @SuppressWarnings("unchecked")
                    RowMapper<Object> mapper = inv.getArgument(1);
                    long afterId = inv.getArgument(2);
                    keysetCursors.add(afterId);
                    if (afterId == 0L) {
                        return List.of(mapper.mapRow(mockUserRow(5L, "active@example.com", "Minh", 4L), 0));
                    }
                    if (afterId == 5L) {
                        return List.of(mapper.mapRow(mockUserRow(9L, "idle@example.com", "Idle User", 3L), 0));
                    }
                    return List.of();
                });

        doAnswer(inv -> {
                    String sql = inv.getArgument(0);
                    RowCallbackHandler handler = inv.getArgument(1);
                    Long userId = inv.getArgument(2);
                    if (userId != null && userId == 5L) {
                        ResultSet rs = mock(ResultSet.class);
                        if (sql.contains("lesson_progress")) {
                            stubGroupedLong(rs, 5L, 3L);
                            handler.processRow(rs);
                        } else if (sql.contains("learning_events")) {
                            stubGroupedLong(rs, 5L, 1L);
                            handler.processRow(rs);
                        } else if (sql.contains("vocabulary_entries") && !sql.contains("vocabulary_review_logs")) {
                            stubGroupedLong(rs, 5L, 12L);
                            handler.processRow(rs);
                        } else if (sql.contains("vocabulary_review_logs")) {
                            when(rs.getLong("user_id")).thenReturn(5L);
                            when(rs.getLong("turns")).thenReturn(18L);
                            when(rs.getLong("distinct_words")).thenReturn(11L);
                            handler.processRow(rs);
                        } else if (sql.contains("study_time_daily")) {
                            stubGroupedLong(rs, 5L, 4_500L);
                            handler.processRow(rs);
                        } else if (sql.contains("xp_transactions")) {
                            stubGroupedLong(rs, 5L, 260L);
                            handler.processRow(rs);
                        } else if (sql.contains("user_badges")) {
                            stubGroupedLong(rs, 5L, 2L);
                            handler.processRow(rs);
                        }
                    }
                    return null;
                })
                .when(jdbc)
                .query(anyString(), any(RowCallbackHandler.class), any(Object[].class));

        when(outbox.enqueue(eq(5L), eq("active@example.com"), eq("Minh"), any(NotificationMessage.class), anyString()))
                .thenReturn(true);

        new WeeklyLearningReportScheduler(jdbc, outbox, props, clock).dispatchWeeklyReports();

        assertThat(keysetCursors).containsExactly(0L, 5L, 9L);

        ArgumentCaptor<NotificationMessage> messageCaptor = ArgumentCaptor.forClass(NotificationMessage.class);
        verify(outbox, times(1)).enqueue(
                eq(5L),
                eq("active@example.com"),
                eq("Minh"),
                messageCaptor.capture(),
                eq("WEEKLY_LEARNING_REPORT:5:2026-12-28"));

        NotificationMessage report = messageCaptor.getValue();
        assertThat(report.eventCode()).isEqualTo(NotificationEventCode.WEEKLY_LEARNING_REPORT);
        assertThat(report.linkUrl()).isEqualTo("/progress");
        assertThat(report.metadata())
                .containsEntry("weekStart", "2026-12-28")
                .containsEntry("weekEnd", "2027-01-03")
                .containsEntry("dateRangeLabel", "Dec 28, 2026 - Jan 3, 2027")
                .containsEntry("lessonsCompleted", 3L)
                .containsEntry("coursesCompleted", 1L)
                .containsEntry("newWordsSaved", 12L)
                .containsEntry("vocabReviewTurns", 18L)
                .containsEntry("distinctWordsReviewed", 11L)
                .containsEntry("studySeconds", 4_500L)
                .containsEntry("studyMinutes", 75L)
                .containsEntry("xpEarned", 260L)
                .containsEntry("badgesUnlocked", 2L)
                .containsEntry("streakDays", 4L);
    }

    // Trường hợp: Một người dùng gặp lỗi trùng khóa thông báo trong cùng lô.
    // Mong đợi: Vẫn gửi báo cáo cho người dùng tiếp theo.
    @Test
    void continuesBatchWhenSingleUserHitsDuplicateConstraintRace() throws Exception {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        EmailOutboxPort outbox = mock(EmailOutboxPort.class);
        NotificationProperties props = new NotificationProperties();
        props.setWeeklyReportEnabled(true);
        props.setWeeklyReportBatchSize(10);
        Clock clock = Clock.fixed(Instant.parse("2026-12-07T01:00:00Z"), ZoneOffset.UTC);

        when(jdbc.query(anyString(), any(RowMapper.class), eq(0L), eq(10)))
                .thenAnswer(inv -> {
                    @SuppressWarnings("unchecked")
                    RowMapper<Object> mapper = inv.getArgument(1);
                    return List.of(
                            mapper.mapRow(mockUserRow(1L, "u1@example.com", "User 1", 2L), 0),
                            mapper.mapRow(mockUserRow(2L, "u2@example.com", "User 2", 5L), 1));
                });

        doAnswer(inv -> {
            String sql = inv.getArgument(0);
            if (sql.contains("xp_transactions")) {
                RowCallbackHandler handler = inv.getArgument(1);
                ResultSet rs1 = mock(ResultSet.class);
                stubGroupedLong(rs1, 1L, 50L);
                handler.processRow(rs1);
                ResultSet rs2 = mock(ResultSet.class);
                stubGroupedLong(rs2, 2L, 80L);
                handler.processRow(rs2);
            }
            return null;
        }).when(jdbc).query(anyString(), any(RowCallbackHandler.class), any(Object[].class));

        when(outbox.enqueue(eq(1L), anyString(), anyString(), any(), anyString()))
                .thenThrow(new DataIntegrityViolationException("Duplicate idempotency_key"));
        when(outbox.enqueue(eq(2L), anyString(), anyString(), any(), anyString()))
                .thenReturn(true);

        new WeeklyLearningReportScheduler(jdbc, outbox, props, clock).dispatchWeeklyReports();

        verify(outbox, times(1)).enqueue(eq(2L), eq("u2@example.com"), eq("User 2"),
                any(NotificationMessage.class), eq("WEEKLY_LEARNING_REPORT:2:2026-11-30"));
    }

    // Trường hợp: Kiểm tra truy vấn chọn người nhận báo cáo tuần.
    // Mong đợi: Chỉ xét tài khoản hoạt động, đã xác minh email, bật nhận báo cáo và sắp theo ID.
    @Test
    void eligibleUsersQueryRequiresOptInVerifiedActiveAccount() {
        assertThat(WeeklyLearningReportScheduler.ELIGIBLE_USERS_BATCH_SQL)
                .contains("u.is_removed = false")
                .contains("u.enabled = true")
                .contains("UPPER(u.status) = 'ACTIVE'")
                .contains("u.email_verified = true")
                .contains("weekly_report_email_enabled")
                .contains("ORDER BY u.id ASC");
    }

    private static ResultSet mockUserRow(long userId, String email, String fullName, long streakDays)
            throws Exception {
        ResultSet rs = mock(ResultSet.class);
        when(rs.getLong("user_id")).thenReturn(userId);
        when(rs.getString("email")).thenReturn(email);
        when(rs.getString("full_name")).thenReturn(fullName);
        when(rs.getLong("streak_count")).thenReturn(streakDays);
        return rs;
    }

    private static void stubGroupedLong(ResultSet rs, long userId, long value) throws Exception {
        when(rs.getLong(1)).thenReturn(userId);
        when(rs.getLong(2)).thenReturn(value);
    }
}
