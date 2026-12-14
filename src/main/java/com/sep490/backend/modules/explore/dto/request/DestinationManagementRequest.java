package com.sep490.backend.modules.explore.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Dữ liệu lưu toàn bộ điểm đến (thông tin, nội dung liên kết, địa danh).
 */
public record DestinationManagementRequest(
        @Valid @NotNull DestinationRequest destination,
        @Valid @NotNull DestinationExploreContentRequest exploreContent,
        List<@Valid DestinationLandmarkRequest> landmarks) {

    public DestinationManagementRequest(
            DestinationRequest destination, DestinationExploreContentRequest exploreContent) {
        this(destination, exploreContent, null);
    }
}
