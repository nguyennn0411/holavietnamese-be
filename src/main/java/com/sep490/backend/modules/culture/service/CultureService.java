package com.sep490.backend.modules.culture.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.common.exception.ContentException;
import com.sep490.backend.common.exception.LearningException;
import com.sep490.backend.modules.culture.dto.response.CultureArticleResponse;
import com.sep490.backend.modules.culture.dto.response.CultureCategoryResponse;
import com.sep490.backend.modules.culture.dto.response.UsefulPhraseResponse;
import com.sep490.backend.modules.culture.entity.CultureArticle;
import com.sep490.backend.modules.culture.entity.CultureArticleComparison;
import com.sep490.backend.modules.culture.entity.CultureCategory;
import com.sep490.backend.modules.culture.repository.CultureArticleComparisonRepository;
import com.sep490.backend.modules.culture.repository.CultureArticleRepository;
import com.sep490.backend.modules.culture.repository.CultureCategoryRepository;
import com.sep490.backend.modules.ai.repository.AiScenarioRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Nghiệp vụ văn hóa cho học viên: danh mục, điểm đến, bài viết, bài liên quan.
 */
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class CultureService {

    CultureArticleRepository articleRepository;
    CultureCategoryRepository categoryRepository;
    CultureArticleComparisonRepository comparisonRepository;
    ObjectMapper objectMapper;
    AiScenarioRepository scenarioRepository;
    JdbcTemplate jdbc;

    static DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    static long VIEW_DEDUP_WINDOW_MS = 30L * 60 * 1000;
    static int MAX_TRACKED_VIEWS = 10_000;

    // Last counted view per "articleId|viewer"; not a constructor dependency.
    Map<String, Long> recentViews = new java.util.concurrent.ConcurrentHashMap<>();

    /** Danh mục. */
    @Transactional(readOnly = true)
    public List<CultureCategoryResponse> getCategories() {
        List<CultureCategory> categories = categoryRepository.findAllByOrderByDisplayOrderAsc();
        List<CultureArticle> publishedArticles = articleRepository.findByStatusOrderByPublishedAtDesc("PUBLISHED");

        return categories.stream().map(cat -> {
            long count = publishedArticles.stream().filter(a -> matchesCategory(a, cat)).count();
            CultureCategoryResponse resp = toCategoryResponse(cat);
            resp.setArticleCount(count);
            return resp;
        }).collect(Collectors.toList());
    }

    /** Điểm đến. */
    @Transactional(readOnly = true)
    public List<Map<String, String>> getDestinations() {
        List<Map<String, String>> destinations = new ArrayList<>();
        destinations.add(Map.of("id", "all", "label", "Toàn quốc", "labelVi", "Toàn quốc", "labelEn", "Nationwide"));
        destinations.addAll(jdbc.query(
                "SELECT DISTINCT d.slug,d.name_vi,d.name_en FROM destinations d "
                        + "JOIN destination_explore_references r ON r.destination_id=d.id "
                        + "WHERE d.status='PUBLISHED' AND r.content_type='CULTURE' "
                        + "ORDER BY d.name_vi",
                (rs, row) -> Map.of(
                        "id", rs.getString("slug"),
                        "label", rs.getString("name_vi"),
                        "labelVi", rs.getString("name_vi"),
                        "labelEn", rs.getString("name_en"))));
        return destinations;
    }

    @Transactional(readOnly = true)
    public List<CultureArticleResponse> listArticles(String search, String category, String destination) {
        return listArticles(search, category, destination, null, null);
    }

    /** Danh sách bài đã xuất bản (lọc). */
    @Transactional(readOnly = true)
    public List<CultureArticleResponse> listArticles(
            String search, String category, String destination, String level, String topic) {
        List<CultureArticle> articles = articleRepository.findByStatusOrderByPublishedAtDesc("PUBLISHED");
        Set<String> destinationArticleIds = null;
        if (destination != null && !destination.isBlank() && !"all".equalsIgnoreCase(destination)) {
            destinationArticleIds = new HashSet<>(jdbc.queryForList(
                    "SELECT r.target_id FROM destination_explore_references r "
                            + "JOIN destinations d ON d.id=r.destination_id "
                            + "WHERE d.status='PUBLISHED' AND r.content_type='CULTURE' "
                            + "AND (d.slug=? OR CAST(d.id AS CHAR)=?)",
                    String.class, destination.trim(), destination.trim()));
        }
        final Set<String> linkedIds = destinationArticleIds;

        return articles.stream()
                .filter(a -> {
                    if (search != null && !search.trim().isEmpty()) {
                        String q = search.trim().toLowerCase();
                        boolean match = (a.getTitle() != null && a.getTitle().toLowerCase().contains(q))
                                || (a.getTitleVi() != null && a.getTitleVi().toLowerCase().contains(q))
                                || (a.getTitleEn() != null && a.getTitleEn().toLowerCase().contains(q))
                                || (a.getSubtitle() != null && a.getSubtitle().toLowerCase().contains(q))
                                || (a.getSummary() != null && a.getSummary().toLowerCase().contains(q))
                                || (a.getAuthor() != null && a.getAuthor().toLowerCase().contains(q));
                        if (!match) return false;
                    }
                    if (category != null && !category.trim().isEmpty() && !"all".equalsIgnoreCase(category)) {
                        String catId = a.getCategory() != null ? a.getCategory().getId() : a.getCategoryName();
                        if (catId == null || !catId.equalsIgnoreCase(category.trim())) {
                            return false;
                        }
                    }
                    if (linkedIds != null && !linkedIds.contains(a.getId())) {
                        return false;
                    }
                    if (level != null && !level.isBlank()
                            && (a.getRecommendedLevel() == null
                            || !a.getRecommendedLevel().equalsIgnoreCase(level.trim()))) {
                        return false;
                    }
                    if (topic != null && !topic.isBlank()
                            && (a.getTopic() == null || !a.getTopic().equalsIgnoreCase(topic.trim()))) {
                        return false;
                    }
                    return true;
                })
                .map(this::toArticleResponse)
                .collect(Collectors.toList());
    }

    /** Lay dung cac bai cong khai duoc yeu cau va giu nguyen thu tu ID. */
    @Transactional(readOnly = true)
    public List<CultureArticleResponse> listPublishedByIds(List<String> ids) {
        if (ids == null || ids.isEmpty() || ids.size() > 100) {
            throw new LearningException(
                    LearningException.Kind.INVALID, "Danh sách culture ID phải có từ 1 đến 100 mục.");
        }
        var normalized = ids.stream().map(String::strip).toList();
        if (normalized.stream().anyMatch(String::isEmpty)
                || new HashSet<>(normalized).size() != normalized.size()) {
            throw new LearningException(
                    LearningException.Kind.INVALID, "Culture ID không hợp lệ hoặc bị trùng.");
        }
        var articles = articleRepository.findAllById(normalized).stream()
                .filter(article -> "PUBLISHED".equals(article.getStatus()))
                .collect(Collectors.toMap(CultureArticle::getId, article -> article));
        return normalized.stream()
                .map(articles::get)
                .filter(Objects::nonNull)
                .map(this::toArticleResponse)
                .toList();
    }

    /** Bài nổi bật. */
    @Transactional(readOnly = true)
    public List<CultureArticleResponse> getFeaturedArticles() {
        return articleRepository.findByStatusAndIsFeaturedTrueOrderByPublishedAtDesc("PUBLISHED").stream()
                .map(this::toArticleResponse)
                .collect(Collectors.toList());
    }

    /** Chi tiết bài. */
    @Transactional
    public CultureArticleResponse getArticle(String id) {
        return getArticle(id, null);
    }

    /**
     * Returns a published article and records one real view per viewer per window,
     * so reloads and duplicate requests do not inflate the counter.
     */
    @Transactional
    public CultureArticleResponse getArticle(String id, String viewerKey) {
        CultureArticle article = articleRepository.findById(id)
                .filter(a -> "PUBLISHED".equals(a.getStatus()))
                .orElseThrow(() -> new ContentException("NOT_FOUND", "Không tìm thấy bài viết văn hóa: " + id, org.springframework.http.HttpStatus.NOT_FOUND));

        long views = article.getViews() != null ? article.getViews() : 0L;
        if (shouldCountView(id, viewerKey)) {
            try {
                articleRepository.incrementViews(id);
                views += 1;
            } catch (Exception e) {
                log.warn("Không thể tăng lượt xem cho bài viết: {}", id, e);
            }
        }

        CultureArticleResponse response = toArticleResponse(article);
        response.setViews(views);
        response.setRelatedArticles(getRelatedArticles(article));
        response.setCulturalComparisons(getCulturalComparisons(id, true));
        response.setLinkedDestinations(jdbc.query(
                "SELECT d.id,d.slug,d.name_vi,d.name_en,d.region "
                        + "FROM destination_explore_references r JOIN destinations d ON d.id=r.destination_id "
                        + "WHERE r.content_type='CULTURE' AND r.target_id=? AND d.status='PUBLISHED' "
                        + "ORDER BY d.name_vi,d.id",
                (rs, row) -> new CultureArticleResponse.LinkedDestination(
                        rs.getLong("id"), rs.getString("slug"), rs.getString("name_vi"),
                        rs.getString("name_en"), rs.getString("region")), id));
        if (article.getPrimaryScenarioId() != null) {
            scenarioRepository.findById(article.getPrimaryScenarioId())
                    .filter(scenario -> "ACTIVE".equals(scenario.getStatus()))
                    .ifPresent(scenario -> response.setPrimaryScenario(
                            new CultureArticleResponse.PrimaryScenario(
                                    scenario.getId(), scenario.getTitleVi(), scenario.getTitleEn(),
                                    scenario.getLevel(), scenario.getThumbnail(), scenario.getStatus())));
        }
        return response;
    }

    boolean shouldCountView(String articleId, String viewerKey) {
        if (viewerKey == null || viewerKey.isBlank()) {
            return true;
        }
        long now = System.currentTimeMillis();
        if (recentViews.size() > MAX_TRACKED_VIEWS) {
            recentViews.entrySet().removeIf(entry -> now - entry.getValue() > VIEW_DEDUP_WINDOW_MS);
        }
        boolean[] counted = {false};
        recentViews.compute(articleId + "|" + viewerKey, (key, lastSeen) -> {
            if (lastSeen == null || now - lastSeen > VIEW_DEDUP_WINDOW_MS) {
                counted[0] = true;
                return now;
            }
            return lastSeen;
        });
        return counted[0];
    }

    /** Các mục so sánh văn hóa. */
    @Transactional(readOnly = true)
    public List<CultureArticleResponse.CulturalComparison> getCulturalComparisons(
            String articleId, boolean publishedOnly) {
        List<CultureArticleComparison> rows =
                comparisonRepository.findByArticleIdOrderByDisplayOrderAscIdAsc(articleId);
        if (rows.isEmpty()) {
            return List.of();
        }
        Set<String> targetIds =
                rows.stream()
                        .map(CultureArticleComparison::getComparedArticleId)
                        .collect(Collectors.toSet());
        Map<String, CultureArticle> targetsById =
                articleRepository.findAllById(targetIds).stream()
                        .filter(a -> !publishedOnly || "PUBLISHED".equals(a.getStatus()))
                        .collect(Collectors.toMap(CultureArticle::getId, a -> a));
        List<CultureArticleResponse.CulturalComparison> result = new ArrayList<>();
        for (CultureArticleComparison row : rows) {
            CultureArticle target = targetsById.get(row.getComparedArticleId());
            if (target == null) {
                continue;
            }
            String catName =
                    target.getCategory() != null
                            ? target.getCategory().getName()
                            : (target.getCategoryName() != null ? target.getCategoryName() : "Văn hóa");
            String catNameVi =
                    target.getCategory() != null && target.getCategory().getNameVi() != null
                            ? target.getCategory().getNameVi()
                            : catName;
            String catNameEn =
                    target.getCategory() != null && target.getCategory().getNameEn() != null
                            ? target.getCategory().getNameEn()
                            : catName;
            result.add(
                    new CultureArticleResponse.CulturalComparison(
                            target.getId(),
                            target.getTitleVi() != null ? target.getTitleVi() : target.getTitle(),
                            target.getTitleEn() != null ? target.getTitleEn() : target.getTitle(),
                            target.getCoverImage(),
                            catNameVi,
                            catNameEn,
                            row.getTopicVi(),
                            row.getTopicEn(),
                            row.getNoteVi(),
                            row.getNoteEn(),
                            row.getDisplayOrder()));
        }
        return result;
    }

    /** Bài liên quan. */
    @Transactional(readOnly = true)
    public List<CultureArticleResponse> getRelatedArticles(CultureArticle article) {
        List<String> relatedIds = parseStringList(article.getRelatedArticleIdsJson());
        List<CultureArticle> candidates = articleRepository.findByStatusOrderByPublishedAtDesc("PUBLISHED");

        return candidates.stream()
                .filter(c -> !c.getId().equals(article.getId()))
                .filter(c -> relatedIds.contains(c.getId())
                        || (article.getCategory() != null && c.getCategory() != null && c.getCategory().getId().equals(article.getCategory().getId()))
                        || (article.getDestinationId() != null && article.getDestinationId().equals(c.getDestinationId())))
                .limit(3)
                .map(this::toArticleResponse)
                .collect(Collectors.toList());
    }

    /** Bài có thuộc danh mục không. */
    public boolean matchesCategory(CultureArticle article, CultureCategory category) {
        if (article == null || category == null) return false;
        try {
            if (article.getCategory() != null) {
                if (category.getId() != null && category.getId().equalsIgnoreCase(article.getCategory().getId())) return true;
                if (category.getSlug() != null && category.getSlug().equalsIgnoreCase(article.getCategory().getSlug())) return true;
                if (category.getName() != null && category.getName().equalsIgnoreCase(article.getCategory().getName())) return true;
            }
        } catch (Exception ignored) {}

        String aCatName = article.getCategoryName();
        if (aCatName != null && !aCatName.trim().isEmpty()) {
            String name = aCatName.trim().toLowerCase();
            if (category.getId() != null && (name.equalsIgnoreCase(category.getId()) || name.contains(category.getId().toLowerCase()))) return true;
            if (category.getSlug() != null && (name.equalsIgnoreCase(category.getSlug()) || name.contains(category.getSlug().toLowerCase()))) return true;
            if (category.getName() != null && (name.equalsIgnoreCase(category.getName()) || name.contains(category.getName().toLowerCase()))) return true;
            if (category.getNameVi() != null && (name.equalsIgnoreCase(category.getNameVi()) || name.contains(category.getNameVi().toLowerCase()))) return true;
            if (category.getNameEn() != null && (name.equalsIgnoreCase(category.getNameEn()) || name.contains(category.getNameEn().toLowerCase()))) return true;
        }
        return false;
    }

    /** Chuyển entity sang DTO. */
    public CultureCategoryResponse toCategoryResponse(CultureCategory category) {
        return CultureCategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .nameVi(category.getNameVi() != null ? category.getNameVi() : category.getName())
                .nameEn(category.getNameEn() != null ? category.getNameEn() : category.getName())
                .slug(category.getSlug())
                .icon(category.getIcon())
                .description(category.getDescription())
                .displayOrder(category.getDisplayOrder())
                .articleCount(0L)
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .build();
    }

    public CultureArticleResponse toArticleResponse(CultureArticle a) {
        String catId = a.getCategory() != null ? a.getCategory().getId() : "culinary";
        String catName = a.getCategory() != null ? a.getCategory().getName() : (a.getCategoryName() != null ? a.getCategoryName() : "Văn hóa");
        String catNameVi = a.getCategory() != null && a.getCategory().getNameVi() != null ? a.getCategory().getNameVi() : catName;
        String catNameEn = a.getCategory() != null && a.getCategory().getNameEn() != null ? a.getCategory().getNameEn() : catName;

        String publishedDate = a.getPublishedAt() != null ? a.getPublishedAt().format(DATE_FORMATTER) : (a.getCreatedAt() != null ? a.getCreatedAt().format(DATE_FORMATTER) : "Mới");

        List<UsefulPhraseResponse> phrases = parseUsefulPhrases(a.getUsefulPhrasesJson());
        List<String> relatedIds = parseStringList(a.getRelatedArticleIdsJson());

        return CultureArticleResponse.builder()
                .id(a.getId())
                .title(a.getTitle())
                .titleVi(a.getTitleVi() != null ? a.getTitleVi() : a.getTitle())
                .titleEn(a.getTitleEn() != null ? a.getTitleEn() : a.getTitle())
                .subtitle(a.getSubtitle())
                .subtitleVi(a.getSubtitleVi() != null ? a.getSubtitleVi() : a.getSubtitle())
                .subtitleEn(a.getSubtitleEn() != null ? a.getSubtitleEn() : a.getSubtitle())
                .summary(a.getSummary())
                .summaryVi(a.getSummaryVi() != null ? a.getSummaryVi() : a.getSummary())
                .summaryEn(a.getSummaryEn() != null ? a.getSummaryEn() : a.getSummary())
                .content(a.getContent())
                .contentVi(a.getContentVi() != null ? a.getContentVi() : a.getContent())
                .contentEn(a.getContentEn() != null ? a.getContentEn() : a.getContent())
                .category(catId)
                .categoryName(catName)
                .categoryNameVi(catNameVi)
                .categoryNameEn(catNameEn)
                .region(a.getRegion())
                .destination(a.getDestination())
                .destinationId(a.getDestinationId())
                .destinationName(a.getDestination())
                .destinationNameVi(a.getDestination())
                .destinationNameEn(a.getDestination())
                .author(a.getAuthor())
                .authorRole(a.getAuthorRole())
                .authorRoleVi(a.getAuthorRoleVi() != null ? a.getAuthorRoleVi() : a.getAuthorRole())
                .authorRoleEn(a.getAuthorRoleEn() != null ? a.getAuthorRoleEn() : a.getAuthorRole())
                .readTime(a.getReadTime())
                .readTimeVi(a.getReadTimeVi() != null ? a.getReadTimeVi() : a.getReadTime())
                .readTimeEn(a.getReadTimeEn() != null ? a.getReadTimeEn() : a.getReadTime())
                .coverImage(a.getCoverImage())
                .coverImageAttributionVi(a.getCoverImageAttributionVi())
                .coverImageAttributionEn(a.getCoverImageAttributionEn())
                .primaryScenarioId(a.getPrimaryScenarioId())
                .recommendedLevel(a.getRecommendedLevel())
                .topic(a.getTopic())
                .status(a.getStatus())
                .isFeatured(a.getIsFeatured())
                .views(a.getViews())
                .publishedAt(a.getPublishedAt())
                .publishedDate(publishedDate)
                .usefulPhrases(phrases)
                .relatedArticleIds(relatedIds)
                .createdAt(a.getCreatedAt())
                .updatedAt(a.getUpdatedAt())
                .build();
    }

    private List<UsefulPhraseResponse> parseUsefulPhrases(String json) {
        if (json == null || json.trim().isEmpty()) return Collections.emptyList();
        try {
            return objectMapper.readValue(json, new TypeReference<List<UsefulPhraseResponse>>() {});
        } catch (Exception e) {
            log.warn("Không thể parse usefulPhrases JSON: {}", json);
            return Collections.emptyList();
        }
    }

    private List<String> parseStringList(String json) {
        if (json == null || json.trim().isEmpty()) return Collections.emptyList();
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
