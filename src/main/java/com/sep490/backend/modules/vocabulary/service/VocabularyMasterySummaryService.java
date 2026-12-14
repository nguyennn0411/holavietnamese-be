package com.sep490.backend.modules.vocabulary.service;

import com.sep490.backend.modules.vocabulary.dto.response.VocabularyMasterySummaryResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Clock;
import java.util.List;

/**
 * Tính tổng kết mức ghi nhớ từ vựng của học viên.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VocabularyMasterySummaryService {
    static final int MASTERED_REPETITIONS = 3;
    private final JdbcTemplate jdbc;
    private final Clock clock;

    /** Tổng kết. */
    public VocabularyMasterySummaryResponse summary(long userId) {
        Timestamp now = Timestamp.from(clock.instant());
        long total = count("SELECT COUNT(*) FROM vocabulary_entries WHERE user_id=?", userId);
        long newWords =
                count(
                        "SELECT COUNT(*) FROM vocabulary_entries e LEFT JOIN vocabulary_review_states s ON s.vocabulary_entry_id=e.id WHERE e.user_id=? AND s.vocabulary_entry_id IS NULL",
                        userId);
        long mastered =
                count(
                        "SELECT COUNT(*) FROM vocabulary_entries e JOIN vocabulary_review_states s ON s.vocabulary_entry_id=e.id WHERE e.user_id=? AND s.repetition_count>=?",
                        userId,
                        MASTERED_REPETITIONS);
        long reviewing =
                count(
                        "SELECT COUNT(*) FROM vocabulary_entries e JOIN vocabulary_review_states s ON s.vocabulary_entry_id=e.id WHERE e.user_id=? AND s.repetition_count BETWEEN 1 AND ?",
                        userId,
                        MASTERED_REPETITIONS - 1);
        long learning = Math.max(0, total - newWords - reviewing - mastered);
        long weak =
                count(
                        "SELECT COUNT(*) FROM vocabulary_entries e JOIN vocabulary_review_states s ON s.vocabulary_entry_id=e.id WHERE e.user_id=? AND s.lapse_count>0 AND s.repetition_count<?",
                        userId,
                        MASTERED_REPETITIONS);
        long due =
                count(
                        "SELECT COUNT(*) FROM vocabulary_entries e LEFT JOIN vocabulary_review_states s ON s.vocabulary_entry_id=e.id WHERE e.user_id=? AND (s.vocabulary_entry_id IS NULL OR s.next_review_at<=?)",
                        userId,
                        now);
        List<String> weakTopics =
                jdbc.queryForList(
                        "SELECT COALESCE(v.topic,'UNSPECIFIED') topic FROM vocabulary_entries e JOIN vocabulary_review_states s ON s.vocabulary_entry_id=e.id LEFT JOIN vocabularies v ON v.id=e.master_vocabulary_id WHERE e.user_id=? AND s.lapse_count>0 AND s.repetition_count<? GROUP BY COALESCE(v.topic,'UNSPECIFIED') ORDER BY COUNT(*) DESC,topic LIMIT 5",
                        String.class,
                        userId,
                        MASTERED_REPETITIONS);
        int rate = total == 0 ? 0 : (int) Math.round(mastered * 100.0 / total);
        return new VocabularyMasterySummaryResponse(
                total, newWords, learning, reviewing, mastered, weak, due, rate, weakTopics);
    }

    private long count(String sql, Object... arguments) {
        Long value = jdbc.queryForObject(sql, Long.class, arguments);
        return value == null ? 0 : value;
    }
}
