package com.sep490.backend.modules.explore.dto.response;

import com.sep490.backend.modules.explore.entity.enums.DestinationStatus;
import com.sep490.backend.modules.explore.entity.enums.VietnamRegion;

import java.time.Instant;
import java.util.List;

/**
 * Điểm đến trả về FE.
 */
public record DestinationResponse(
        Long id,
        String nameVi,
        String nameEn,
        String slug,
        VietnamRegion region,
        String shortDescriptionVi,
        String shortDescriptionEn,
        String descriptionVi,
        String descriptionEn,
        String imageUrl,
        String recommendedLevel,
        String topic,
        DestinationStatus status,
        Instant publishedAt,
        Instant archivedAt,
        Instant createdAt,
        Instant updatedAt,
        List<DestinationLandmarkResponse> landmarks,
        String editRequestStatus,
        String editRequestReason,
        Long editRequestedBy,
        Instant editRequestedAt,
        Long editRequestReviewedBy,
        String editRequestReviewNote,
        Instant editRequestReviewedAt) {

    public DestinationResponse(
            Long id,
            String nameVi,
            String nameEn,
            String slug,
            VietnamRegion region,
            String shortDescriptionVi,
            String shortDescriptionEn,
            String descriptionVi,
            String descriptionEn,
            String imageUrl,
            String recommendedLevel,
            String topic,
            DestinationStatus status,
            Instant publishedAt,
            Instant archivedAt,
            Instant createdAt,
            Instant updatedAt,
            List<DestinationLandmarkResponse> landmarks) {
        this(
                id,
                nameVi,
                nameEn,
                slug,
                region,
                shortDescriptionVi,
                shortDescriptionEn,
                descriptionVi,
                descriptionEn,
                imageUrl,
                recommendedLevel,
                topic,
                status,
                publishedAt,
                archivedAt,
                createdAt,
                updatedAt,
                landmarks,
                null,
                null,
                null,
                null,
                null,
                null,
                null);
    }

    public DestinationResponse(
            Long id,
            String nameVi,
            String nameEn,
            String slug,
            VietnamRegion region,
            String shortDescriptionVi,
            String shortDescriptionEn,
            String descriptionVi,
            String descriptionEn,
            String imageUrl,
            String recommendedLevel,
            String topic,
            DestinationStatus status,
            Instant publishedAt,
            Instant archivedAt,
            Instant createdAt,
            Instant updatedAt) {
        this(
                id,
                nameVi,
                nameEn,
                slug,
                region,
                shortDescriptionVi,
                shortDescriptionEn,
                descriptionVi,
                descriptionEn,
                imageUrl,
                recommendedLevel,
                topic,
                status,
                publishedAt,
                archivedAt,
                createdAt,
                updatedAt,
                List.of());
    }
}
