package com.sep490.backend.modules.culture.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.common.audit.AuditLogPort;
import com.sep490.backend.common.dto.request.ContentReviewRequest;
import com.sep490.backend.common.exception.ContentException;
import com.sep490.backend.common.notification.NotificationEventCode;
import com.sep490.backend.common.notification.NotificationMessage;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.common.notification.NotificationType;
import com.sep490.backend.common.security.LearnerPrincipal;
import org.springframework.http.HttpStatus;
import com.sep490.backend.modules.culture.dto.request.CultureArticleRequest;
import com.sep490.backend.modules.culture.dto.request.CultureCategoryRequest;
import com.sep490.backend.modules.culture.dto.response.CultureArticleResponse;
import com.sep490.backend.modules.culture.dto.response.CultureCategoryResponse;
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
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Nghiệp vụ quản trị văn hóa: bài viết (vòng đời duyệt) và danh mục.
 */
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class CultureManagementService {

    CultureArticleRepository articleRepository;
    CultureCategoryRepository categoryRepository;
    CultureArticleComparisonRepository comparisonRepository;
    AiScenarioRepository scenarioRepository;
    CultureService cultureService;
    ObjectMapper objectMapper;
    AuditLogPort auditLog;
    NotificationPort notifications;

    /** Danh sách bài (lọc). */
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
                .map(this::toManagementResponse)
                .collect(Collectors.toList());
    }

    /** Chi tiết bài. */
    @Transactional(readOnly = true)
    public CultureArticleResponse getArticle(String id) {
        CultureArticle article = articleRepository.findById(id)
                .orElseThrow(() -> new ContentException("NOT_FOUND", "Không tìm thấy bài viết: " + id, HttpStatus.NOT_FOUND));
        CultureArticleResponse response = toManagementResponse(article);
        response.setCulturalComparisons(cultureService.getCulturalComparisons(article.getId(), false));
        return response;
    }

    @Transactional
    public CultureArticleResponse saveArticle(CultureArticleRequest request) {
        return saveArticle(request, null);
    }

    /** Lưu bài (kiểm tra quyền). */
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
        // Same rule as AI scenarios: only DRAFT or REJECTED (needs revision) articles are editable.
        String keptStatus = creating ? "DRAFT" : article.getStatus();
        if (creating) {
            article = CultureArticle.builder()
                    .id(articleId)
                    .status("DRAFT")
                    .createdBy(principal != null ? principal.id() : null)
                    .build();
        } else {
            if (!"DRAFT".equals(keptStatus) && !"REJECTED".equals(keptStatus)) {
                throw ContentException.conflict(
                        "CULTURE_NOT_EDITABLE",
                        "Chỉ bài viết Bản nháp (DRAFT) hoặc Cần chỉnh sửa (REJECTED) mới được chỉnh sửa. Bài đã xuất bản cần gửi yêu cầu chỉnh sửa cho Admin.");
            }
            requireOwner(article, principal, "Bạn chỉ có thể chỉnh sửa bài viết văn hóa do mình tạo.");
            if (article.getCreatedBy() == null && principal != null) {
                article.setCreatedBy(principal.id());
            }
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
        if (request.getCoverImageAttributionVi() != null) {
            article.setCoverImageAttributionVi(request.getCoverImageAttributionVi());
        }
        if (request.getCoverImageAttributionEn() != null) {
            article.setCoverImageAttributionEn(request.getCoverImageAttributionEn());
        }
        if (request.getPrimaryScenarioId() != null) {
            String scenarioId = request.getPrimaryScenarioId().trim();
            if (scenarioId.length() > 100 || (!scenarioId.isEmpty() && !scenarioRepository.existsById(scenarioId))) {
                throw ContentException.invalid("Kịch bản AI liên kết không hợp lệ.");
            }
            article.setPrimaryScenarioId(scenarioId.isEmpty() ? null : scenarioId);
        }
        article.setRecommendedLevel(normalizeLevel(request.getRecommendedLevel()));
        article.setTopic(trimToNull(request.getTopic()));

        String requestedStatus = request.getStatus() != null ? request.getStatus().trim().toUpperCase() : null;
        if (requestedStatus != null && !"DRAFT".equals(requestedStatus) && !"REJECTED".equals(requestedStatus)) {
            throw ContentException.invalid(
                    "Hãy dùng thao tác gửi duyệt thay vì thay đổi trạng thái trong biểu mẫu.");
        }
        // A REJECTED article keeps its status (and the Admin note) until it is submitted again.
        article.setStatus("REJECTED".equals(keptStatus) ? "REJECTED" : "DRAFT");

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
        if (request.getCulturalComparisons() != null) {
            syncCulturalComparisons(saved.getId(), request.getCulturalComparisons());
        }
        auditLog.record(
                creating ? "CREATE_CULTURE_ARTICLE" : "UPDATE_CULTURE_ARTICLE",
                "/api/content/culture/articles/" + saved.getId(),
                "status=" + saved.getStatus(),
                null);
        CultureArticleResponse response = toManagementResponse(saved);
        response.setCulturalComparisons(cultureService.getCulturalComparisons(saved.getId(), false));
        return response;
    }

    private void syncCulturalComparisons(
            String articleId, List<CultureArticleRequest.CulturalComparisonRequest> requests) {
        java.util.Set<String> seenTargets = new java.util.HashSet<>();
        java.util.List<CultureArticleComparison> toSave = new java.util.ArrayList<>(requests.size());
        for (int i = 0; i < requests.size(); i++) {
            CultureArticleRequest.CulturalComparisonRequest item = requests.get(i);
            if (item == null || trimToNull(item.comparedArticleId()) == null) {
                throw ContentException.invalid("ID bài viết so sánh không được để trống.");
            }
            String targetId = item.comparedArticleId().trim();
            if (articleId.equals(targetId)) {
                throw ContentException.invalid("Không thể so sánh bài viết với chính nó.");
            }
            if (!seenTargets.add(targetId)) {
                throw ContentException.invalid("Danh sách so sánh văn hóa bị trùng bài viết: " + targetId);
            }
            if (!articleRepository.existsById(targetId)) {
                throw ContentException.invalid("Không tìm thấy bài viết văn hóa để so sánh: " + targetId);
            }
            int order =
                    (item.displayOrder() != null && item.displayOrder() > 0)
                            ? item.displayOrder()
                            : (i + 1);
            toSave.add(
                    CultureArticleComparison.builder()
                            .articleId(articleId)
                            .comparedArticleId(targetId)
                            .topicVi(trimToNull(item.topicVi()))
                            .topicEn(trimToNull(item.topicEn()))
                            .noteVi(trimToNull(item.noteVi()))
                            .noteEn(trimToNull(item.noteEn()))
                            .displayOrder(order)
                            .build());
        }
        comparisonRepository.deleteByArticleId(articleId);
        comparisonRepository.flush();
        if (!toSave.isEmpty()) {
            comparisonRepository.saveAllAndFlush(toSave);
        }
    }

    @Transactional
    public CultureArticleResponse submitReview(String id) {
        return submitReview(id, null);
    }

    /** Gửi duyệt. */
    @Transactional
    public CultureArticleResponse submitReview(String id, LearnerPrincipal actor) {
        CultureArticle article = findArticle(id);
        if (!"DRAFT".equals(article.getStatus()) && !"REJECTED".equals(article.getStatus())) {
            throw ContentException.conflict(
                    "CULTURE_INVALID_TRANSITION",
                    "Chỉ bài viết Bản nháp hoặc Cần chỉnh sửa mới có thể gửi duyệt.");
        }
        requireOwner(article, actor, "Bạn chỉ có thể gửi duyệt bài viết văn hóa do mình tạo.");
        requireLearningMetadata(article);

        if (article.getCreatedBy() == null && actor != null) article.setCreatedBy(actor.id());
        article.setSubmittedBy(actor != null ? actor.id() : article.getCreatedBy());
        article.setSubmittedAt(LocalDateTime.now());
        article.setReviewedBy(null);
        article.setReviewedAt(null);
        article.setReviewNote(null);
        article.setEditRequestStatus(null);
        article.setEditRequestReason(null);
        article.setEditRequestReviewNote(null);
        CultureArticleResponse response = changeStatus(article, "IN_REVIEW", "SUBMIT_CULTURE_ARTICLE");

        notifications.sendToRole("ADMIN", NotificationMessage.mandatory(
                "Bài viết văn hóa mới đang chờ duyệt",
                "Bài viết văn hóa \"" + displayTitle(article) + "\" vừa được gửi để phê duyệt.",
                NotificationType.CONTENT_REVIEW,
                "/admin/culture/" + article.getId()).withEnglish(
                "New culture article awaiting review",
                "The culture article \"" + displayTitle(article) + "\" was submitted for approval.")
                .withEvent(NotificationEventCode.CONTENT_REVIEW_SUBMITTED));
        return response;
    }

    /** Rút lại yêu cầu duyệt. */
    @Transactional
    public CultureArticleResponse withdrawReview(String id) {
        CultureArticle article = findArticle(id);
        requireStatus(article, "IN_REVIEW");
        return changeStatus(article, "DRAFT", "WITHDRAW_CULTURE_REVIEW");
    }

    /** Duyệt bài. */
    @Transactional
    public CultureArticleResponse review(String id, ContentReviewRequest.Decision decision) {
        return review(id, decision == null ? null : decision.name(), null, null);
    }

    /**
     * Admin decision on an article in review. APPROVE publishes it; REJECT requires a note and moves
     * it to REJECTED ("Cần chỉnh sửa") so the Content Creator sees what to fix.
     */
    @Transactional
    public CultureArticleResponse review(String id, String decision, String note, LearnerPrincipal actor) {
        CultureArticle article = findArticle(id);
        requireStatus(article, "IN_REVIEW");

        String normalized = decision != null ? decision.trim().toUpperCase(java.util.Locale.ROOT) : "";
        String cleanNote = trimToNull(note);
        boolean approved;
        if ("APPROVE".equals(normalized)) {
            requireLearningMetadata(article);
            approved = true;
        } else if ("REJECT".equals(normalized)) {
            if (cleanNote == null) {
                throw ContentException.invalid("Vui lòng nhập nhận xét cần chỉnh sửa khi từ chối bài viết.");
            }
            approved = false;
        } else {
            throw ContentException.invalid("Quyết định kiểm duyệt phải là APPROVE hoặc REJECT.");
        }

        article.setReviewedBy(actor != null ? actor.id() : null);
        article.setReviewedAt(LocalDateTime.now());
        article.setReviewNote(cleanNote);
        CultureArticleResponse response = changeStatus(
                article,
                approved ? "PUBLISHED" : "REJECTED",
                approved ? "APPROVE_CULTURE_ARTICLE" : "REJECT_CULTURE_ARTICLE");

        Long recipientId = article.getSubmittedBy() != null ? article.getSubmittedBy() : article.getCreatedBy();
        if (recipientId != null) {
            notifications.send(recipientId, NotificationMessage.mandatory(
                    approved ? "Bài viết văn hóa đã được phê duyệt" : "Bài viết văn hóa cần chỉnh sửa",
                    approved
                            ? "Bài viết \"" + displayTitle(article) + "\" đã được phê duyệt và xuất bản cho học viên."
                            : "Bài viết \"" + displayTitle(article) + "\" cần chỉnh sửa. Phản hồi: " + cleanNote,
                    NotificationType.CONTENT_REVIEW,
                    "/content/culture/" + article.getId()).withEnglish(
                    approved ? "Culture article approved" : "Culture article needs changes",
                    approved
                            ? "The article \"" + displayTitle(article) + "\" was approved and published for learners."
                            : "The article \"" + displayTitle(article) + "\" needs changes. Feedback: " + cleanNote)
                    .withEvent(NotificationEventCode.CONTENT_REVIEW_DECISION));
        }
        return response;
    }

    /** Content Creator asks Admin to reopen a published article for editing. It stays live meanwhile. */
    @Transactional
    public CultureArticleResponse requestEdit(String id, String reason, LearnerPrincipal actor) {
        String cleanReason = trimToNull(reason);
        if (cleanReason == null) {
            throw ContentException.invalid("Vui lòng nhập lý do cần chỉnh sửa bài viết.");
        }
        CultureArticle article = findArticle(id);
        requireOwner(article, actor, "Bạn chỉ có thể yêu cầu chỉnh sửa bài viết văn hóa do mình phụ trách.");
        if (!"PUBLISHED".equals(article.getStatus())) {
            throw ContentException.conflict(
                    "CULTURE_NOT_PUBLISHED",
                    "Chỉ bài viết đã xuất bản mới cần gửi yêu cầu mở chỉnh sửa.");
        }
        if ("PENDING".equals(article.getEditRequestStatus())) {
            throw ContentException.conflict(
                    "EDIT_REQUEST_PENDING",
                    "Yêu cầu mở chỉnh sửa của bài viết này đang chờ Admin duyệt.");
        }

        article.setEditRequestStatus("PENDING");
        article.setEditRequestReason(cleanReason);
        article.setEditRequestedBy(actor != null ? actor.id() : null);
        article.setEditRequestedAt(LocalDateTime.now());
        article.setEditRequestReviewedBy(null);
        article.setEditRequestReviewNote(null);
        article.setEditRequestReviewedAt(null);
        CultureArticle saved = articleRepository.save(article);
        auditLog.record("REQUEST_EDIT_CULTURE_ARTICLE", "/api/culture/articles/" + saved.getId(), "reason=" + cleanReason, null);

        notifications.sendToRole("ADMIN", NotificationMessage.mandatory(
                "Yêu cầu chỉnh sửa bài viết văn hóa đã xuất bản",
                "Content Creator yêu cầu mở chỉnh sửa bài viết \"" + displayTitle(saved) + "\". Lý do: " + cleanReason,
                NotificationType.CONTENT_REVIEW,
                "/admin/culture/" + saved.getId()).withEnglish(
                "Edit request for a published culture article",
                "A Content Creator asked to edit the article \"" + displayTitle(saved) + "\". Reason: " + cleanReason)
                .withEvent(NotificationEventCode.CONTENT_REVIEW_EDIT_REQUEST));
        return toManagementResponse(saved);
    }

    /** Admin approves (article goes back to DRAFT for editing) or rejects (note required) an edit request. */
    @Transactional
    public CultureArticleResponse reviewEditRequest(String id, String decision, String note, LearnerPrincipal actor) {
        CultureArticle article = findArticle(id);
        if (!"PUBLISHED".equals(article.getStatus())) {
            throw ContentException.conflict("CULTURE_NOT_PUBLISHED", "Bài viết này không còn ở trạng thái đã xuất bản.");
        }
        if (!"PENDING".equals(article.getEditRequestStatus())) {
            throw ContentException.conflict(
                    "EDIT_REQUEST_NOT_PENDING",
                    "Không có yêu cầu mở chỉnh sửa nào đang chờ duyệt cho bài viết này.");
        }

        String normalized = decision != null ? decision.trim().toUpperCase(java.util.Locale.ROOT) : "";
        String cleanNote = trimToNull(note);
        boolean approved;
        if ("APPROVE".equals(normalized)) {
            article.setEditRequestStatus("APPROVED");
            article.setStatus("DRAFT");
            if (article.getCreatedBy() == null && article.getEditRequestedBy() != null) {
                article.setCreatedBy(article.getEditRequestedBy());
            }
            approved = true;
        } else if ("REJECT".equals(normalized)) {
            if (cleanNote == null) {
                throw ContentException.invalid("Vui lòng nhập phản hồi khi từ chối yêu cầu chỉnh sửa.");
            }
            article.setEditRequestStatus("REJECTED");
            approved = false;
        } else {
            throw ContentException.invalid("Quyết định phải là APPROVE hoặc REJECT.");
        }

        article.setEditRequestReviewedBy(actor != null ? actor.id() : null);
        article.setEditRequestReviewNote(cleanNote);
        article.setEditRequestReviewedAt(LocalDateTime.now());
        CultureArticle saved = articleRepository.save(article);
        auditLog.record(
                approved ? "APPROVE_CULTURE_EDIT_REQUEST" : "REJECT_CULTURE_EDIT_REQUEST",
                "/api/culture/articles/" + saved.getId(),
                "status=" + saved.getStatus(),
                null);

        Long recipientId = saved.getEditRequestedBy() != null ? saved.getEditRequestedBy() : saved.getCreatedBy();
        if (recipientId != null) {
            notifications.send(recipientId, NotificationMessage.mandatory(
                    approved ? "Đã mở quyền chỉnh sửa bài viết văn hóa" : "Yêu cầu chỉnh sửa bài viết văn hóa bị từ chối",
                    approved
                            ? "Yêu cầu chỉnh sửa bài viết \"" + displayTitle(saved) + "\" đã được duyệt. Bài viết đã chuyển về Bản nháp để bạn chỉnh sửa và gửi duyệt lại."
                            : "Yêu cầu chỉnh sửa bài viết \"" + displayTitle(saved) + "\" đã bị từ chối. Phản hồi: " + cleanNote,
                    NotificationType.CONTENT_REVIEW,
                    "/content/culture/" + saved.getId()).withEnglish(
                    approved ? "Culture article editing unlocked" : "Culture article edit request rejected",
                    approved
                            ? "Your edit request for the article \"" + displayTitle(saved) + "\" was approved. The article is back in Draft so you can edit it and resubmit it for review."
                            : "Your edit request for the article \"" + displayTitle(saved) + "\" was rejected. Feedback: " + cleanNote)
                    .withEvent(NotificationEventCode.CONTENT_REVIEW_EDIT_DECISION));
        }
        return toManagementResponse(saved);
    }

    /** Lưu trữ bài. */
    @Transactional
    public CultureArticleResponse archive(String id) {
        CultureArticle article = findArticle(id);
        if ("IN_REVIEW".equals(article.getStatus())) {
            throw ContentException.conflict(
                    "CULTURE_IN_REVIEW", "Bài viết đang chờ duyệt không thể lưu trữ.");
        }
        if ("ARCHIVED".equals(article.getStatus())) return toManagementResponse(article);
        return changeStatus(article, "ARCHIVED", "ARCHIVE_CULTURE_ARTICLE");
    }

    /** Restores an archived article: back to published if it had been published before, otherwise draft. */
    @Transactional
    public CultureArticleResponse restore(String id) {
        CultureArticle article = findArticle(id);
        requireStatus(article, "ARCHIVED");
        return changeStatus(
                article,
                article.getPublishedAt() != null ? "PUBLISHED" : "DRAFT",
                "RESTORE_CULTURE_ARTICLE");
    }

    // --- CATEGORY MANAGEMENT ---

    /** Danh sách danh mục. */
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

    /** Lưu danh mục. */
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

    /** Xóa danh mục. */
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
        return toManagementResponse(saved);
    }

    /** Learner-facing response plus the review fields only the back office should see. */
    private CultureArticleResponse toManagementResponse(CultureArticle a) {
        CultureArticleResponse response = cultureService.toArticleResponse(a);
        response.setCreatedBy(a.getCreatedBy());
        response.setReviewNote(a.getReviewNote());
        response.setReviewedAt(a.getReviewedAt());
        response.setSubmittedAt(a.getSubmittedAt());
        response.setEditRequestStatus(a.getEditRequestStatus());
        response.setEditRequestReason(a.getEditRequestReason());
        response.setEditRequestedAt(a.getEditRequestedAt());
        response.setEditRequestReviewNote(a.getEditRequestReviewNote());
        response.setEditRequestReviewedAt(a.getEditRequestReviewedAt());
        return response;
    }

    /** Content Creators may only act on their own articles; legacy articles without an owner are open. */
    private static void requireOwner(CultureArticle article, LearnerPrincipal actor, String message) {
        if (actor == null || article.getCreatedBy() == null || "ADMIN".equals(actor.role())) return;
        if (!java.util.Objects.equals(article.getCreatedBy(), actor.id())) {
            throw ContentException.forbidden("CULTURE_NOT_OWNED", message);
        }
    }

    private static String displayTitle(CultureArticle article) {
        return article.getTitleVi() != null && !article.getTitleVi().isBlank() ? article.getTitleVi() : article.getTitle();
    }
}
