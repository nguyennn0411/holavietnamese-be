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
import com.sep490.backend.modules.culture.dto.request.CultureArticleRequest;
import com.sep490.backend.modules.culture.dto.response.CultureArticleResponse;
import com.sep490.backend.modules.culture.entity.CultureArticle;
import com.sep490.backend.modules.culture.repository.CultureArticleRepository;
import com.sep490.backend.modules.culture.repository.CultureCategoryRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CultureManagementWorkflowTests {
    @Mock CultureArticleRepository articles;
    @Mock CultureCategoryRepository categories;
    @Mock CultureService culture;
    @Mock AuditLogPort audit;

    CultureManagementService service;

    @BeforeEach
    void setUp() {
        service = new CultureManagementService(
                articles, categories, culture, new ObjectMapper(), audit);
        lenient().when(articles.save(any(CultureArticle.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        lenient().when(culture.toArticleResponse(any(CultureArticle.class)))
                .thenReturn(new CultureArticleResponse());
    }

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
