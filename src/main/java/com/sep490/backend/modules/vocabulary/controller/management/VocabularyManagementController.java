package com.sep490.backend.modules.vocabulary.controller.management;

import com.sep490.backend.common.dto.ApiResponse;
import com.sep490.backend.common.dto.request.ContentReviewRequest;
import com.sep490.backend.common.security.ContentPermissions;
import com.sep490.backend.common.security.LearnerPrincipal;
import com.sep490.backend.modules.vocabulary.dto.request.VocabularyRequest;
import com.sep490.backend.modules.vocabulary.dto.response.VocabularyResponse;
import com.sep490.backend.modules.vocabulary.entity.enums.VocabularyStatus;
import com.sep490.backend.modules.vocabulary.service.VocabularyManagementService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * API quản trị kho từ vựng: tạo, sửa, gửi duyệt, duyệt (cả hàng loạt), lưu trữ.
 */
@RestController
@RequestMapping({"/api/admin/vocabulary", "/api/content/vocabulary"})
@RequiredArgsConstructor
public class VocabularyManagementController {

    private final VocabularyManagementService service;

    public ApiResponse<org.springframework.data.domain.Page<VocabularyResponse>> page(
            String keyword,
            VocabularyStatus status,
            String partOfSpeech,
            String level,
            String topic,
            int page,
            int size) {
        return page(keyword, status, null, partOfSpeech, level, topic, page, size);
    }

