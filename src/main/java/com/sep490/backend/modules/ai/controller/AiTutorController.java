package com.sep490.backend.modules.ai.controller;

import com.sep490.backend.modules.ai.dto.request.AiMessageSendRequest;
import com.sep490.backend.modules.ai.dto.request.AiReviewCreateRequest;
import com.sep490.backend.modules.ai.dto.request.AiSessionCreateRequest;
import com.sep490.backend.modules.ai.dto.request.AiVocabularyEnrichmentRequest;
import com.sep490.backend.common.dto.ApiResponse;
import com.sep490.backend.modules.ai.dto.response.AiMessageResponse;
import com.sep490.backend.modules.ai.dto.response.AiReviewResponse;
import com.sep490.backend.modules.ai.dto.response.AiScenarioResponse;
import com.sep490.backend.modules.ai.dto.response.AiSessionResponse;
import com.sep490.backend.modules.ai.dto.response.AiVocabularyEnrichmentResponse;
import com.sep490.backend.modules.ai.service.AiRoleplayService;
import com.sep490.backend.modules.ai.service.AiTutorService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * API gia sư AI và hội thoại nhập vai.
 */
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AiTutorController {

    AiTutorService aiTutorService;
    AiRoleplayService aiRoleplayService;

    /** Trạng thái AI (đã cấu hình chưa). */
    @GetMapping("/status")
    public ApiResponse<Map<String, Object>> getStatus() {
        Map<String, Object> status = aiTutorService.getAiStatus();
        return ApiResponse.<Map<String, Object>>builder()
                .result(status)
                .build();
    }

    /** AI bổ sung thông tin cho từ vựng. */
    @PostMapping("/vocabulary/enrich")
    public ApiResponse<AiVocabularyEnrichmentResponse> enrichVocabulary(
            @Valid @RequestBody AiVocabularyEnrichmentRequest request
    ) {
        return ApiResponse.<AiVocabularyEnrichmentResponse>builder()
                .result(aiTutorService.enrichVocabulary(request))
                .message("AI đã bổ sung thông tin từ vựng")
                .build();
    }

    /** Cấu hình khóa API. */
    @PostMapping("/configure-key")
    public ApiResponse<Map<String, Object>> configureApiKey(@RequestBody Map<String, String> request) {
        String apiKey = request.get("apiKey");
        String model = request.get("model");
        Map<String, Object> res = aiTutorService.configureApiKey(apiKey, model);
        return ApiResponse.<Map<String, Object>>builder()
                .result(res)
                .message((String) res.get("message"))
                .build();
    }

    // --- AI TUTOR (UC-099, UC-100, UC-101, UC-102, UC-103) ---

    /** --- Phiên gia sư: tạo, danh sách, chi tiết, sửa, xóa, gửi tin, kết thúc --- */
    @PostMapping("/sessions")
    public ApiResponse<AiSessionResponse> createSession(@Valid @RequestBody AiSessionCreateRequest request) {
        AiSessionResponse response = aiTutorService.createSession(request);
        return ApiResponse.<AiSessionResponse>builder()
                .result(response)
                .message("Tạo phiên hội thoại AI Tutor thành công")
                .build();
    }

    @GetMapping("/sessions")
    public ApiResponse<List<AiSessionResponse>> getSessions(@RequestParam(required = false) String mode) {
        List<AiSessionResponse> response = aiTutorService.getLearnerSessions(mode);
        return ApiResponse.<List<AiSessionResponse>>builder()
                .result(response)
                .build();
    }

    @GetMapping("/sessions/{id}")
    public ApiResponse<AiSessionResponse> getSessionDetails(@PathVariable String id) {
        AiSessionResponse response = aiTutorService.getSessionDetails(id);
        return ApiResponse.<AiSessionResponse>builder()
                .result(response)
                .build();
    }

    @PatchMapping("/sessions/{id}")
    public ApiResponse<AiSessionResponse> updateSession(
            @PathVariable String id,
            @RequestBody Map<String, String> updates
    ) {
        AiSessionResponse response = aiTutorService.updateSession(id, updates);
        return ApiResponse.<AiSessionResponse>builder()
                .result(response)
                .message("Cập nhật phiên hội thoại thành công")
                .build();
    }

    @DeleteMapping("/sessions/{id}")
    public ApiResponse<Void> deleteSession(@PathVariable String id) {
        aiTutorService.deleteSession(id);
        return ApiResponse.<Void>builder()
                .message("Đã xóa phiên hội thoại")
                .build();
    }

    @PostMapping("/sessions/{id}/messages")
    public ApiResponse<AiMessageResponse> sendMessage(
            @PathVariable String id,
            @Valid @RequestBody AiMessageSendRequest request
    ) {
        AiMessageResponse response = aiTutorService.sendMessage(id, request);
        return ApiResponse.<AiMessageResponse>builder()
                .result(response)
                .message("Gửi tin nhắn AI Tutor thành công")
                .build();
    }

    @PostMapping("/sessions/{id}/end")
    public ApiResponse<AiSessionResponse> endSession(@PathVariable String id) {
        AiSessionResponse response = aiTutorService.endSession(id);
        return ApiResponse.<AiSessionResponse>builder()
                .result(response)
                .message("Đã kết thúc phiên hội thoại")
                .build();
    }

    /** Gửi phản hồi về câu trả lời AI. */
    @PostMapping("/reviews")
    public ApiResponse<AiReviewResponse> submitReview(@Valid @RequestBody AiReviewCreateRequest request) {
        AiReviewResponse response = aiTutorService.submitReview(request);
        return ApiResponse.<AiReviewResponse>builder()
                .result(response)
                .message("Gửi đánh giá chất lượng phản hồi AI thành công")
                .build();
    }

    // --- AI ROLEPLAY (UC-104, UC-105, UC-106) ---

    /** --- Nhập vai: danh sách kịch bản, chi tiết, bắt đầu, gửi tin, chấm, dịch --- */
    @GetMapping("/scenarios")
    public ApiResponse<List<AiScenarioResponse>> getScenarios() {
        List<AiScenarioResponse> response = aiRoleplayService.getActiveScenarios();
        return ApiResponse.<List<AiScenarioResponse>>builder()
                .result(response)
                .build();
    }

    @GetMapping("/scenarios/{id}")
    public ApiResponse<AiScenarioResponse> getScenarioDetail(@PathVariable String id) {
        AiScenarioResponse response = aiRoleplayService.getScenarioDetail(id);
        return ApiResponse.<AiScenarioResponse>builder()
                .result(response)
                .build();
    }

    @PostMapping("/roleplay/start/{scenarioId}")
    public ApiResponse<AiSessionResponse> startRoleplay(@PathVariable String scenarioId) {
        AiSessionResponse response = aiRoleplayService.startRoleplay(scenarioId);
        return ApiResponse.<AiSessionResponse>builder()
                .result(response)
                .message("Bắt đầu kịch bản Roleplay thành công")
                .build();
    }

    @PostMapping("/roleplay/sessions/{id}/messages")
    public ApiResponse<AiMessageResponse> sendRoleplayMessage(
            @PathVariable String id,
            @Valid @RequestBody AiMessageSendRequest request
    ) {
        AiMessageResponse response = aiRoleplayService.sendRoleplayMessage(id, request);
        return ApiResponse.<AiMessageResponse>builder()
                .result(response)
                .build();
    }

    @PostMapping("/roleplay/sessions/{id}/review")
    public ApiResponse<Map<String, Object>> reviewRoleplay(@PathVariable String id) {
        return ApiResponse.<Map<String, Object>>builder()
                .result(aiRoleplayService.reviewRoleplay(id))
                .build();
    }

    /** The body (an old client may send a score) is ignored: the backend computes the score. */
    @PostMapping("/roleplay/sessions/{id}/finish")
    public ApiResponse<Map<String, Object>> finishRoleplay(
            @PathVariable String id,
            @RequestBody(required = false) Map<String, Object> ignoredBody
    ) {
        Map<String, Object> response = aiRoleplayService.finishRoleplay(id);
        return ApiResponse.<Map<String, Object>>builder()
                .result(response)
                .message("Hoàn thành kịch bản Roleplay")
                .build();
    }

    @PostMapping("/roleplay/translate")
    public ApiResponse<Map<String, Object>> translateRoleplayText(@RequestBody Map<String, String> body) {
        String text = body != null ? body.get("text") : "";
        return ApiResponse.<Map<String, Object>>builder()
                .result(aiRoleplayService.translateRoleplayText(text))
                .build();
    }

    /** The body (an old client may send a score) is ignored: the backend computes the score. */
    @PostMapping("/roleplay/scenarios/{scenarioId}/complete")
    public ApiResponse<Map<String, Object>> completeScenario(
            @PathVariable String scenarioId,
            @RequestBody(required = false) Map<String, Object> ignoredBody
    ) {
        Map<String, Object> response = aiRoleplayService.completeScenario(scenarioId);
        return ApiResponse.<Map<String, Object>>builder()
                .result(response)
                .message("Ghi nhận hoàn thành kịch bản thành công")
                .build();
    }
}
