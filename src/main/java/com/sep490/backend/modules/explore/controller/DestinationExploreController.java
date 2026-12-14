package com.sep490.backend.modules.explore.controller;

import com.sep490.backend.common.dto.ApiResponse;
import com.sep490.backend.common.security.ContentPermissions;
import com.sep490.backend.modules.explore.dto.request.DestinationExploreContentRequest;
import com.sep490.backend.modules.explore.dto.response.DestinationExploreContentResponse;
import com.sep490.backend.modules.explore.dto.response.RegionalVocabularyResponse;
import com.sep490.backend.modules.explore.entity.enums.VietnamRegion;
import com.sep490.backend.modules.explore.service.DestinationExploreService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API nội dung liên kết của điểm đến (xem, lưu, tìm từ vựng ứng viên).
 */
@RestController
@RequiredArgsConstructor
public class DestinationExploreController {
    private final DestinationExploreService service;

    /** Lay noi dung dia diem theo che do nguoi hoc hoac quan tri. */
    @GetMapping("/api/destinations/{id}/content")
    public ApiResponse<DestinationExploreContentResponse> content(
            @PathVariable long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) Integer size) {
        return ApiResponse.success(service.content(id, false, page, size));
    }

    /** Tim tu vung chuan va bien the theo vung mien cho giao dien lien ket diem den. */
    @PreAuthorize(ContentPermissions.EXPLORE_READ_ACCESS)
    @GetMapping({
        "/api/admin/destinations/vocabulary-candidates",
        "/api/content/destinations/vocabulary-candidates"
    })
    /** Tìm từ vựng có thể gắn vào điểm đến. */
    public ApiResponse<List<DestinationExploreContentResponse.Word>> vocabularyCandidates(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) VietnamRegion region,
            @RequestParam(defaultValue = "false") boolean regionalOnly) {
        return ApiResponse.success(service.vocabularyCandidates(keyword, region, regionalOnly));
    }

    /** Tinh lai bien the vung mien cho danh sach tu chuan khi thay doi vung mien diem den. */
    @PreAuthorize(ContentPermissions.EXPLORE_READ_ACCESS)
    @GetMapping({
        "/api/admin/destinations/vocabulary-variants",
        "/api/content/destinations/vocabulary-variants"
    })
    /** Biến thể vùng miền của các từ. */
    public ApiResponse<List<RegionalVocabularyResponse>> vocabularyVariants(
            @RequestParam(required = false) VietnamRegion region,
            @RequestParam(required = false) List<Long> vocabularyIds) {
        return ApiResponse.success(service.vocabularyVariants(vocabularyIds, region));
    }

    /** Lay noi dung lien ket de quan tri vien chinh sua. */
    @PreAuthorize(ContentPermissions.EXPLORE_READ_ACCESS)
    @GetMapping({"/api/admin/destinations/{id}/explore-content", "/api/content/destinations/{id}/explore-content"})
    public ApiResponse<DestinationExploreContentResponse> management(@PathVariable long id) {
        return ApiResponse.success(service.content(id, true));
    }

    /** Kiem tra va luu cac lien ket theo dung thu tu trong request. */
    @PreAuthorize(ContentPermissions.EXPLORE_LINK_ACCESS)
    @PutMapping({"/api/admin/destinations/{id}/explore-content", "/api/content/destinations/{id}/explore-content"})
    public ApiResponse<DestinationExploreContentResponse> save(
            @PathVariable long id, @Valid @RequestBody DestinationExploreContentRequest request) {
        return ApiResponse.success(service.save(id, request));
    }
}
