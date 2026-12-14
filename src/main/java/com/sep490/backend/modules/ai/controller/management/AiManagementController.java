package com.sep490.backend.modules.ai.controller.management;

import com.sep490.backend.common.dto.ApiResponse;
import com.sep490.backend.common.security.LearnerPrincipal;
import com.sep490.backend.modules.ai.dto.request.AiScenarioRequest;
import com.sep490.backend.modules.ai.dto.request.AiSettingUpdateRequest;
import com.sep490.backend.modules.ai.dto.response.AiReviewResponse;
import com.sep490.backend.modules.ai.dto.response.AiScenarioResponse;
import com.sep490.backend.modules.ai.dto.response.AiSettingResponse;
import com.sep490.backend.modules.ai.dto.response.AiUsageStatsResponse;
import com.sep490.backend.modules.ai.service.AiManagementService;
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
 * API quản trị AI: cài đặt, thống kê, kịch bản (soạn, duyệt, yêu cầu sửa, xóa), phản hồi.
 */
@RestController
@RequestMapping({"/api/admin/ai", "/api/content/ai"})
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@PreAuthorize("hasAnyRole('ADMIN', 'CONTENT_CREATOR')")
public class AiManagementController {

    AiManagementService AiManagementService;

    // --- AI SETTINGS (UC-107, Admin Only) ---

    /** Xem cài đặt AI. */
    @GetMapping("/settings")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<AiSettingResponse> getSettings() {
        AiSettingResponse response = AiManagementService.getAiSettings();
        return ApiResponse.<AiSettingResponse>builder()
                .result(response)
                .build();
    }

    /** Cập nhật cài đặt AI. */
    @PutMapping("/settings")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<AiSettingResponse> updateSettings(@Valid @RequestBody AiSettingUpdateRequest request) {
        AiSettingResponse response = AiManagementService.updateAiSettings(request);
        return ApiResponse.<AiSettingResponse>builder()
                .result(response)
                .message("Cập nhật cấu hình AI thành công")
                .build();
    }

    // --- AI USAGE STATS (UC-108, Admin Only) ---

    /** Thống kê lượt dùng. */
    @GetMapping("/usage")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<AiUsageStatsResponse> getUsageStats() {
        AiUsageStatsResponse response = AiManagementService.getUsageStatistics();
        return ApiResponse.<AiUsageStatsResponse>builder()
                .result(response)
                .build();
    }

    // --- AI SCENARIOS AUTHORING (Content Creator) & REVIEW (Admin) ---

    /** --- Kịch bản --- */
    @GetMapping("/scenarios")
    public ApiResponse<List<AiScenarioResponse>> getAllScenarios(@AuthenticationPrincipal LearnerPrincipal actor) {
        List<AiScenarioResponse> response = AiManagementService.getAllScenarios(actor);
        return ApiResponse.<List<AiScenarioResponse>>builder()
                .result(response)
                .build();
    }

    @PostMapping("/scenarios")
    @PreAuthorize("hasRole('CONTENT_CREATOR')")
    public ApiResponse<AiScenarioResponse> saveScenario(
            @Valid @RequestBody AiScenarioRequest request,
            @AuthenticationPrincipal LearnerPrincipal actor
    ) {
        AiScenarioResponse response = AiManagementService.saveScenario(request, actor);
        return ApiResponse.<AiScenarioResponse>builder()
                .result(response)
                .message("Đã lưu bản nháp kịch bản AI")
                .build();
    }

    @PostMapping("/scenarios/{id}/submit")
    @PreAuthorize("hasRole('CONTENT_CREATOR')")
    public ApiResponse<AiScenarioResponse> submitScenario(
            @PathVariable String id,
            @AuthenticationPrincipal LearnerPrincipal actor
    ) {
        AiScenarioResponse response = AiManagementService.submitScenario(id, actor);
        return ApiResponse.<AiScenarioResponse>builder()
                .result(response)
                .message("Đã gửi kịch bản AI cho Admin kiểm duyệt")
                .build();
    }

