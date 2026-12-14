package com.sep490.backend.modules.explore.dto.request;

import jakarta.validation.constraints.*;

import java.util.List;

/**
 * Dữ liệu lưu nội dung liên kết của điểm đến.
 */
public record DestinationExploreContentRequest(
        @NotNull @Size(max = 500) List<@NotNull @Positive Long> vocabularyIds,
        @NotNull @Size(max = 100)
                List<@NotBlank @Size(max = 200) @Pattern(regexp = "[A-Za-z0-9_-]+") String>
                        cultureIds,
        @NotNull @Size(max = 100) List<@NotBlank @Size(max = 100) String> scenarioIds,
        @Size(max = 200) List<@NotNull @Positive Long> lessonIds,
        @Size(max = 200) List<@NotNull @Positive Long> courseIds) {
    public DestinationExploreContentRequest(
            List<Long> vocabularyIds, List<String> cultureIds, List<String> scenarioIds) {
        this(vocabularyIds, cultureIds, scenarioIds, null, null);
    }

    public DestinationExploreContentRequest(
            List<Long> vocabularyIds,
            List<String> cultureIds,
            List<String> scenarioIds,
            List<Long> lessonIds) {
        this(vocabularyIds, cultureIds, scenarioIds, lessonIds, null);
    }
}
