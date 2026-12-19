package com.sep490.backend.modules.explore.controller.management;

import com.sep490.backend.common.dto.ApiResponse;
import com.sep490.backend.common.dto.request.ContentReviewRequest;
import com.sep490.backend.common.security.ContentPermissions;
import com.sep490.backend.common.security.LearnerPrincipal;
import com.sep490.backend.modules.explore.dto.request.RegionalVocabularyRequest;
import com.sep490.backend.modules.explore.dto.response.RegionalVocabularyResponse;
import com.sep490.backend.modules.explore.entity.enums.VietnamRegion;
import com.sep490.backend.modules.explore.service.RegionalVocabularyManagementService;
import com.sep490.backend.modules.vocabulary.entity.enums.VocabularyStatus;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * API quản trị từ vựng vùng miền: tạo, sửa, duyệt, lưu trữ.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping({"/api/admin/regional-language", "/api/content/regional-language"})
public class RegionalVocabularyManagementController {
    private final RegionalVocabularyManagementService service;

    public ApiResponse<Page<RegionalVocabularyResponse>> list(
            String keyword,
            VietnamRegion region,
            Long vocabularyId,
            VocabularyStatus status,
            int page,
            int size) {
        return list(keyword, region, vocabularyId, status, null, page, size);
    }

