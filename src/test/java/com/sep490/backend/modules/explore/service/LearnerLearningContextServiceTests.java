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

/** Guards learner-facing learning-context queries against unpublished linked content. */
class LearnerLearningContextServiceTests {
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
