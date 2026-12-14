package com.sep490.backend.modules.culture.controller.management;

import com.sep490.backend.common.dto.ApiResponse;
import com.sep490.backend.common.security.ContentPermissions;
import com.sep490.backend.common.security.LearnerPrincipal;
import com.sep490.backend.modules.culture.dto.request.CultureArticleRequest;
import com.sep490.backend.modules.culture.dto.request.CultureCategoryRequest;
import com.sep490.backend.modules.culture.dto.response.CultureArticleResponse;
import com.sep490.backend.modules.culture.dto.response.CultureCategoryResponse;
import com.sep490.backend.modules.culture.service.CultureManagementService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * API quản trị văn hóa: bài viết (soạn, duyệt, lưu trữ, khôi phục) và danh mục.
 */
@RestController
@RequestMapping({"/api/admin/culture", "/api/content/culture"})
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CultureManagementController {

    CultureManagementService CultureManagementService;

    // --- ARTICLES ---

    /** Danh sách bài viết. */
    @GetMapping("/articles")
    @PreAuthorize(ContentPermissions.CULTURE_READ_ACCESS)
    public ApiResponse<List<CultureArticleResponse>> getAllArticles(
            @RequestParam(required = false) String search,
            @RequestParam(required = false, defaultValue = "all") String category,
            @RequestParam(required = false, defaultValue = "all") String status
    ) {
        return ApiResponse.<List<CultureArticleResponse>>builder()
                .result(CultureManagementService.getAllArticles(search, category, status))
                .build();
    }

    /** Chi tiết bài. */
    @GetMapping("/articles/{id}")
    @PreAuthorize(ContentPermissions.CULTURE_READ_ACCESS)
    public ApiResponse<CultureArticleResponse> getArticle(@PathVariable String id) {
        return ApiResponse.<CultureArticleResponse>builder()
                .result(CultureManagementService.getArticle(id))
                .build();
    }

    /** Tạo bài. */
    @PostMapping("/articles")
    @PreAuthorize(ContentPermissions.CULTURE_WRITE_ACCESS)
    public ApiResponse<CultureArticleResponse> createArticle(
            @Valid @RequestBody CultureArticleRequest request,
            @AuthenticationPrincipal LearnerPrincipal principal
    ) {
        CultureArticleResponse response = CultureManagementService.saveArticle(request, principal);
        return ApiResponse.<CultureArticleResponse>builder()
                .result(response)
                .message("Lưu bài viết văn hóa thành công")
                .build();
    }

    /** Sửa bài. */
    @PutMapping("/articles/{id}")
    @PreAuthorize(ContentPermissions.CULTURE_WRITE_ACCESS)
    public ApiResponse<CultureArticleResponse> updateArticle(
            @PathVariable String id,
            @Valid @RequestBody CultureArticleRequest request,
            @AuthenticationPrincipal LearnerPrincipal principal
    ) {
        request.setId(id);
        CultureArticleResponse response = CultureManagementService.saveArticle(request, principal);
        return ApiResponse.<CultureArticleResponse>builder()
                .result(response)
                .message("Cập nhật bài viết văn hóa thành công")
                .build();
    }

    /** Gửi duyệt. */
    @PostMapping("/articles/{id}/submit-review")
    @PreAuthorize(ContentPermissions.CULTURE_WRITE_ACCESS)
    public ApiResponse<CultureArticleResponse> submitReview(
            @PathVariable String id,
            @AuthenticationPrincipal LearnerPrincipal principal
    ) {
        CultureArticleResponse response = CultureManagementService.submitReview(id, principal);
        return ApiResponse.<CultureArticleResponse>builder()
                .result(response)
                .message("Đã gửi bài viết văn hóa đi duyệt")
                .build();
    }

    /** Rút lại yêu cầu duyệt. */
    @PostMapping("/articles/{id}/withdraw-review")
    @PreAuthorize(ContentPermissions.CULTURE_WRITE_ACCESS)
    public ApiResponse<CultureArticleResponse> withdrawReview(@PathVariable String id) {
        return ApiResponse.success(CultureManagementService.withdrawReview(id));
    }

    /** Body: {"decision": "APPROVE" | "REJECT", "note": "..."}; a note is required to reject. */
    @PostMapping("/articles/{id}/review")
    @PreAuthorize(ContentPermissions.CULTURE_REVIEW_ACCESS)
    public ApiResponse<CultureArticleResponse> review(
            @PathVariable String id,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal LearnerPrincipal principal
    ) {
        String decision = body != null ? body.getOrDefault("decision", "") : "";
        String note = body != null ? body.get("note") : null;
        return ApiResponse.<CultureArticleResponse>builder()
                .result(CultureManagementService.review(id, decision, note, principal))
                .message("APPROVE".equalsIgnoreCase(decision)
                        ? "Đã phê duyệt và xuất bản bài viết văn hóa"
                        : "Đã gửi yêu cầu chỉnh sửa cho Content Creator")
                .build();
    }

    /** Yêu cầu sửa bài đã xuất bản. */
    @PostMapping("/articles/{id}/edit-request")
    @PreAuthorize(ContentPermissions.CULTURE_WRITE_ACCESS)
    public ApiResponse<CultureArticleResponse> requestEdit(
            @PathVariable String id,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal LearnerPrincipal principal
    ) {
        String reason = body != null ? body.get("reason") : null;
        return ApiResponse.<CultureArticleResponse>builder()
                .result(CultureManagementService.requestEdit(id, reason, principal))
                .message("Đã gửi yêu cầu mở chỉnh sửa cho Admin")
                .build();
    }

    /** Duyệt yêu cầu sửa. */
    @PostMapping("/articles/{id}/edit-request/review")
    @PreAuthorize(ContentPermissions.CULTURE_REVIEW_ACCESS)
    public ApiResponse<CultureArticleResponse> reviewEditRequest(
            @PathVariable String id,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal LearnerPrincipal principal
    ) {
        String decision = body != null ? body.getOrDefault("decision", "") : "";
        String note = body != null ? body.get("note") : null;
        return ApiResponse.<CultureArticleResponse>builder()
                .result(CultureManagementService.reviewEditRequest(id, decision, note, principal))
                .message("APPROVE".equalsIgnoreCase(decision)
                        ? "Đã duyệt và mở khóa bài viết về Bản nháp"
                        : "Đã từ chối yêu cầu mở chỉnh sửa")
                .build();
    }

    /** Lưu trữ. */
    @PostMapping("/articles/{id}/archive")
    @PreAuthorize(ContentPermissions.CULTURE_WRITE_ACCESS + " or " + ContentPermissions.CULTURE_REVIEW_ACCESS)
    public ApiResponse<CultureArticleResponse> archive(@PathVariable String id) {
        return ApiResponse.<CultureArticleResponse>builder()
                .result(CultureManagementService.archive(id))
                .message("Đã lưu trữ bài viết văn hóa")
                .build();
    }

    /** Khôi phục. */
    @PostMapping("/articles/{id}/restore")
    @PreAuthorize(ContentPermissions.CULTURE_WRITE_ACCESS + " or " + ContentPermissions.CULTURE_REVIEW_ACCESS)
    public ApiResponse<CultureArticleResponse> restore(@PathVariable String id) {
        return ApiResponse.success(CultureManagementService.restore(id));
    }

    // --- CATEGORIES ---

    /** --- Danh mục --- */
    @GetMapping("/categories")
    @PreAuthorize(ContentPermissions.CULTURE_READ_ACCESS)
    public ApiResponse<List<CultureCategoryResponse>> getAllCategories() {
        return ApiResponse.<List<CultureCategoryResponse>>builder()
                .result(CultureManagementService.getAllCategories())
                .build();
    }

    @PostMapping("/categories")
    @PreAuthorize(ContentPermissions.CULTURE_WRITE_ACCESS)
    public ApiResponse<CultureCategoryResponse> createCategory(@Valid @RequestBody CultureCategoryRequest request) {
        CultureCategoryResponse response = CultureManagementService.saveCategory(request);
        return ApiResponse.<CultureCategoryResponse>builder()
                .result(response)
                .message("Thêm danh mục văn hóa thành công")
                .build();
    }

    @PutMapping("/categories/{id}")
    @PreAuthorize(ContentPermissions.CULTURE_WRITE_ACCESS)
    public ApiResponse<CultureCategoryResponse> updateCategory(
            @PathVariable String id,
            @Valid @RequestBody CultureCategoryRequest request
    ) {
        request.setId(id);
        CultureCategoryResponse response = CultureManagementService.saveCategory(request);
        return ApiResponse.<CultureCategoryResponse>builder()
                .result(response)
                .message("Cập nhật danh mục thành công")
                .build();
    }

    @DeleteMapping("/categories/{id}")
    @PreAuthorize(ContentPermissions.CULTURE_WRITE_ACCESS)
    public ApiResponse<Void> deleteCategory(@PathVariable String id) {
        CultureManagementService.deleteCategory(id);
        return ApiResponse.<Void>builder()
                .message("Đã xóa danh mục văn hóa")
                .build();
    }
}
