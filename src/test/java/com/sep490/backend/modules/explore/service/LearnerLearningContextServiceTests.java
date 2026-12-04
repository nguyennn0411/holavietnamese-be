package com.sep490.backend.modules.explore.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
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
}