    @PostMapping("/scenarios/{id}/review")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<AiScenarioResponse> reviewScenario(
            @PathVariable String id,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal LearnerPrincipal actor
    ) {
        String decision = body.getOrDefault("decision", "");
        String note = body.get("note");
        AiScenarioResponse response = AiManagementService.reviewScenario(id, decision, note, actor);
        return ApiResponse.<AiScenarioResponse>builder()
                .result(response)
                .message("APPROVE".equalsIgnoreCase(decision)
                        ? "Đã phê duyệt và xuất bản kịch bản AI"
                        : "Đã gửi yêu cầu chỉnh sửa cho Content Creator")
                .build();
    }

    @PostMapping("/scenarios/{id}/edit-request")
    @PreAuthorize("hasRole('CONTENT_CREATOR')")
    public ApiResponse<AiScenarioResponse> requestScenarioEdit(
            @PathVariable String id,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal LearnerPrincipal actor
    ) {
        String reason = body.getOrDefault("reason", "");
        AiScenarioResponse response = AiManagementService.requestScenarioEdit(id, reason, actor);
        return ApiResponse.<AiScenarioResponse>builder()
                .result(response)
                .message("Đã gửi yêu cầu mở chỉnh sửa cho Admin")
                .build();
    }

    @PostMapping("/scenarios/{id}/edit-request/review")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<AiScenarioResponse> reviewScenarioEditRequest(
            @PathVariable String id,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal LearnerPrincipal actor
    ) {
        String decision = body.getOrDefault("decision", "");
        String note = body.get("note");
        AiScenarioResponse response = AiManagementService.reviewScenarioEditRequest(id, decision, note, actor);
        return ApiResponse.<AiScenarioResponse>builder()
                .result(response)
                .message("APPROVE".equalsIgnoreCase(decision)
                        ? "Đã duyệt và mở khóa kịch bản về Bản nháp"
                        : "Đã từ chối yêu cầu mở chỉnh sửa")
                .build();
    }

    @DeleteMapping("/scenarios/{id}")
    public ApiResponse<Void> deleteScenario(
            @PathVariable String id,
            @AuthenticationPrincipal LearnerPrincipal actor
    ) {
        AiManagementService.deleteScenario(id, actor);
        return ApiResponse.<Void>builder()
                .message("Đã xóa kịch bản")
                .build();
    }

    @PatchMapping("/scenarios/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<AiScenarioResponse> updateScenarioStatus(
            @PathVariable String id,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal LearnerPrincipal actor
    ) {
        String status = body.getOrDefault("status", "ACTIVE");
        AiScenarioResponse response = AiManagementService.updateScenarioStatus(id, status, actor);
        return ApiResponse.<AiScenarioResponse>builder()
                .result(response)
                .message("Cập nhật trạng thái kịch bản thành công")
                .build();
    }

    // --- AI REVIEWS & QUALITY AUDIT (Admin Only) ---

    /** --- Phản hồi về AI --- */
    @GetMapping("/reviews")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<AiReviewResponse>> getReviews() {
        List<AiReviewResponse> response = AiManagementService.getReviews();
        return ApiResponse.<List<AiReviewResponse>>builder()
                .result(response)
                .build();
    }

    @PatchMapping("/reviews/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<AiReviewResponse> updateReviewStatus(
            @PathVariable String id,
            @RequestBody Map<String, String> body
    ) {
        String status = body.getOrDefault("status", "APPROVED");
        String adminNote = body.getOrDefault("adminNote", "");
        AiReviewResponse response = AiManagementService.updateReviewStatus(id, status, adminNote);
        return ApiResponse.<AiReviewResponse>builder()
                .result(response)
                .message("Đã kiểm duyệt đánh giá AI")
                .build();
    }
}
