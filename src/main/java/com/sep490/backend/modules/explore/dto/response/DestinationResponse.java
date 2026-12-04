package com.sep490.backend.modules.explore.dto.response;

import com.sep490.backend.modules.explore.entity.enums.DestinationStatus;
import com.sep490.backend.modules.explore.entity.enums.VietnamRegion;

import java.time.Instant;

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
        Instant updatedAt) {}
