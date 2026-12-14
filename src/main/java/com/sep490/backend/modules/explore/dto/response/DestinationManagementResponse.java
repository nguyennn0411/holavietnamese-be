package com.sep490.backend.modules.explore.dto.response;

import java.util.List;

/**
 * Toàn bộ dữ liệu điểm đến cho trang quản trị.
 */
public record DestinationManagementResponse(
        DestinationResponse destination,
        DestinationExploreContentResponse exploreContent,
        List<DestinationLandmarkResponse> landmarks) {

    public DestinationManagementResponse(
            DestinationResponse destination, DestinationExploreContentResponse exploreContent) {
        this(destination, exploreContent, List.of());
    }
}
