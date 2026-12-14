package com.sep490.backend.modules.explore.dto.request;

import com.sep490.backend.modules.explore.entity.enums.DestinationStatus;
import com.sep490.backend.modules.explore.entity.enums.VietnamRegion;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Dữ liệu thông tin điểm đến.
 */
public record DestinationRequest(
        @NotBlank @Size(max = 150) String nameVi,
        @NotBlank @Size(max = 150) String nameEn,
        @NotBlank @Size(max = 180) String slug,
        @NotNull VietnamRegion region,
        @Size(max = 500) String shortDescriptionVi,
        @Size(max = 500) String shortDescriptionEn,
        String descriptionVi,
        String descriptionEn,
        @Size(max = 2048) String imageUrl,
        @jakarta.validation.constraints.Pattern(
                        regexp = "^(A1|A2|B1|B2|C1|C2)?$",
                        message = "Trình độ phải là A1, A2, B1, B2, C1 hoặc C2")
                String recommendedLevel,
        @jakarta.validation.constraints.Pattern(
                        regexp = "^(FOOD|TRAVEL|DAILY_LIFE|WORK|FAMILY|CULTURE|HISTORY|EDUCATION|TRANSPORTATION|SHOPPING)?$",
                        message = "Chủ đề không hợp lệ")
                String topic,
        DestinationStatus status) {
    public DestinationRequest(
            String nameVi,
            String nameEn,
            String slug,
            VietnamRegion region,
            String shortDescriptionVi,
            String shortDescriptionEn,
            String descriptionVi,
            String descriptionEn,
            String imageUrl,
            DestinationStatus status) {
        this(
                nameVi,
                nameEn,
                slug,
                region,
                shortDescriptionVi,
                shortDescriptionEn,
                descriptionVi,
                descriptionEn,
                imageUrl,
                null,
                null,
                status);
    }
}
