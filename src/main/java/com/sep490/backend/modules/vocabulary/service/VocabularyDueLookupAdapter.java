/**
 * Cho module thông báo tra số từ đến hạn ôn.
 */
package com.sep490.backend.modules.vocabulary.service;

import com.sep490.backend.common.notification.DueVocabularyLookupPort;
import java.sql.Timestamp;
import java.time.Clock;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Supplies live SRS due counts using the same logic as {@link VocabularyMasterySummaryService}
 * so queued vocabulary reminder emails are cancelled or refreshed if the learner already reviewed.
 */
@Component
@RequiredArgsConstructor
public class VocabularyDueLookupAdapter implements DueVocabularyLookupPort {

    private static final String LIVE_DUE_SQL = """
            SELECT
                COUNT(e.id) AS total_words,
                SUM(CASE WHEN s.vocabulary_entry_id IS NULL OR s.next_review_at <= ? THEN 1 ELSE 0 END) AS due_words,
                SUM(CASE WHEN s.vocabulary_entry_id IS NOT NULL AND s.repetition_count >= ? THEN 1 ELSE 0 END) AS mastered_words
            FROM vocabulary_entries e
            LEFT JOIN vocabulary_review_states s ON s.vocabulary_entry_id = e.id
            WHERE e.user_id = ?
            """;

    private final JdbcTemplate jdbc;
    private final Clock clock;

    /** Lấy số liệu từ đến hạn. */
    @Override
    @Transactional(readOnly = true)
    public Optional<VocabularyDueSnapshot> findDueSnapshot(long userId) {
        Timestamp now = Timestamp.from(clock.instant());
        return jdbc.query(
                LIVE_DUE_SQL,
                rs -> {
                    if (!rs.next()) {
                        return Optional.empty();
                    }
                    long total = rs.getLong("total_words");
                    if (total <= 0L) {
                        return Optional.of(new VocabularyDueSnapshot(0L, 0L, 0L));
                    }
                    long due = rs.getLong("due_words");
                    long mastered = rs.getLong("mastered_words");
                    return Optional.of(new VocabularyDueSnapshot(due, total, mastered));
                },
                now,
                VocabularyMasterySummaryService.MASTERED_REPETITIONS,
                userId);
    }
}
