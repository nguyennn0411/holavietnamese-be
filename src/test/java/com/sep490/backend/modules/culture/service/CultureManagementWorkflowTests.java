package com.sep490.backend.modules.culture.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.lenient;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.common.audit.AuditLogPort;
import com.sep490.backend.common.dto.request.ContentReviewRequest;
import com.sep490.backend.common.exception.ContentException;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.common.security.LearnerPrincipal;
import com.sep490.backend.modules.culture.dto.request.CultureArticleRequest;
import com.sep490.backend.modules.culture.dto.response.CultureArticleResponse;
import com.sep490.backend.modules.culture.entity.CultureArticle;
import com.sep490.backend.modules.culture.repository.CultureArticleComparisonRepository;
import com.sep490.backend.modules.culture.repository.CultureArticleRepository;
import com.sep490.backend.modules.culture.repository.CultureCategoryRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Kiểm thử quy trình biên tập và duyệt bài viết văn hóa.
 * Loại kiểm thử: Unit Test với repository, audit và thông báo giả lập.
 * Bao gồm tạo nháp, từ chối, sửa bài và xin sửa bài đã xuất bản.
 */
@ExtendWith(MockitoExtension.class)
class CultureManagementWorkflowTests {
    @Mock CultureArticleRepository articles;
    @Mock CultureCategoryRepository categories;
    @Mock CultureArticleComparisonRepository comparisons;
    @Mock CultureService culture;
    @Mock AuditLogPort audit;
    @Mock NotificationPort notifications;

    CultureManagementService service;

