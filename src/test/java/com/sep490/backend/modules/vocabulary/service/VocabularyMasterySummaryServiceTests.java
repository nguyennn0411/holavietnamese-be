package com.sep490.backend.modules.vocabulary.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

/**
 * Kiểm thử thống kê mức độ thuộc từ của học viên với dữ liệu truy vấn được mock.
 * Loại kiểm thử: Unit Test. Bao gồm số từ theo trạng thái, từ đến hạn, tỷ lệ thuộc và chủ đề yếu.
 */
class VocabularyMasterySummaryServiceTests {
    // Trường hợp: Tổng 10 từ gồm 2 mới, 2 đang học, 2 đang ôn, 4 đã thuộc; 1 từ yếu và 3 từ đến hạn.
    // Mong đợi: Trả đúng từng số lượng, tỷ lệ thuộc 40% và hai chủ đề yếu TRAVEL, FOOD.
    @Test
    void calculatesStableSummaryWithoutChangingLearnerLevel() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        when(jdbc.queryForObject(anyString(), eq(Long.class), any(Object[].class)))
                .thenAnswer(
                        invocation -> {
                            String sql = invocation.getArgument(0);
                            if (sql.contains("next_review_at<=?")) return 3L;
                            if (sql.contains("LEFT JOIN") && sql.contains("IS NULL")) return 2L;
                            if (sql.contains("repetition_count>=?")) return 4L;
                            if (sql.contains("BETWEEN")) return 2L;
                            if (sql.contains("lapse_count>0")) return 1L;
                            return 10L;
                        });
        when(jdbc.queryForList(anyString(), eq(String.class), any(Object[].class)))
                .thenReturn(List.of("TRAVEL", "FOOD"));

        var service =
                new VocabularyMasterySummaryService(
                        jdbc,
                        Clock.fixed(Instant.parse("2026-12-04T00:00:00Z"), ZoneOffset.UTC));
        var result = service.summary(7L);

        assertThat(result.totalWords()).isEqualTo(10);
        assertThat(result.newWords()).isEqualTo(2);
        assertThat(result.learningWords()).isEqualTo(2);
        assertThat(result.reviewingWords()).isEqualTo(2);
        assertThat(result.masteredWords()).isEqualTo(4);
        assertThat(result.weakWords()).isEqualTo(1);
        assertThat(result.dueWords()).isEqualTo(3);
        assertThat(result.masteryRate()).isEqualTo(40);
        assertThat(result.weakTopics()).containsExactly("TRAVEL", "FOOD");
    }
}