    /** Tim kiem va phan trang du lieu theo bo loc tu request. */
    @PreAuthorize(ContentPermissions.VOCABULARY_READ_ACCESS)
    @GetMapping("/search")
    public ApiResponse<org.springframework.data.domain.Page<VocabularyResponse>> page(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) VocabularyStatus status,
            @RequestParam(required = false) String editRequestStatus,
            @RequestParam(required = false) String partOfSpeech,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String topic,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(
                service.searchPage(
                        keyword, status, editRequestStatus, partOfSpeech, level, topic, page, size, false));
    }

    /** Tim kiem theo cac bo loc va giu thu tu hien thi hien tai. */
    @GetMapping
    @PreAuthorize(ContentPermissions.VOCABULARY_READ_ACCESS)
    public ApiResponse<List<VocabularyResponse>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) VocabularyStatus status,
            @RequestParam(required = false) String partOfSpeech) {
        return ApiResponse.<List<VocabularyResponse>>builder()
                .result(service.search(keyword, status, partOfSpeech))
                .build();
    }

    /** Lay chi tiet noi dung theo ID. */
    @GetMapping("/{id}")
    @PreAuthorize(ContentPermissions.VOCABULARY_READ_ACCESS)
    public ApiResponse<VocabularyResponse> findById(@PathVariable Long id) {
        return ApiResponse.<VocabularyResponse>builder().result(service.findById(id)).build();
    }

    /** Tao noi dung moi voi cac gia tri mac dinh hien tai. */
    @PostMapping
    @PreAuthorize(ContentPermissions.VOCABULARY_WRITE_ACCESS)
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<VocabularyResponse> create(@Valid @RequestBody VocabularyRequest request) {
        return ApiResponse.<VocabularyResponse>builder()
                .result(service.createDraft(request))
                .message("Vocabulary created successfully.")
                .build();
    }

    /** Cap nhat noi dung sau khi kiem tra du lieu va trang thai hien tai. */
    @PutMapping("/{id}")
    @PreAuthorize(ContentPermissions.VOCABULARY_WRITE_ACCESS)
    public ApiResponse<VocabularyResponse> update(
            @PathVariable Long id, @Valid @RequestBody VocabularyRequest request) {
        return ApiResponse.<VocabularyResponse>builder()
                .result(service.updateDraft(id, request))
                .message("Vocabulary updated successfully.")
                .build();
    }

    public ApiResponse<VocabularyResponse> submitReview(Long id) {
        return submitReview(id, null);
    }

    /** Chuyen ban nhap sang cho duyet sau khi kiem tra trang thai. */
    @PostMapping("/{id}/submit-review")
    @PreAuthorize(ContentPermissions.VOCABULARY_WRITE_ACCESS)
    public ApiResponse<VocabularyResponse> submitReview(
            @PathVariable Long id, @AuthenticationPrincipal LearnerPrincipal principal) {
        return ApiResponse.<VocabularyResponse>builder()
                .result(service.submitReview(id, principal))
                .message("Vocabulary submitted for review.")
                .build();
    }

    /** Gui toan bo ban nhap hop le sang cho duyet trong cung mot thao tac. */
    @PostMapping("/review/submit-all")
    @PreAuthorize(ContentPermissions.VOCABULARY_WRITE_ACCESS)
    public ApiResponse<Integer> submitAllDrafts() {
        int submitted = service.submitAllDrafts();
        return ApiResponse.<Integer>builder()
                .result(submitted)
                .message(
                        submitted == 0
                                ? "No valid draft vocabulary entries are available for review."
                                : submitted + " vocabulary entries submitted for review.")
                .build();
    }

    /** Luu tru noi dung theo quy tac chuyen trang thai hien tai. */
    @PostMapping("/{id}/archive")
    @PreAuthorize(ContentPermissions.VOCABULARY_WRITE_ACCESS)
    public ApiResponse<VocabularyResponse> archive(@PathVariable Long id) {
        return ApiResponse.success(service.archive(id));
    }

    /** Khoi phuc noi dung da luu tru ve ban nhap. */
    @PostMapping("/{id}/restore")
    @PreAuthorize(ContentPermissions.VOCABULARY_WRITE_ACCESS)
    public ApiResponse<VocabularyResponse> restore(@PathVariable Long id) {
        return ApiResponse.success(service.restore(id));
    }

    /** Chuyen noi dung da xuat ban ve ban nhap de chinh sua (chi Admin). */
    @PostMapping("/{id}/revise")
    @PreAuthorize(ContentPermissions.VOCABULARY_REVIEW_ACCESS)
    public ApiResponse<VocabularyResponse> revise(@PathVariable Long id) {
        return ApiResponse.<VocabularyResponse>builder()
                .result(service.revise(id))
                .message("Vocabulary returned to draft for revision.")
                .build();
    }

    /** Content Creator gui yeu cau mo chinh sua tu vung da xuat ban. */
    @PostMapping("/{id}/edit-request")
    @PreAuthorize(ContentPermissions.VOCABULARY_WRITE_ACCESS)
    public ApiResponse<VocabularyResponse> requestEdit(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal LearnerPrincipal principal) {
        String reason = body != null ? body.get("reason") : null;
        return ApiResponse.<VocabularyResponse>builder()
                .result(service.requestEdit(id, reason, principal))
                .message("Đã gửi yêu cầu mở chỉnh sửa từ vựng cho Admin.")
                .build();
    }

    /** Admin duyet hoac tu choi yeu cau mo chinh sua tu vung. */
    @PostMapping("/{id}/edit-request/review")
    @PreAuthorize(ContentPermissions.VOCABULARY_REVIEW_ACCESS)
    public ApiResponse<VocabularyResponse> reviewEditRequest(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal LearnerPrincipal principal) {
        String decision = body != null ? body.getOrDefault("decision", "") : "";
        String note = body != null ? body.get("note") : null;
        return ApiResponse.<VocabularyResponse>builder()
                .result(service.reviewEditRequest(id, decision, note, principal))
                .message(
                        "APPROVE".equalsIgnoreCase(decision)
                                ? "Đã duyệt và mở khóa từ vựng về Bản nháp."
                                : "Đã từ chối yêu cầu mở chỉnh sửa.")
                .build();
    }

    public ApiResponse<VocabularyResponse> review(Long id, ContentReviewRequest request) {
        return review(id, request, null);
    }

    /** Phe duyet hoac tra noi dung ve ban nhap theo quyet dinh kiem duyet. */
    @PostMapping("/{id}/review")
    @PreAuthorize(ContentPermissions.VOCABULARY_REVIEW_ACCESS)
    public ApiResponse<VocabularyResponse> review(
            @PathVariable Long id,
            @Valid @RequestBody ContentReviewRequest request,
            @AuthenticationPrincipal LearnerPrincipal principal) {
        return ApiResponse.<VocabularyResponse>builder()
                .result(service.review(id, request.decision(), principal))
                .message(
                        request.decision() == ContentReviewRequest.Decision.APPROVE
                                ? "Vocabulary approved and published."
                                : "Vocabulary returned to draft.")
                .build();
    }

    /** Phe duyet cac noi dung dang cho duyet trong cung mot thao tac. */
    @PostMapping("/review/approve-all")
    @PreAuthorize(ContentPermissions.VOCABULARY_REVIEW_ACCESS)
    public ApiResponse<Integer> approveAllPending() {
        int approved = service.approveAllPending();
        return ApiResponse.<Integer>builder()
                .result(approved)
                .message(
                        approved == 0
                                ? "No vocabulary entries are awaiting review."
                                : approved + " vocabulary entries approved and published.")
                .build();
    }
}
