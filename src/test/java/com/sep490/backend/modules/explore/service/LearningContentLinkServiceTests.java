package com.sep490.backend.modules.explore.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sep490.backend.common.exception.LearningException;
import com.sep490.backend.modules.explore.dto.request.LearningContentLinksRequest;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

/** Validation tests for lesson-vocabulary links before any existing links are replaced. */
class LearningContentLinkServiceTests {
    private JdbcTemplate jdbc;
    private LearningContentLinkService service;

    @BeforeEach
    void setUp() {
        jdbc = mock(JdbcTemplate.class);
        service = new LearningContentLinkService(jdbc);
        when(jdbc.queryForObject(anyString(), eq(Long.class), any(Object[].class)))
                .thenReturn(1L);
    }

    @Test
    void rejectsDuplicateVocabularyBeforeDeletingExistingLinks() {
        when(jdbc.queryForObject(anyString(), eq(String.class), any(Object[].class)))
                .thenReturn("DRAFT");
        var request = request(
                new LearningContentLinksRequest.VocabularyLink(11L, 0, "NEW_WORD", true),
                new LearningContentLinksRequest.VocabularyLink(11L, 1, "REVIEW_WORD", false));

        assertKind(() -> service.replaceLessonLinks(7L, request), LearningException.Kind.CONFLICT);
        verify(jdbc, never())
                .update(eq("DELETE FROM lesson_vocabularies WHERE lesson_id=?"), any(Object[].class));
    }

    @Test
    void rejectsUnknownLearningRoleBeforeDeletingExistingLinks() {
        when(jdbc.queryForObject(anyString(), eq(String.class), any(Object[].class)))
                .thenReturn("DRAFT");
        var request = request(
                new LearningContentLinksRequest.VocabularyLink(11L, 0, "WRONG_ROLE", true));

        assertKind(() -> service.replaceLessonLinks(7L, request), LearningException.Kind.INVALID);
        verify(jdbc, never())
                .update(eq("DELETE FROM lesson_vocabularies WHERE lesson_id=?"), any(Object[].class));
    }

    @Test
    void rejectsArchivedLessonBeforeValidatingOrReplacingReferences() {
        when(jdbc.queryForObject(anyString(), eq(String.class), any(Object[].class)))
                .thenReturn("ARCHIVED");

        assertKind(() -> service.replaceLessonLinks(7L, request()), LearningException.Kind.CONFLICT);
        verify(jdbc, never())
                .update(eq("DELETE FROM lesson_vocabularies WHERE lesson_id=?"), any(Object[].class));
    }

    @Test
    void replacesOrderedLessonDestinationsInsideTheSameOperation() {
        when(jdbc.queryForObject(anyString(), eq(String.class), any(Object[].class)))
                .thenReturn("DRAFT");
        when(jdbc.query(anyString(), any(RowMapper.class), any(Object[].class)))
                .thenReturn(List.of());
        when(jdbc.queryForList(anyString(), eq(String.class), any(Object[].class)))
                .thenReturn(List.of());
        when(jdbc.queryForList(anyString(), eq(Long.class), any(Object[].class)))
                .thenReturn(List.of(21L, 22L));
        var request = new LearningContentLinksRequest(
                List.of(), List.of(), List.of(), List.of(), List.of(21L, 22L));

        var result = service.replaceLessonLinks(7L, request);

        verify(jdbc).update("DELETE FROM destination_lessons WHERE lesson_id=?", 7L);
        verify(jdbc).update(
                "INSERT INTO destination_lessons(destination_id,lesson_id,display_order,is_required,relation_type) VALUES (?,?,?,TRUE,'MAIN_CONTEXT')",
                21L, 7L, 0);
        verify(jdbc).update(
                "INSERT INTO destination_lessons(destination_id,lesson_id,display_order,is_required,relation_type) VALUES (?,?,?,TRUE,'MAIN_CONTEXT')",
                22L, 7L, 1);
        assertThat(result.destinationIds()).containsExactly(21L, 22L);
    }

    @Test
    void rejectsUnknownDestinationBeforeDeletingExistingLinks() {
        when(jdbc.queryForObject(anyString(), eq(Long.class), any(Object[].class)))
                .thenReturn(1L, 0L);
        when(jdbc.queryForObject(anyString(), eq(String.class), any(Object[].class)))
                .thenReturn("DRAFT");
        var request = new LearningContentLinksRequest(
                List.of(), List.of(), List.of(), List.of(), List.of(999L));

        assertKind(() -> service.replaceLessonLinks(7L, request), LearningException.Kind.NOT_FOUND);
        verify(jdbc, never())
                .update(eq("DELETE FROM destination_lessons WHERE lesson_id=?"), any(Object[].class));
    }

    private static LearningContentLinksRequest request(
            LearningContentLinksRequest.VocabularyLink... links) {
        return new LearningContentLinksRequest(
                List.of(), List.of(), List.of(), List.of(links));
    }

    private static void assertKind(Runnable action, LearningException.Kind expected) {
        assertThatThrownBy(action::run)
                .isInstanceOfSatisfying(
                        LearningException.class,
                        error -> assertThat(error.kind()).isEqualTo(expected));
    }
}