    /** Lay danh sach theo bo loc cua nguoi dung. */
    @PreAuthorize(ContentPermissions.VOCABULARY_READ_ACCESS)
    @GetMapping
    public ApiResponse<Page<RegionalVocabularyResponse>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) VietnamRegion region,
            @RequestParam(required = false) Long vocabularyId,
            @RequestParam(required = false) VocabularyStatus status,
            @RequestParam(required = false) String editRequestStatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(
                service.searchPage(
                        keyword, region, vocabularyId, status, editRequestStatus, page, size));
    }

    /** Lay chi tiet theo ID va quyen truy cap hien tai. */
    @PreAuthorize(ContentPermissions.VOCABULARY_READ_ACCESS)
    @GetMapping("/{id}")
    public ApiResponse<RegionalVocabularyResponse> get(@PathVariable long id) {
        return ApiResponse.success(service.get(id));
    }

    /** Tao noi dung moi voi cac gia tri mac dinh hien tai. */
    @PreAuthorize(ContentPermissions.VOCABULARY_WRITE_ACCESS)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<RegionalVocabularyResponse> create(
            @Valid @RequestBody RegionalVocabularyRequest input) {
        return ApiResponse.success(service.createDraft(input));
    }

    /** Cap nhat noi dung sau khi kiem tra du lieu va trang thai hien tai. */
    @PreAuthorize(ContentPermissions.VOCABULARY_WRITE_ACCESS)
    @PutMapping("/{id}")
    public ApiResponse<RegionalVocabularyResponse> update(
            @PathVariable long id, @Valid @RequestBody RegionalVocabularyRequest input) {
        return ApiResponse.success(service.updateDraft(id, input));
    }

    public ApiResponse<RegionalVocabularyResponse> submitReview(long id) {
        return submitReview(id, null);
    }

    /** Chuyen ban nhap sang cho duyet sau khi kiem tra trang thai. */
    @PreAuthorize(ContentPermissions.VOCABULARY_WRITE_ACCESS)
    @PostMapping("/{id}/submit-review")
    public ApiResponse<RegionalVocabularyResponse> submitReview(
            @PathVariable long id, @AuthenticationPrincipal LearnerPrincipal principal) {
        return ApiResponse.success(service.submitReview(id, principal));
    }

    /** Gui toan bo bien the ban nhap sang cho duyet trong cung mot thao tac. */
    @PreAuthorize(ContentPermissions.VOCABULARY_WRITE_ACCESS)
    @PostMapping("/review/submit-all")
    public ApiResponse<Integer> submitAllDrafts() {
        int submitted = service.submitAllDrafts();
        return ApiResponse.<Integer>builder()
                .result(submitted)
                .message(
                        submitted == 0
                                ? "No draft regional vocabulary variants are available for review."
                                : submitted + " regional vocabulary variants submitted for review.")
                .build();
    }

    /** Luu tru noi dung theo quy tac chuyen trang thai hien tai. */
    @PreAuthorize(ContentPermissions.VOCABULARY_WRITE_ACCESS)
    @PostMapping("/{id}/archive")
    public ApiResponse<RegionalVocabularyResponse> archive(@PathVariable long id) {
        return ApiResponse.success(service.archive(id));
    }

    /** Khoi phuc noi dung da luu tru ve ban nhap. */
    @PreAuthorize(ContentPermissions.VOCABULARY_WRITE_ACCESS)
    @PostMapping("/{id}/restore")
    public ApiResponse<RegionalVocabularyResponse> restore(@PathVariable long id) {
        return ApiResponse.success(service.restore(id));
    }

    /** Chuyen noi dung da xuat ban ve ban nhap de chinh sua (chi Admin). */
    @PreAuthorize(ContentPermissions.VOCABULARY_REVIEW_ACCESS)
    @PostMapping("/{id}/revise")
    public ApiResponse<RegionalVocabularyResponse> revise(@PathVariable long id) {
        return ApiResponse.success(service.revise(id));
    }

    /** Content Creator gui yeu cau mo chinh sua bien the vung mien da xuat ban. */
    @PreAuthorize(ContentPermissions.VOCABULARY_WRITE_ACCESS)
    @PostMapping("/{id}/edit-request")
    public ApiResponse<RegionalVocabularyResponse> requestEdit(
            @PathVariable long id,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal LearnerPrincipal principal) {
        String reason = body != null ? body.get("reason") : null;
        return ApiResponse.<RegionalVocabularyResponse>builder()
                .result(service.requestEdit(id, reason, principal))
                .message("Đã gửi yêu cầu mở chỉnh sửa từ vựng vùng miền cho Admin.")
                .build();
    }

    /** Admin duyet hoac tu choi yeu cau mo chinh sua bien the vung mien. */
    @PreAuthorize(ContentPermissions.VOCABULARY_REVIEW_ACCESS)
    @PostMapping("/{id}/edit-request/review")
    public ApiResponse<RegionalVocabularyResponse> reviewEditRequest(
            @PathVariable long id,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal LearnerPrincipal principal) {
        String decision = body != null ? body.getOrDefault("decision", "") : "";
        String note = body != null ? body.get("note") : null;
        return ApiResponse.<RegionalVocabularyResponse>builder()
                .result(service.reviewEditRequest(id, decision, note, principal))
                .message(
                        "APPROVE".equalsIgnoreCase(decision)
                                ? "Đã duyệt và mở khóa từ vựng vùng miền về Bản nháp."
                                : "Đã từ chối yêu cầu mở chỉnh sửa.")
                .build();
    }

    public ApiResponse<RegionalVocabularyResponse> review(long id, ContentReviewRequest input) {
        return review(id, input, null);
    }

    /** Phe duyet hoac tra noi dung ve ban nhap theo quyet dinh kiem duyet. */
    @PreAuthorize(ContentPermissions.VOCABULARY_REVIEW_ACCESS)
    @PostMapping("/{id}/review")
    public ApiResponse<RegionalVocabularyResponse> review(
            @PathVariable long id,
            @Valid @RequestBody ContentReviewRequest input,
            @AuthenticationPrincipal LearnerPrincipal principal) {
        return ApiResponse.success(service.review(id, input.decision(), principal));
    }

    /** Phe duyet cac noi dung dang cho duyet trong cung mot thao tac. */
    @PreAuthorize(ContentPermissions.VOCABULARY_REVIEW_ACCESS)
    @PostMapping("/review/approve-all")
    public ApiResponse<Integer> approveAllPending() {
        int approved = service.approveAllPending();
        return ApiResponse.<Integer>builder()
                .result(approved)
                .message(
                        approved == 0
                                ? "No regional vocabulary variants are awaiting review."
                                : approved
                                        + " regional vocabulary variants approved and published.")
                .build();
    }
}
