package com.sep490.backend.modules.explore.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Kiểm thử truy vấn ngữ cảnh học tập hiển thị cho học viên.
 * Loại kiểm thử: Unit Test với JDBC giả lập. Bao gồm lọc nội dung đã xuất bản,
 * nguồn liên kết trực tiếp và gộp khóa học trùng ID.
 */
class LearnerLearningContextServiceTests {
    // Trường hợp: Tra từ vựng gắn với bài văn hóa khi các liên kết có thể chưa xuất bản.
    // Mong đợi: SQL chỉ chọn bài học, khóa học, từ đã xuất bản và loại trùng kết quả.
    @Test
    void cultureVocabularyRequiresPublishedCourseLessonAndVocabulary() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        when(jdbc.queryForList(anyString(), any(Object[].class))).thenReturn(List.of());
        var service = new LearnerLearningContextService(jdbc);

        assertThat(service.vocabularyForCulture("culture-1")).isEmpty();

        var sql = ArgumentCaptor.forClass(String.class);
        org.mockito.Mockito.verify(jdbc).queryForList(sql.capture(), any(Object[].class));
        assertThat(sql.getValue())
                .contains("l.published=TRUE")
                .contains("c.status='PUBLISHED'")
                .contains("v.status='PUBLISHED'")
                .contains("SELECT DISTINCT");
    }

    // Trường hợp: Tra khóa học của điểm đến ID 5.
    // Mong đợi: SQL dùng liên kết course_destinations, lọc trạng thái xuất bản
    // của điểm đến và khóa học, không suy luận từ destination_lessons.
    @Test
    void coursesForDestinationUsesDirectCourseDestinationsOnlyAndExcludesDestinationLessons() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        when(jdbc.queryForList(anyString(), eq(5L))).thenReturn(List.of());
        var service = new LearnerLearningContextService(jdbc);

        service.coursesForDestination(5L);

        var sql = ArgumentCaptor.forClass(String.class);
        org.mockito.Mockito.verify(jdbc).queryForList(sql.capture(), eq(5L));

        assertThat(sql.getValue())
                .contains("FROM course_destinations")
                .contains("p.status='PUBLISHED'")
                .contains("c.status='PUBLISHED'")
                .doesNotContain("destination_lessons");
    }

    // Trường hợp: Tra khóa học của bài văn hóa và từ vựng từ cả liên kết trực tiếp/lớp bài học.
    // Mong đợi: SQL của mỗi loại gộp theo course_id và chỉ chọn khóa đã xuất bản.
    @Test
    void coursesForCultureAndVocabularyMergeDirectAndLessonLinksDeduplicatedByCourseId() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        when(jdbc.queryForList(anyString(), org.mockito.ArgumentMatchers.<Object>any(), org.mockito.ArgumentMatchers.<Object>any()))
                .thenReturn(List.of());
        var service = new LearnerLearningContextService(jdbc);

        service.coursesForCulture("culture-5");
        service.coursesForVocabulary(9L);

        var sql = ArgumentCaptor.forClass(String.class);
        org.mockito.Mockito.verify(jdbc, org.mockito.Mockito.times(2))
                .queryForList(sql.capture(), org.mockito.ArgumentMatchers.<Object>any(), org.mockito.ArgumentMatchers.<Object>any());
        List<String> queries = sql.getAllValues();

        assertThat(queries.get(0))
                .contains("course_culture_articles")
                .contains("lesson_culture_articles")
                .contains("GROUP BY src.course_id")
                .contains("c.status='PUBLISHED'");

        assertThat(queries.get(1))
                .contains("course_vocabularies")
                .contains("lesson_vocabularies")
                .contains("GROUP BY src.course_id")
                .contains("c.status='PUBLISHED'");
    }
}
