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

import com.sep490.backend.common.exception.ContentException;
import com.sep490.backend.common.exception.LearningException;
import com.sep490.backend.common.security.LearnerPrincipal;
import com.sep490.backend.modules.explore.dto.request.CourseContentLinksRequest;
import com.sep490.backend.modules.explore.dto.request.LearningContentLinksRequest;
import com.sep490.backend.modules.explore.dto.request.RelatedCourseLinksRequest;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

/**
 * Kiểm thử dịch vụ liên kết bài học, khóa học và nội dung Explore.
 * Loại kiểm thử: Unit Test với JDBC giả lập. Bao gồm xác thực trước khi thay thế,
 * thứ tự liên kết, quyền chỉnh sửa và phân biệt liên kết trực tiếp.
 */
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

    // Trường hợp: Một từ vựng xuất hiện hai lần trong yêu cầu liên kết bài học.
    // Mong đợi: Báo CONFLICT trước khi xóa các liên kết cũ.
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

    // Trường hợp: Liên kết từ vựng có vai trò học tập WRONG_ROLE.
    // Mong đợi: Báo INVALID và giữ nguyên liên kết cũ.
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

    // Trường hợp: Thay liên kết cho bài học đã ARCHIVED.
    // Mong đợi: Báo CONFLICT và không xóa liên kết cũ.
    @Test
    void rejectsArchivedLessonBeforeValidatingOrReplacingReferences() {
        when(jdbc.queryForObject(anyString(), eq(String.class), any(Object[].class)))
                .thenReturn("ARCHIVED");

        assertKind(() -> service.replaceLessonLinks(7L, request()), LearningException.Kind.CONFLICT);
        verify(jdbc, never())
                .update(eq("DELETE FROM lesson_vocabularies WHERE lesson_id=?"), any(Object[].class));
    }

    // Trường hợp: Thay danh sách điểm đến của bài học ID 7 bằng ID 21 và 22.
    // Mong đợi: Xóa liên kết cũ, thêm hai liên kết MAIN_CONTEXT đúng thứ tự 0 và 1.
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

    // Trường hợp: Yêu cầu liên kết điểm đến ID 999 không tồn tại.
    // Mong đợi: Báo NOT_FOUND trước khi xóa các liên kết điểm đến cũ.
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

    // Trường hợp: Khóa học nháp liên kết từ vựng ID 3 hai lần.
    // Mong đợi: Báo CONFLICT và chưa xóa liên kết từ vựng hiện có.
    @Test
    void replaceCourseLinksRejectsDuplicatesBeforeMutatingDirectCourseTables() {
        when(jdbc.queryForList(eq("SELECT status,created_by FROM courses WHERE id=?"), eq(10L)))
                .thenReturn(List.of(Map.of("status", "DRAFT", "created_by", 1L)));
        when(jdbc.queryForObject(anyString(), eq(String.class), any(Object[].class)))
                .thenReturn("DRAFT");

        var request = new CourseContentLinksRequest(List.of(3L, 3L), List.of(), List.of());

        assertKind(
                () -> service.replaceCourseLinks(10L, request, new LearnerPrincipal(1L, "creator@test", "hash", true, "CONTENT_CREATOR")),
                LearningException.Kind.CONFLICT);
        verify(jdbc, never()).update(eq("DELETE FROM course_vocabularies WHERE course_id=?"), any(Object[].class));
    }

    // Trường hợp: Chủ sở hữu thay liên kết trực tiếp của khóa học bằng hai từ,
    // một điểm đến và một bài văn hóa.
    // Mong đợi: JDBC xóa liên kết từ cũ và chèn các mục mới theo đúng thứ tự.
    @Test
    void replaceCourseLinksReplacesDirectVocabDestinationsAndCultureInOrder() {
        var creator = new LearnerPrincipal(1L, "creator@test", "hash", true, "CONTENT_CREATOR");
        when(jdbc.queryForList(eq("SELECT status,created_by FROM courses WHERE id=?"), eq(10L)))
                .thenReturn(List.of(Map.of("status", "DRAFT", "created_by", 1L)));
        when(jdbc.queryForObject(anyString(), eq(String.class), any(Object[].class)))
                .thenReturn("DRAFT");
        when(jdbc.query(anyString(), any(RowMapper.class), eq(10L))).thenReturn(List.of());

        var request = new CourseContentLinksRequest(List.of(5L, 2L), List.of(8L), List.of("culture-a"));
        service.replaceCourseLinks(10L, request, creator);

        verify(jdbc).update("DELETE FROM course_vocabularies WHERE course_id=?", 10L);
        verify(jdbc).update("INSERT INTO course_vocabularies(course_id,vocabulary_id,display_order) VALUES (?,?,?)", 10L, 5L, 0);
        verify(jdbc).update("INSERT INTO course_vocabularies(course_id,vocabulary_id,display_order) VALUES (?,?,?)", 10L, 2L, 1);
        verify(jdbc).update("INSERT INTO course_destinations(course_id,destination_id,display_order) VALUES (?,?,?)", 10L, 8L, 0);
        verify(jdbc).update("INSERT INTO course_culture_articles(course_id,culture_article_id,display_order) VALUES (?,?,?)", 10L, "culture-a", 0);
    }

    // Trường hợp: Sửa liên kết bài văn hóa đang IN_REVIEW hoặc tài khoản admin/người khác
    // sửa bài DRAFT không thuộc sở hữu.
    // Mong đợi: Đều ném ContentException và không xóa liên kết khóa học cũ.
    @Test
    void replaceCultureCoursesEnforcesDraftOrRejectedAndBlocksAdminAndNonOwner() {
        when(jdbc.queryForList(eq("SELECT status,created_by FROM culture_articles WHERE id=?"), eq("culture-1")))
                .thenReturn(List.of(Map.of("status", "IN_REVIEW", "created_by", 1L)));
        var creator = new LearnerPrincipal(1L, "creator@test", "hash", true, "CONTENT_CREATOR");
        var admin = new LearnerPrincipal(99L, "admin@test", "hash", true, "ADMIN");
        var otherCreator = new LearnerPrincipal(2L, "other@test", "hash", true, "CONTENT_CREATOR");

        assertThatThrownBy(() -> service.replaceCultureCourseLinks("culture-1", new RelatedCourseLinksRequest(List.of(1L)), creator))
                .isInstanceOf(ContentException.class);

        when(jdbc.queryForList(eq("SELECT status,created_by FROM culture_articles WHERE id=?"), eq("culture-1")))
                .thenReturn(List.of(Map.of("status", "DRAFT", "created_by", 1L)));

        assertThatThrownBy(() -> service.replaceCultureCourseLinks("culture-1", new RelatedCourseLinksRequest(List.of(1L)), admin))
                .isInstanceOf(ContentException.class);
        assertThatThrownBy(() -> service.replaceCultureCourseLinks("culture-1", new RelatedCourseLinksRequest(List.of(1L)), otherCreator))
                .isInstanceOf(ContentException.class);
        verify(jdbc, never()).update(eq("DELETE FROM course_culture_articles WHERE culture_article_id=?"), any(Object[].class));
    }

    // Trường hợp: Sửa liên kết khóa học của từ vựng và điểm đến đang PUBLISHED.
    // Mong đợi: Cả hai thao tác đều báo CONFLICT vì chỉ bản nháp được sửa.
    @Test
    void replaceVocabularyAndDestinationCoursesRequireDraftStatus() {
        var creator = new LearnerPrincipal(1L, "creator@test", "hash", true, "CONTENT_CREATOR");
        when(jdbc.queryForObject(anyString(), eq(String.class), eq(12L))).thenReturn("PUBLISHED");

        assertKind(
                () -> service.replaceVocabularyCourseLinks(12L, new RelatedCourseLinksRequest(List.of(1L)), creator),
                LearningException.Kind.CONFLICT);
        assertKind(
                () -> service.replaceDestinationCourseLinks(12L, new RelatedCourseLinksRequest(List.of(1L)), creator),
                LearningException.Kind.CONFLICT);
    }

    // Trường hợp: Đọc liên kết khóa học của điểm đến ID 8 có một liên kết trực tiếp.
    // Mong đợi: Trả ID 10 ở danh sách trực tiếp, không suy luận khóa học từ bài học.
    @Test
    void destinationCourseLinksReturnDirectLinksOnlyAndNeverInferFromLessons() {
        var creator = new LearnerPrincipal(1L, "creator@test", "hash", true, "CONTENT_CREATOR");
        when(jdbc.queryForObject(anyString(), eq(String.class), eq(8L))).thenReturn("DRAFT");
        var direct = new com.sep490.backend.modules.explore.dto.response.RelatedCourseLinksResponse.CourseLinkSummary(
                10L, "HN-01", "ha-noi", "Hanoi Course", "Khóa học Hà Nội", "A2", "PUBLISHED", null, 60, "DIRECT", 0, null);
        when(jdbc.query(anyString(), any(RowMapper.class), eq(8L))).thenReturn(List.of(direct));

        var response = service.findDestinationCourseLinks(8L, creator);

        assertThat(response.courseIds()).containsExactly(10L);
        assertThat(response.directCourses()).containsExactly(direct);
        assertThat(response.inferredCourses()).isEmpty();
        verify(jdbc, org.mockito.Mockito.times(1)).query(anyString(), any(RowMapper.class), eq(8L));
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
