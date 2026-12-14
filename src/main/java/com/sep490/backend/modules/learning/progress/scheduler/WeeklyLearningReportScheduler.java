/**
 * Tác vụ định kỳ gửi báo cáo học tập hằng tuần qua email.
 */
package com.sep490.backend.modules.learning.progress.scheduler;

import com.sep490.backend.common.notification.EmailOutboxPort;
import com.sep490.backend.common.notification.NotificationEventCode;
import com.sep490.backend.common.notification.NotificationMessage;
import com.sep490.backend.common.notification.NotificationProperties;
import com.sep490.backend.common.notification.NotificationType;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Generates and enqueues opt-in weekly learning reports every Monday morning in email-only mode,
 * using strictly verified database records and skipping weeks with zero learning activity.
 */
@Component
@Slf4j
public class WeeklyLearningReportScheduler {

    private static final String PROGRESS_ROUTE = "/progress";
    private static final int MAX_BATCHES = 500;
    private static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH);
    private static final DateTimeFormatter FULL_DATE = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH);

    static final String ELIGIBLE_USERS_BATCH_SQL = """
            SELECT u.id AS user_id, u.email AS email, u.full_name AS full_name, COALESCE(u.streak_count, 0) AS streak_count
            FROM users u
            WHERE u.id > ?
              AND u.is_removed = false
              AND u.enabled = true
              AND UPPER(u.status) = 'ACTIVE'
              AND u.email_verified = true
              AND COALESCE(u.weekly_report_email_enabled, false) = true
              AND u.email IS NOT NULL
              AND TRIM(u.email) <> ''
            ORDER BY u.id ASC
            LIMIT ?
            """;

    /** Người dùng đủ điều kiện nhận báo cáo. */
    private record EligibleUser(long userId, String email, String fullName, long streakDays) {}

    /** Số liệu tuần. */
    record WeeklyStats(
            long lessonsCompleted,
            long coursesCompleted,
            long newWordsSaved,
            long vocabReviewTurns,
            long distinctWordsReviewed,
            long studySeconds,
            long xpEarned,
            long badgesUnlocked,
            long streakDays) {

        boolean hasAnyWeeklyActivity() {
            return lessonsCompleted > 0
                    || coursesCompleted > 0
                    || newWordsSaved > 0
                    || vocabReviewTurns > 0
                    || studySeconds > 0
                    || xpEarned > 0
                    || badgesUnlocked > 0;
        }
    }

    private final JdbcTemplate jdbc;
    private final EmailOutboxPort emailOutbox;
    private final NotificationProperties properties;
    private final Clock clock;

    @Autowired
    public WeeklyLearningReportScheduler(
            JdbcTemplate jdbc,
            EmailOutboxPort emailOutbox,
            NotificationProperties properties,
            Clock clock) {
        this.jdbc = jdbc;
        this.emailOutbox = emailOutbox;
        this.properties = properties;
        this.clock = clock == null ? Clock.systemUTC() : clock;
    }

    /** Gửi báo cáo. */
    @Scheduled(
            cron = "${app.notification.weekly-report-cron:0 0 8 * * MON}",
            zone = "${app.notification.weekly-report-zone:Asia/Ho_Chi_Minh}")
    public void dispatchWeeklyReports() {
        if (!properties.isWeeklyReportEnabled()
                || !properties.isEmailEnabled()
                || !properties.isEnabled()
                || emailOutbox == null) {
            return;
        }

        ZoneId zone = ZoneId.of(properties.getWeeklyReportZone());
        LocalDate today = LocalDate.ofInstant(clock.instant(), zone);
        LocalDate currentMonday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate weekStart = currentMonday.minusWeeks(1);
        LocalDate weekEndExclusive = currentMonday;

        Timestamp startTs = Timestamp.from(weekStart.atStartOfDay(zone).toInstant());
        Timestamp endTs = Timestamp.from(weekEndExclusive.atStartOfDay(zone).toInstant());
        Date startDate = Date.valueOf(weekStart);
        Date endDate = Date.valueOf(weekEndExclusive);
        String dateRangeLabel = formatDateRange(weekStart, weekEndExclusive.minusDays(1));

        int batchSize = Math.max(1, Math.min(1_000, properties.getWeeklyReportBatchSize()));
        long lastUserId = 0L;
        int enqueued = 0;

        for (int batchIndex = 0; batchIndex < MAX_BATCHES; batchIndex++) {
            List<EligibleUser> users = fetchEligibleBatch(lastUserId, batchSize);
            if (users.isEmpty()) {
                break;
            }
            Map<Long, WeeklyStats> statsByUser = collectBatchStats(users, startTs, endTs, startDate, endDate);
            for (EligibleUser user : users) {
                lastUserId = Math.max(lastUserId, user.userId());
                WeeklyStats stats = statsByUser.get(user.userId());
                if (stats == null || !stats.hasAnyWeeklyActivity()) {
                    continue;
                }
                if (enqueueReport(user, stats, weekStart, weekEndExclusive.minusDays(1), dateRangeLabel)) {
                    enqueued++;
                }
            }
            if (users.size() < batchSize) {
                break;
            }
        }

        log.info("Enqueued {} weekly learning report(s) for {}..{}",
                enqueued, weekStart, weekEndExclusive.minusDays(1));
    }

    private List<EligibleUser> fetchEligibleBatch(long afterUserId, int batchSize) {
        return jdbc.query(
                ELIGIBLE_USERS_BATCH_SQL,
                (rs, rowNum) -> new EligibleUser(
                        rs.getLong("user_id"),
                        rs.getString("email"),
                        rs.getString("full_name"),
                        rs.getLong("streak_count")),
                afterUserId,
                batchSize);
    }

    private Map<Long, WeeklyStats> collectBatchStats(
            List<EligibleUser> users,
            Timestamp startTs,
            Timestamp endTs,
            Date startDate,
            Date endDate) {
        List<Long> ids = users.stream().map(EligibleUser::userId).toList();
        String placeholders = String.join(",", Collections.nCopies(ids.size(), "?"));

        Map<Long, Long> lessons = queryGroupedCounts(
                "SELECT e.user_id, COUNT(*) AS val FROM lesson_progress lp "
                        + "JOIN enrollments e ON e.id = lp.enrollment_id "
                        + "WHERE e.user_id IN (" + placeholders + ") "
                        + "AND lp.status = 'COMPLETED' AND lp.completed_at >= ? AND lp.completed_at < ? "
                        + "GROUP BY e.user_id",
                ids,
                startTs,
                endTs);

        Map<Long, Long> courses = queryGroupedCounts(
                "SELECT user_id, COUNT(DISTINCT entity_id) AS val FROM learning_events "
                        + "WHERE user_id IN (" + placeholders + ") "
                        + "AND event_type = 'COURSE_COMPLETED' AND occurred_at >= ? AND occurred_at < ? "
                        + "GROUP BY user_id",
                ids,
                startTs,
                endTs);

        Map<Long, Long> newWords = queryGroupedCounts(
                "SELECT user_id, COUNT(*) AS val FROM vocabulary_entries "
                        + "WHERE user_id IN (" + placeholders + ") "
                        + "AND created_at >= ? AND created_at < ? GROUP BY user_id",
                ids,
                startTs,
                endTs);

        Map<Long, long[]> reviewPairs = queryVocabReviews(placeholders, ids, startTs, endTs);

        Map<Long, Long> studySeconds = queryGroupedCounts(
                "SELECT user_id, COALESCE(SUM(seconds), 0) AS val FROM study_time_daily "
                        + "WHERE user_id IN (" + placeholders + ") "
                        + "AND activity_date >= ? AND activity_date < ? GROUP BY user_id",
                ids,
                startDate,
                endDate);

        Map<Long, Long> xp = queryGroupedCounts(
                "SELECT user_id, COALESCE(SUM(amount), 0) AS val FROM xp_transactions "
                        + "WHERE user_id IN (" + placeholders + ") "
                        + "AND created_at >= ? AND created_at < ? GROUP BY user_id",
                ids,
                startTs,
                endTs);

        Map<Long, Long> badges = queryGroupedCounts(
                "SELECT user_id, COUNT(*) AS val FROM user_badges "
                        + "WHERE user_id IN (" + placeholders + ") "
                        + "AND unlocked_at >= ? AND unlocked_at < ? GROUP BY user_id",
                ids,
                startTs,
                endTs);

        Map<Long, WeeklyStats> out = new LinkedHashMap<>();
        for (EligibleUser user : users) {
            long id = user.userId();
            long[] reviews = reviewPairs.getOrDefault(id, new long[] {0L, 0L});
            out.put(id, new WeeklyStats(
                    lessons.getOrDefault(id, 0L),
                    courses.getOrDefault(id, 0L),
                    newWords.getOrDefault(id, 0L),
                    reviews[0],
                    reviews[1],
                    studySeconds.getOrDefault(id, 0L),
                    xp.getOrDefault(id, 0L),
                    badges.getOrDefault(id, 0L),
                    user.streakDays()));
        }
        return out;
    }

    private Map<Long, Long> queryGroupedCounts(String sql, List<Long> ids, Object startBound, Object endBound) {
        Object[] args = buildArgs(ids, startBound, endBound);
        Map<Long, Long> result = new HashMap<>();
        jdbc.query(sql, rs -> {
            result.put(rs.getLong(1), rs.getLong(2));
        }, args);
        return result;
    }

    private Map<Long, long[]> queryVocabReviews(
            String placeholders,
            List<Long> ids,
            Timestamp startTs,
            Timestamp endTs) {
        String sql = "SELECT e.user_id, COUNT(*) AS turns, COUNT(DISTINCT l.vocabulary_entry_id) AS distinct_words "
                + "FROM vocabulary_review_logs l "
                + "JOIN vocabulary_entries e ON e.id = l.vocabulary_entry_id "
                + "WHERE e.user_id IN (" + placeholders + ") "
                + "AND l.reviewed_at >= ? AND l.reviewed_at < ? GROUP BY e.user_id";
        Object[] args = buildArgs(ids, startTs, endTs);
        Map<Long, long[]> result = new HashMap<>();
        jdbc.query(sql, rs -> {
            result.put(rs.getLong("user_id"), new long[] {
                    rs.getLong("turns"),
                    rs.getLong("distinct_words")
            });
        }, args);
        return result;
    }

    private static Object[] buildArgs(List<Long> ids, Object startBound, Object endBound) {
        Object[] args = new Object[ids.size() + 2];
        for (int i = 0; i < ids.size(); i++) {
            args[i] = ids.get(i);
        }
        args[ids.size()] = startBound;
        args[ids.size() + 1] = endBound;
        return args;
    }

    private boolean enqueueReport(
            EligibleUser user,
            WeeklyStats stats,
            LocalDate weekStart,
            LocalDate weekEndInclusive,
            String dateRangeLabel) {
        long studyMinutes = stats.studySeconds() > 0L
                ? Math.max(1L, Math.round(stats.studySeconds() / 60.0))
                : 0L;

        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("weekStart", weekStart.toString());
        metadata.put("weekEnd", weekEndInclusive.toString());
        metadata.put("dateRangeLabel", dateRangeLabel);
        metadata.put("lessonsCompleted", stats.lessonsCompleted());
        metadata.put("coursesCompleted", stats.coursesCompleted());
        metadata.put("newWordsSaved", stats.newWordsSaved());
        metadata.put("vocabReviewTurns", stats.vocabReviewTurns());
        metadata.put("distinctWordsReviewed", stats.distinctWordsReviewed());
        metadata.put("studySeconds", stats.studySeconds());
        metadata.put("studyMinutes", studyMinutes);
        metadata.put("xpEarned", stats.xpEarned());
        metadata.put("badgesUnlocked", stats.badgesUnlocked());
        metadata.put("streakDays", stats.streakDays());

        NotificationMessage message = NotificationMessage.standard(
                        "Báo cáo học tập hàng tuần",
                        "Tổng kết hoạt động học tập từ " + dateRangeLabel,
                        NotificationType.ACHIEVEMENT,
                        PROGRESS_ROUTE)
                .withEnglish(
                        "Your weekly Vietnamese learning report",
                        "Verified learning progress for " + dateRangeLabel)
                .withEvent(NotificationEventCode.WEEKLY_LEARNING_REPORT)
                .withMetadata(metadata);

        String idempotencyKey = "WEEKLY_LEARNING_REPORT:" + user.userId() + ":" + weekStart;
        try {
            return emailOutbox.enqueue(user.userId(), user.email(), user.fullName(), message, idempotencyKey);
        } catch (DataIntegrityViolationException ex) {
            log.debug("Weekly learning report already enqueued for key {}", idempotencyKey);
            return false;
        }
    }

    static String formatDateRange(LocalDate start, LocalDate endInclusive) {
        if (start.getYear() == endInclusive.getYear()) {
            return SHORT_DATE.format(start) + " - " + FULL_DATE.format(endInclusive);
        }
        return FULL_DATE.format(start) + " - " + FULL_DATE.format(endInclusive);
    }
}