    @BeforeEach
    void setUp() {
        service = new CultureManagementService(
                articles, categories, comparisons, org.mockito.Mockito.mock(com.sep490.backend.modules.ai.repository.AiScenarioRepository.class),
                culture, new ObjectMapper(), audit, notifications);
        lenient().when(articles.save(any(CultureArticle.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        lenient().when(culture.toArticleResponse(any(CultureArticle.class)))
                .thenReturn(new CultureArticleResponse());
    }

    // Trường hợp: Tác giả tạo bài mới rồi thử đặt PUBLISHED ngay trong form.
    // Mong đợi: Chỉ lưu DRAFT và ghi audit; yêu cầu xuất bản trực tiếp bị từ chối.
    @Test
    void authorCreatesDraftAndCannotPublishThroughForm() {
        CultureArticleRequest request = validRequest();
        service.saveArticle(request, null);

        verify(articles).save(org.mockito.ArgumentMatchers.argThat(
                article -> "DRAFT".equals(article.getStatus())));
        verify(audit).record(eq("CREATE_CULTURE_ARTICLE"), any(), any(), any());

        request.setStatus("PUBLISHED");
        assertThatThrownBy(() -> service.saveArticle(request, null))
                .isInstanceOf(ContentException.class)
                .hasMessageContaining("gửi duyệt");
    }

    // Trường hợp: Bản DRAFT được gửi duyệt, phê duyệt rồi thử từ chối tiếp.
    // Mong đợi: Chuyển IN_REVIEW rồi PUBLISHED có thời điểm đăng;
    // từ chối khi không còn IN_REVIEW ném ContentException.
    @Test
    void submitApproveAndRejectFollowReviewStateMachine() {
        CultureArticle draft = article("DRAFT");
        when(articles.findById("hanoi")).thenReturn(Optional.of(draft));

        service.submitReview("hanoi");
        assertThat(draft.getStatus()).isEqualTo("IN_REVIEW");

        service.review("hanoi", ContentReviewRequest.Decision.APPROVE);
        assertThat(draft.getStatus()).isEqualTo("PUBLISHED");
        assertThat(draft.getPublishedAt()).isNotNull();

        assertThatThrownBy(() -> service.review("hanoi", ContentReviewRequest.Decision.REJECT))
                .isInstanceOf(ContentException.class)
                .hasMessageContaining("IN_REVIEW");
    }

    // Trường hợp: Tác giả sửa hoặc lưu trữ bài đang IN_REVIEW.
    // Mong đợi: Cả hai thao tác bị từ chối bằng ContentException.
    @Test
    void pendingArticleCannotBeEditedOrArchived() {
        CultureArticle pending = article("IN_REVIEW");
        when(articles.findById("hanoi")).thenReturn(Optional.of(pending));

        CultureArticleRequest request = validRequest();
        request.setId("hanoi");
        assertThatThrownBy(() -> service.saveArticle(request, null))
                .isInstanceOf(ContentException.class)
                .hasMessageContaining("DRAFT");
        assertThatThrownBy(() -> service.archive("hanoi"))
                .isInstanceOf(ContentException.class)
                .hasMessageContaining("chờ duyệt");
    }

    // Trường hợp: Admin từ chối bài với/không có nhận xét; chủ bài sửa rồi gửi lại,
    // người tạo khác cũng thử sửa.
    // Mong đợi: Bắt buộc có nhận xét, chỉ chủ bài được sửa/gửi lại;
    // trạng thái trở IN_REVIEW và xóa ghi chú từ chối cũ.
    @Test
    void adminRejectNeedsNoteAndCreatorCanFixAndResubmit() {
        CultureArticle pending = article("IN_REVIEW");
        pending.setCreatedBy(7L);
        when(articles.findById("hanoi")).thenReturn(Optional.of(pending));

        assertThatThrownBy(() -> service.review("hanoi", "REJECT", "  ", admin()))
                .isInstanceOf(ContentException.class)
                .hasMessageContaining("nhận xét");

        service.review("hanoi", "REJECT", "Thiếu nguồn tham khảo", admin());
        assertThat(pending.getStatus()).isEqualTo("REJECTED");
        assertThat(pending.getReviewNote()).isEqualTo("Thiếu nguồn tham khảo");

        CultureArticleRequest fix = validRequest();
        fix.setId("hanoi");
        fix.setStatus("REJECTED");
        service.saveArticle(fix, creator(7L));
        assertThat(pending.getStatus()).isEqualTo("REJECTED");

        assertThatThrownBy(() -> service.saveArticle(fix, creator(8L)))
                .isInstanceOf(ContentException.class);

        service.submitReview("hanoi", creator(7L));
        assertThat(pending.getStatus()).isEqualTo("IN_REVIEW");
        assertThat(pending.getReviewNote()).isNull();
    }

    // Trường hợp: Chủ bài PUBLISHED thử sửa trực tiếp, gửi yêu cầu sửa hai lần;
    // admin thử từ chối thiếu lý do rồi phê duyệt.
    // Mong đợi: Chặn sửa và yêu cầu lặp, giữ bài PUBLISHED khi chờ;
    // từ chối thiếu lý do bị chặn, phê duyệt mở lại bài DRAFT.
    @Test
    void publishedArticleEditRequestReopensAsDraftOnlyWhenApproved() {
        CultureArticle published = article("PUBLISHED");
        published.setCreatedBy(7L);
        when(articles.findById("hanoi")).thenReturn(Optional.of(published));

        CultureArticleRequest edit = validRequest();
        edit.setId("hanoi");
        assertThatThrownBy(() -> service.saveArticle(edit, creator(7L)))
                .isInstanceOf(ContentException.class);

        service.requestEdit("hanoi", "Cập nhật giá vé", creator(7L));
        assertThat(published.getEditRequestStatus()).isEqualTo("PENDING");
        assertThat(published.getStatus()).isEqualTo("PUBLISHED");
        assertThatThrownBy(() -> service.requestEdit("hanoi", "Lần nữa", creator(7L)))
                .isInstanceOf(ContentException.class);

        assertThatThrownBy(() -> service.reviewEditRequest("hanoi", "REJECT", "", admin()))
                .isInstanceOf(ContentException.class);
        service.reviewEditRequest("hanoi", "APPROVE", null, admin());
        assertThat(published.getStatus()).isEqualTo("DRAFT");
        assertThat(published.getEditRequestStatus()).isEqualTo("APPROVED");
    }

    private static LearnerPrincipal admin() {
        return new LearnerPrincipal(1L, "admin@test", "x", true, "ADMIN");
    }

    private static LearnerPrincipal creator(Long id) {
        return new LearnerPrincipal(id, "creator@test", "x", true, "CONTENT_CREATOR");
    }

    private static CultureArticle article(String status) {
        return CultureArticle.builder()
                .id("hanoi")
                .title("Hà Nội")
                .recommendedLevel("A2")
                .topic("CULTURE")
                .status(status)
                .build();
    }

    private static CultureArticleRequest validRequest() {
        CultureArticleRequest request = new CultureArticleRequest();
        request.setTitle("Hà Nội");
        request.setRecommendedLevel("A2");
        request.setTopic("CULTURE");
        return request;
    }
}
