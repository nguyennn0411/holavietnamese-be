/**
 * Tác vụ định kỳ gửi thông báo nhắc ôn từ vựng đến hạn.
 */
package com.sep490.backend.modules.vocabulary.scheduler;

import com.sep490.backend.common.notification.NotificationEventCode;
import com.sep490.backend.common.notification.NotificationMessage;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.common.notification.NotificationProperties;
import com.sep490.backend.common.notification.NotificationType;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Dispatches daily spaced-repetition vocabulary review reminders independently of course enrollments.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class VocabularyReviewReminderScheduler {

    static final int MASTERED_REPETITIONS = 3;
    private static final String REVIEW_ROUTE = "/vocabulary/review";
    private static final int MAX_BATCHES = 500;

    static final String DUE_VOCABULARY_BATCH_SQL = """
            SELECT
                u.id AS user_id,
                SUM(CASE WHEN s.vocabulary_entry_id IS NULL OR s.next_review_at <= ? THEN 1 ELSE 0 END) AS due_words,
                COUNT(e.id) AS total_words,
                SUM(CASE WHEN s.vocabulary_entry_id IS NOT NULL AND s.repetition_count >= ? THEN 1 ELSE 0 END) AS mastered_words
            FROM users u
            JOIN vocabulary_entries e ON e.user_id = u.id
            LEFT JOIN vocabulary_review_states s ON s.vocabulary_entry_id = e.id
            WHERE u.id > ?
              AND u.is_removed = false
              AND u.enabled = true
              AND UPPER(u.status) = 'ACTIVE'
              AND UPPER(u.role) = 'LEARNER'
              AND u.email_verified = true
              AND u.email IS NOT NULL
              AND TRIM(u.email) <> ''
              AND (COALESCE(u.notifications_enabled, true) = true
                   OR COALESCE(u.vocabulary_reminder_email_enabled, false) = true)
            GROUP BY u.id
            HAVING SUM(CASE WHEN s.vocabulary_entry_id IS NULL OR s.next_review_at <= ? THEN 1 ELSE 0 END) >= ?
            ORDER BY u.id ASC
            LIMIT ?
            """;

    private record VocabularyReminderCandidate(
            long userId,
            long dueWords,
            long totalWords,
            long masteredWords) {}

    private final JdbcTemplate jdbc;
    private final NotificationPort notifications;
    private final NotificationProperties properties;
    private final Clock clock;

    /** Gửi nhắc nhở. */
    @Scheduled(
            cron = "${app.notification.vocabulary-reminder-cron:0 0 18 * * *}",
            zone = "${app.notification.vocabulary-reminder-zone:Asia/Ho_Chi_Minh}")
    public void dispatchVocabularyReminders() {
        if (!properties.isVocabularyReminderEnabled() || !properties.isEnabled()) {
            return;
        }

        Instant instant = clock.instant();
        Timestamp now = Timestamp.from(instant);
        ZoneId zone = ZoneId.of(properties.getVocabularyReminderZone());
        LocalDate reminderDate = LocalDate.ofInstant(instant, zone);
        int minDueWords = Math.max(1, properties.getVocabularyReminderMinDueWords());
        int batchSize = Math.max(1, Math.min(1_000, properties.getVocabularyReminderBatchSize()));

        long lastUserId = 0L;
        int dispatched = 0;

        for (int batchIndex = 0; batchIndex < MAX_BATCHES; batchIndex++) {
            List<VocabularyReminderCandidate> batch = fetchBatch(now, lastUserId, minDueWords, batchSize);
            if (batch.isEmpty()) {
                break;
            }
            for (VocabularyReminderCandidate candidate : batch) {
                lastUserId = Math.max(lastUserId, candidate.userId());
                if (dispatchCandidate(candidate, reminderDate)) {
                    dispatched++;
                }
            }
            if (batch.size() < batchSize) {
                break;
            }
        }

        log.info("Dispatched {} vocabulary review reminder(s) for {}", dispatched, reminderDate);
    }

    private List<VocabularyReminderCandidate> fetchBatch(
            Timestamp now,
            long afterUserId,
            int minDueWords,
            int batchSize) {
        return jdbc.query(
                DUE_VOCABULARY_BATCH_SQL,
                (rs, rowNum) -> new VocabularyReminderCandidate(
                        rs.getLong("user_id"),
                        rs.getLong("due_words"),
                        rs.getLong("total_words"),
                        rs.getLong("mastered_words")),
                now,
                MASTERED_REPETITIONS,
                afterUserId,
                now,
                minDueWords,
                batchSize);
    }

    private boolean dispatchCandidate(VocabularyReminderCandidate candidate, LocalDate reminderDate) {
        String eventKey = "VOCABULARY_REVIEW_REMINDER:" + candidate.userId() + ":" + reminderDate;
        String noun = candidate.dueWords() == 1 ? "word" : "words";
        NotificationMessage message = NotificationMessage.standard(
                        "Đến giờ ôn tập từ vựng tiếng Việt!",
                        "Bạn có " + candidate.dueWords() + " từ vựng đang chờ ôn tập trong Sổ tay từ vựng.",
                        NotificationType.LESSON,
                        REVIEW_ROUTE)
                .withEnglish(
                        "Time to review your Vietnamese vocabulary!",
                        "You have " + candidate.dueWords() + " " + noun
                                + " ready for spaced-repetition review in your Vocabulary Notebook.")
                .withEvent(NotificationEventCode.VOCABULARY_REVIEW_REMINDER)
                .withMetadata(Map.of(
                        "dueWords", candidate.dueWords(),
                        "totalWords", candidate.totalWords(),
                        "masteredWords", candidate.masteredWords()));
        return notifications.sendOnce(candidate.userId(), message, eventKey);
    }
}
