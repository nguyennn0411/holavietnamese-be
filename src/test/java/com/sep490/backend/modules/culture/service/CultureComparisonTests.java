package com.sep490.backend.modules.culture.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.common.audit.AuditLogPort;
import com.sep490.backend.common.exception.ContentException;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.modules.ai.repository.AiScenarioRepository;
import com.sep490.backend.modules.culture.dto.request.CultureArticleRequest;
import com.sep490.backend.modules.culture.dto.response.CultureArticleResponse;
import com.sep490.backend.modules.culture.entity.CultureArticle;
import com.sep490.backend.modules.culture.entity.CultureArticleComparison;
import com.sep490.backend.modules.culture.repository.CultureArticleComparisonRepository;
import com.sep490.backend.modules.culture.repository.CultureArticleRepository;
import com.sep490.backend.modules.culture.repository.CultureCategoryRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Set;

class CultureComparisonTests {

    private CultureArticleRepository articleRepository;
    private CultureArticleComparisonRepository comparisonRepository;
    private CultureService cultureService;
    private CultureManagementService managementService;

    @BeforeEach
    void setUp() {
        articleRepository = mock(CultureArticleRepository.class);
        comparisonRepository = mock(CultureArticleComparisonRepository.class);
        var categoryRepository = mock(CultureCategoryRepository.class);
        var scenarioRepository = mock(AiScenarioRepository.class);
        var objectMapper = new ObjectMapper();
        cultureService =
                new CultureService(
                        articleRepository,
                        categoryRepository,
                        comparisonRepository,
                        objectMapper,
                        scenarioRepository,
                        mock(JdbcTemplate.class));
        managementService =
                new CultureManagementService(
                        articleRepository,
                        categoryRepository,
                        comparisonRepository,
                        scenarioRepository,
                        cultureService,
                        objectMapper,
                        mock(AuditLogPort.class),
                        mock(NotificationPort.class));
        lenient()
                .when(articleRepository.save(any(CultureArticle.class)))
                .thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void saveArticleRejectsSelfComparison() {
        CultureArticleRequest request =
                CultureArticleRequest.builder()
                        .id("tet-ha-noi")
                        .title("Tết Hà Nội")
                        .culturalComparisons(
                                List.of(
                                        new CultureArticleRequest.CulturalComparisonRequest(
                                                "tet-ha-noi", "Chủ đề", "Topic", "Ghi chú", "Note", 1)))
                        .build();

        assertThatThrownBy(() -> managementService.saveArticle(request, null))
                .isInstanceOf(ContentException.class)
                .hasMessageContaining("chính nó");
        verify(comparisonRepository, never()).saveAllAndFlush(anyList());
    }

    @Test
    void saveArticleRejectsDuplicateComparedArticles() {
        when(articleRepository.existsById("tet-sai-gon")).thenReturn(true);
        CultureArticleRequest request =
                CultureArticleRequest.builder()
                        .id("tet-ha-noi")
                        .title("Tết Hà Nội")
                        .culturalComparisons(
                                List.of(
                                        new CultureArticleRequest.CulturalComparisonRequest(
                                                "tet-sai-gon", "Chủ đề 1", "Topic 1", null, null, 1),
                                        new CultureArticleRequest.CulturalComparisonRequest(
                                                "tet-sai-gon", "Chủ đề 2", "Topic 2", null, null, 2)))
                        .build();

        assertThatThrownBy(() -> managementService.saveArticle(request, null))
                .isInstanceOf(ContentException.class)
                .hasMessageContaining("trùng");
        verify(comparisonRepository, never()).saveAllAndFlush(anyList());
    }

    @Test
    void publicComparisonsOnlyReturnPublishedArticles() {
        var row1 =
                CultureArticleComparison.builder()
                        .articleId("tet-ha-noi")
                        .comparedArticleId("tet-sai-gon")
                        .topicVi("Tết Bắc – Nam")
                        .topicEn("North vs South Tet")
                        .displayOrder(1)
                        .build();
        var row2 =
                CultureArticleComparison.builder()
                        .articleId("tet-ha-noi")
                        .comparedArticleId("draft-article")
                        .topicVi("Bản nháp")
                        .topicEn("Draft")
                        .displayOrder(2)
                        .build();
        when(comparisonRepository.findByArticleIdOrderByDisplayOrderAscIdAsc("tet-ha-noi"))
                .thenReturn(List.of(row1, row2));

        var published =
                CultureArticle.builder()
                        .id("tet-sai-gon")
                        .title("Tết Sài Gòn")
                        .titleVi("Tết Sài Gòn")
                        .titleEn("Saigon Tet")
                        .status("PUBLISHED")
                        .build();
        var draft =
                CultureArticle.builder()
                        .id("draft-article")
                        .title("Draft")
                        .status("DRAFT")
                        .build();
        when(articleRepository.findAllById(Set.of("tet-sai-gon", "draft-article")))
                .thenReturn(List.of(published, draft));

        List<CultureArticleResponse.CulturalComparison> publicList =
                cultureService.getCulturalComparisons("tet-ha-noi", true);
        assertThat(publicList).hasSize(1);
        assertThat(publicList.get(0).articleId()).isEqualTo("tet-sai-gon");

        List<CultureArticleResponse.CulturalComparison> managementList =
                cultureService.getCulturalComparisons("tet-ha-noi", false);
        assertThat(managementList).hasSize(2);
    }
}
