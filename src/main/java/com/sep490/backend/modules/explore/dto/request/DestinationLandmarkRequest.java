package com.sep490.backend.modules.explore.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Dữ liệu một địa danh.
 */
public record DestinationLandmarkRequest(
        Long id,
        @Size(max = 180) String slug,
        @NotBlank(message = "Tên địa danh tiếng Việt không được để trống.")
                @Size(max = 255)
                String nameVi,
        @NotBlank(message = "Tên địa danh tiếng Anh không được để trống.")
                @Size(max = 255)
                String nameEn,
        String descriptionVi,
        String descriptionEn,
        @Size(max = 2048) String imageUrl,
        @Size(max = 500) String imageAttribution,
        Integer displayOrder) {}
