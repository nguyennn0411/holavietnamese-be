package com.sep490.backend.modules.culture.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Bài văn hóa trả về FE.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CultureArticleResponse {
    private String id;
    private String title;
    private String titleVi;
    private String titleEn;
    private String subtitle;
    private String subtitleVi;
    private String subtitleEn;
    private String summary;
    private String summaryVi;
    private String summaryEn;
    private String content;
    private String contentVi;
    private String contentEn;

    private String category;
    private String categoryName;
    private String categoryNameVi;
    private String categoryNameEn;

    private String region;
    private String destination;
    private String destinationId;
    private String destinationName;
    private String destinationNameVi;
    private String destinationNameEn;

    private String author;
    private String authorRole;
    private String authorRoleVi;
    private String authorRoleEn;

    private String readTime;
    private String readTimeVi;
    private String readTimeEn;

    private String coverImage;
    private String coverImageAttributionVi;
    private String coverImageAttributionEn;
    private String primaryScenarioId;
    private PrimaryScenario primaryScenario;
    private List<LinkedDestination> linkedDestinations;
    private String recommendedLevel;
    private String topic;
    private String status;
    private Boolean isFeatured;
    private Long views;
    private LocalDateTime publishedAt;
    private String publishedDate;

    private List<UsefulPhraseResponse> usefulPhrases;
    private List<String> relatedArticleIds;
    private List<CultureArticleResponse> relatedArticles;
    private List<CulturalComparison> culturalComparisons;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Review governance: filled only by the management (back-office) API, never for learners.
    private Long createdBy;
    private String reviewNote;
    private LocalDateTime reviewedAt;
    private LocalDateTime submittedAt;
    private String editRequestStatus;
    private String editRequestReason;
    private LocalDateTime editRequestedAt;
    private String editRequestReviewNote;
    private LocalDateTime editRequestReviewedAt;

    /** Kịch bản AI chính gắn với bài. */
    public record PrimaryScenario(String id, String titleVi, String titleEn,
                                  String level, String thumbnail, String status) {}

    /** Điểm đến liên kết. */
    public record LinkedDestination(Long id, String slug, String nameVi,
                                    String nameEn, String region) {}

    /** Mục so sánh văn hóa. */
    public record CulturalComparison(
            String articleId,
            String titleVi,
            String titleEn,
            String coverImage,
            String categoryNameVi,
            String categoryNameEn,
            String topicVi,
            String topicEn,
            String noteVi,
            String noteEn,
            int displayOrder) {}
}
