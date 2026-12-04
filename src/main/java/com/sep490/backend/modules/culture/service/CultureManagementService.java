package com.sep490.backend.modules.culture.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.common.audit.AuditLogPort;
import com.sep490.backend.common.dto.request.ContentReviewRequest;
import com.sep490.backend.common.exception.ContentException;
import com.sep490.backend.common.security.LearnerPrincipal;
import org.springframework.http.HttpStatus;
import com.sep490.backend.modules.culture.dto.request.CultureArticleRequest;
import com.sep490.backend.modules.culture.dto.request.CultureCategoryRequest;
import com.sep490.backend.modules.culture.dto.response.CultureArticleResponse;
import com.sep490.backend.modules.culture.dto.response.CultureCategoryResponse;
import com.sep490.backend.modules.culture.entity.CultureArticle;
import com.sep490.backend.modules.culture.entity.CultureCategory;
import com.sep490.backend.modules.culture.repository.CultureArticleRepository;
import com.sep490.backend.modules.culture.repository.CultureCategoryRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class CultureManagementService {

    CultureArticleRepository articleRepository;
    CultureCategoryRepository categoryRepository;
    CultureService cultureService;
    ObjectMapper objectMapper;
    AuditLogPort auditLog;

    @Transactional(readOnly = true)
    public List<CultureArticleResponse> getAllArticles(String search, String category, String status) {
        List<CultureArticle> list = articleRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));

        return list.stream()
                .filter(a -> {
                    if (search != null && !search.trim().isEmpty()) {
                        String q = search.trim().toLowerCase();
                        boolean match = (a.getTitle() != null && a.getTitle().toLowerCase().contains(q))
                                || (a.getTitleVi() != null && a.getTitleVi().toLowerCase().contains(q))
                                || (a.getAuthor() != null && a.getAuthor().toLowerCase().contains(q));
                        if (!match) return false;
                    }
                    if (category != null && !category.trim().isEmpty() && !"all".equalsIgnoreCase(category)) {
                        String filterCat = category.trim();
                        boolean match = false;
                        if (a.getCategory() != null) {
                            if (filterCat.equalsIgnoreCase(a.getCategory().getId())
                                    || (a.getCategory().getSlug() != null && filterCat.equalsIgnoreCase(a.getCategory().getSlug()))) {
                                match = true;
                            }
                        }
                        if (!match && a.getCategoryName() != null) {
                            if (filterCat.equalsIgnoreCase(a.getCategoryName())) {
                                match = true;
                            }
                        }
                        if (!match) return false;
                    }
                    if (status != null && !status.trim().isEmpty() && !"all".equalsIgnoreCase(status)) {
                        if (a.getStatus() == null || !a.getStatus().equalsIgnoreCase(status.trim())) {
                            return false;
                        }
                    }
                    return true;
                })
                .map(cultureService::toArticleResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CultureArticleResponse getArticle(String id) {
        CultureArticle article = articleRepository.findById(id)
                .orElseThrow(() -> new ContentException("NOT_FOUND", "Không tìm thấy bài viết: " + id, HttpStatus.NOT_FOUND));
        return cultureService.toArticleResponse(article);
    }

    @Transactional
    public CultureArticleResponse saveArticle(CultureArticleRequest request) {
        return saveArticle(request, null);
    }

    @Transactional
    public CultureArticleResponse saveArticle(CultureArticleRequest request, LearnerPrincipal principal) {
        String articleId = request.getId();
        if (articleId == null || articleId.trim().isEmpty() || "new".equalsIgnoreCase(articleId)) {
            articleId = "culture-" + UUID.randomUUID().toString().substring(0, 8);
        } else {
            articleId = articleId.trim().toLowerCase().replaceAll("[^a-z0-9_-]", "-");
        }

        CultureArticle article = articleRepository.findById(articleId).orElse(null);
        boolean creating = article == null;
        if (creating) {
            article = CultureArticle.builder().id(articleId).status("DRAFT").build();
        } else if (!"DRAFT".equals(article.getStatus())) {
            throw ContentException.conflict(
                    "CULTURE_NOT_EDITABLE",
                    "Chỉ bài viết DRAFT mới được chỉnh sửa.");
        }

        article.setTitle(request.getTitle());
        article.setTitleVi(request.getTitleVi() != null ? request.getTitleVi() : request.getTitle());
        article.setTitleEn(request.getTitleEn() != null ? request.getTitleEn() : request.getTitle());
        article.setSubtitle(request.getSubtitle());
        article.setSubtitleVi(request.getSubtitleVi() != null ? request.getSubtitleVi() : request.getSubtitle());
        article.setSubtitleEn(request.getSubtitleEn() != null ? request.getSubtitleEn() : request.getSubtitle());
        article.setSummary(request.getSummary());
        article.setSummaryVi(request.getSummaryVi() != null ? request.getSummaryVi() : request.getSummary());
        article.setSummaryEn(request.getSummaryEn() != null ? request.getSummaryEn() : request.getSummary());
        article.setContent(request.getContent());
        article.setContentVi(request.getContentVi() != null ? request.getContentVi() : request.getContent());
        article.setContentEn(request.getContentEn() != null ? request.getContentEn() : request.getContent());

        if (request.getCategory() != null) {
            String catParam = request.getCategory().trim();
            CultureCategory cat = categoryRepository.findById(catParam)
                    .or(() -> categoryRepository.findBySlug(catParam))
                    .or(() -> categoryRepository.findAll().stream()
                            .filter(c -> catParam.equalsIgnoreCase(c.getName())
                                    || catParam.equalsIgnoreCase(c.getNameVi())
                                    || catParam.equalsIgnoreCase(c.getNameEn())
                                    || (c.getName() != null && c.getName().toLowerCase().contains(catParam.toLowerCase())))
                            .findFirst())
                    .orElse(null);
            article.setCategory(cat);
            article.setCategoryName(cat != null ? cat.getName() : request.getCategoryName());
        }

        article.setRegion(request.getRegion() != null ? request.getRegion() : "Toàn quốc");
        article.setDestination(request.getDestination() != null ? request.getDestination() : "Toàn quốc");
        article.setDestinationId(request.getDestinationId() != null ? request.getDestinationId() : "all");
        article.setAuthor(request.getAuthor() != null ? request.getAuthor() : "Biên tập viên Hola");
        article.setAuthorRole(request.getAuthorRole());
        article.setAuthorRoleVi(request.getAuthorRoleVi());
        article.setAuthorRoleEn(request.getAuthorRoleEn());
        article.setReadTime(request.getReadTime() != null ? request.getReadTime() : "5 phút đọc");
        article.setReadTimeVi(request.getReadTimeVi() != null ? request.getReadTimeVi() : "5 phút đọc");
        article.setReadTimeEn(request.getReadTimeEn() != null ? request.getReadTimeEn() : "5 min read");
        article.setCoverImage(request.getCoverImage());
        article.setRecommendedLevel(normalizeLevel(request.getRecommendedLevel()));
        article.setTopic(trimToNull(request.getTopic()));

        String requestedStatus = request.getStatus() != null ? request.getStatus().trim().toUpperCase() : null;
        if (requestedStatus != null && !"DRAFT".equals(requestedStatus)) {
            throw ContentException.invalid(
                    "Hãy dùng thao tác gửi duyệt thay vì thay đổi trạng thái trong biểu mẫu.");
        }
        article.setStatus("DRAFT");

        article.setIsFeatured(request.getIsFeatured() != null ? request.getIsFeatured() : false);

        if ("PUBLISHED".equals(article.getStatus()) && article.getPublishedAt() == null) {
            article.setPublishedAt(LocalDateTime.now());
        }

        if (request.getUsefulPhrases() != null) {
            try {
                article.setUsefulPhrasesJson(objectMapper.writeValueAsString(request.getUsefulPhrases()));
            } catch (JsonProcessingException e) {
                log.warn("Lỗi serialize usefulPhrases", e);
            }
        }

        if (request.getRelatedArticleIds() != null) {
            try {
                article.setRelatedArticleIdsJson(objectMapper.writeValueAsString(request.getRelatedArticleIds()));
            } catch (JsonProcessingException e) {
                log.warn("Lỗi serialize relatedArticleIds", e);
            }
        }

        CultureArticle saved = articleRepository.save(article);
        auditLog.record(
                creating ? "CREATE_CULTURE_ARTICLE" : "UPDATE_CULTURE_ARTICLE",
                "/api/content/culture/articles/" + saved.getId(),
                "status=" + saved.getStatus(),
                null);
        return cultureService.toArticleResponse(saved);
    }

    @Transactional
    public CultureArticleResponse submitReview(String id) {
        CultureArticle article = findArticle(id);
        requireStatus(article, "DRAFT");
        requireLearningMetadata(article);
        return changeStatus(article, "IN_REVIEW", "SUBMIT_CULTURE_ARTICLE");
    }

    @Transactional
    public CultureArticleResponse withdrawReview(String id) {
        CultureArticle article = findArticle(id);
        requireStatus(article, "IN_REVIEW");
        return changeStatus(article, "DRAFT", "WITHDRAW_CULTURE_REVIEW");
    }

    @Transactional
    public CultureArticleResponse review(String id, ContentReviewRequest.Decision decision) {
        CultureArticle article = findArticle(id);
        requireStatus(article, "IN_REVIEW");
        if (decision == ContentReviewRequest.Decision.APPROVE) {
            requireLearningMetadata(article);
        }
        return changeStatus(
                article,
                decision == ContentReviewRequest.Decision.APPROVE ? "PUBLISHED" : "DRAFT",
                decision == ContentReviewRequest.Decision.APPROVE
                        ? "APPROVE_CULTURE_ARTICLE"
                        : "REJECT_CULTURE_ARTICLE");
    }

    @Transactional
    public CultureArticleResponse archive(String id) {
        CultureArticle article = findArticle(id);
        if ("IN_REVIEW".equals(article.getStatus())) {
            throw ContentException.conflict(
                    "CULTURE_IN_REVIEW", "Bài viết đang chờ duyệt không thể lưu trữ.");
        }
        if ("ARCHIVED".equals(article.getStatus())) return cultureService.toArticleResponse(article);
        return changeStatus(article, "ARCHIVED", "ARCHIVE_CULTURE_ARTICLE");
    }

    @Transactional
    public CultureArticleResponse restore(String id) {
        CultureArticle article = findArticle(id);
        requireStatus(article, "ARCHIVED");
        return changeStatus(article, "DRAFT", "RESTORE_CULTURE_ARTICLE");
    }

    // --- CATEGORY MANAGEMENT ---

    @Transactional(readOnly = true)
    public List<CultureCategoryResponse> getAllCategories() {
        List<CultureCategory> categories = categoryRepository.findAllByOrderByDisplayOrderAsc();
        List<CultureArticle> allArticles = articleRepository.findAll();

        return categories.stream().map(cat -> {
            long count = allArticles.stream().filter(a -> cultureService.matchesCategory(a, cat)).count();
            CultureCategoryResponse resp = cultureService.toCategoryResponse(cat);
            resp.setArticleCount(count);
            return resp;
        }).collect(Collectors.toList());
    }

    @Transactional
    public CultureCategoryResponse saveCategory(CultureCategoryRequest request) {
        String catId = request.getId();
        if (catId == null || catId.trim().isEmpty()) {
            catId = request.getSlug() != null && !request.getSlug().trim().isEmpty()
                    ? request.getSlug().trim().toLowerCase().replaceAll("[^a-z0-9_-]", "-")
                    : "cat-" + UUID.randomUUID().toString().substring(0, 8);
        }

        CultureCategory category = categoryRepository.findById(catId)
                .orElse(CultureCategory.builder().id(catId).build());

        category.setName(request.getName());
        category.setNameVi(request.getNameVi() != null ? request.getNameVi() : request.getName());
        category.setNameEn(request.getNameEn() != null ? request.getNameEn() : request.getName());
        category.setSlug(request.getSlug() != null ? request.getSlug() : catId);
        category.setIcon(request.getIcon() != null ? request.getIcon() : "🏮");
        category.setDescription(request.getDescription());
        category.setDisplayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0);

        CultureCategory saved = categoryRepository.save(category);
        auditLog.record(
                "SAVE_CULTURE_CATEGORY",
                "/api/content/culture/categories/" + saved.getId(),
                "slug=" + saved.getSlug(),
                null);
        CultureCategoryResponse resp = cultureService.toCategoryResponse(saved);
        long count = articleRepository.findAll().stream().filter(a -> cultureService.matchesCategory(a, saved)).count();
        resp.setArticleCount(count);
        return resp;
    }

    @Transactional
    public void deleteCategory(String id) {
        if (!categoryRepository.existsById(id)) {
            throw new ContentException("NOT_FOUND", "Không tìm thấy danh mục: " + id, HttpStatus.NOT_FOUND);
        }
        categoryRepository.deleteById(id);
        auditLog.record(
                "DELETE_CULTURE_CATEGORY",
                "/api/content/culture/categories/" + id,
                null,
                null);
    }

    private static String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static String normalizeLevel(String value) {
        String level = trimToNull(value);
        return level == null ? null : level.toUpperCase(java.util.Locale.ROOT);
    }

    private static void requireLearningMetadata(CultureArticle article) {
        if (trimToNull(article.getRecommendedLevel()) == null
                || trimToNull(article.getTopic()) == null) {
            throw ContentException.invalid(
                    "Cần chọn trình độ CEFR và chủ đề trước khi gửi duyệt hoặc xuất bản bài văn hóa.");
        }
    }

    private CultureArticle findArticle(String id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new ContentException(
                        "NOT_FOUND", "Không tìm thấy bài viết: " + id, HttpStatus.NOT_FOUND));
    }

    private static void requireStatus(CultureArticle article, String expected) {
        if (!expected.equals(article.getStatus())) {
            throw ContentException.conflict(
                    "CULTURE_INVALID_TRANSITION",
                    "Chỉ bài viết " + expected + " mới được thực hiện thao tác này.");
        }
    }

    private CultureArticleResponse changeStatus(
            CultureArticle article, String status, String auditAction) {
        article.setStatus(status);
        if ("PUBLISHED".equals(status) && article.getPublishedAt() == null) {
            article.setPublishedAt(LocalDateTime.now());
        }
        CultureArticle saved = articleRepository.save(article);
        auditLog.record(
                auditAction,
                "/api/culture/articles/" + saved.getId(),
                "status=" + status,
                null);
        return cultureService.toArticleResponse(saved);
    }
}
