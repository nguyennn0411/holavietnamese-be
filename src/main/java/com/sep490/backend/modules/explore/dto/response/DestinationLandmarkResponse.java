package com.sep490.backend.modules.explore.dto.response;

public record DestinationLandmarkResponse(
        Long id,
        String slug,
        String nameVi,
        String nameEn,
        String descriptionVi,
        String descriptionEn,
        String imageUrl,
        String imageAttribution,
        int displayOrder) {}
