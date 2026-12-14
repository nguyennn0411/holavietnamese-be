package com.sep490.backend.modules.ai.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.modules.ai.dto.request.AiScenarioRequest;
import com.sep490.backend.modules.ai.dto.request.AiSettingUpdateRequest;
import com.sep490.backend.modules.ai.dto.response.AiReviewResponse;
import com.sep490.backend.modules.ai.dto.response.AiScenarioResponse;
import com.sep490.backend.modules.ai.dto.response.AiSettingResponse;
import com.sep490.backend.modules.ai.dto.response.AiUsageStatsResponse;
import com.sep490.backend.modules.ai.entity.AiReview;
import com.sep490.backend.modules.ai.entity.AiScenario;
import com.sep490.backend.modules.ai.entity.AiSetting;
import com.sep490.backend.modules.ai.entity.AiUsageLog;
import com.sep490.backend.common.exception.AppException;
import com.sep490.backend.common.exception.ContentException;
import com.sep490.backend.common.exception.ErrorCode;
import com.sep490.backend.common.notification.NotificationEventCode;
import com.sep490.backend.common.notification.NotificationMessage;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.common.notification.NotificationType;
import com.sep490.backend.common.security.LearnerPrincipal;
import com.sep490.backend.modules.ai.repository.AiReviewRepository;
import com.sep490.backend.modules.ai.repository.AiScenarioRepository;
import com.sep490.backend.modules.ai.repository.AiSessionRepository;
import com.sep490.backend.modules.ai.repository.AiSettingRepository;
import com.sep490.backend.modules.ai.repository.AiUsageLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Nghiệp vụ quản trị AI: cài đặt, thống kê, vòng đời kịch bản (nháp → chờ duyệt → xuất bản), phản hồi.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AiManagementService {

    private final AiSettingRepository settingRepository;
    private final AiScenarioRepository scenarioRepository;
    private final AiUsageLogRepository usageLogRepository;
    private final AiReviewRepository reviewRepository;
    private final AiSessionRepository sessionRepository;
    private final AiTutorService aiTutorService;
    private final AiRoleplayService aiRoleplayService;
    private final AiProviderService aiProviderService;
    private final ObjectMapper objectMapper;
    private final NotificationPort notifications;

    /**
     * UC-107: View AI Settings
     */
    public AiSettingResponse getAiSettings() {
        AiSetting setting = settingRepository.findById(1L).orElseGet(() -> {
            String initModel = aiProviderService.resolveEffectiveModel(null, null);
            String modelToSave = (initModel != null && !initModel.isBlank()) ? initModel : "gemini-3.5-flash";
            AiSetting def = AiSetting.builder()
                    .id(1L)
                    .activeModel(modelToSave)
                    .systemPromptVersion("v2.2.0-stable")
                    .systemPrompt("Phản hồi phải dựa trên lịch sử hội thoại thực tế của người học. Không sinh điểm số phát âm ảo gây hiểu lầm cho người học.")
                    .maxTurnsPerSession(25)
                    .maxTokensPerResponse(1024)
                    .rateLimitPerMinute(30)
                    .dailySessionsPerUser(40)
                    .monthlyBudgetCapUsd(new BigDecimal("150.00"))
                    .currentMonthSpendUsd(BigDecimal.ZERO)
                    .costAlertThresholdPercent(80)
                    .apiKeyConfigured(aiProviderService.isApiKeyAvailable(modelToSave))
                    .enabledModes("tutor,grammar,translation,conversation,culture_guide,travel,regional")
                    .contextOptions("learner_level,course,destination,vocabulary")
                    .moderationEnabled(true)
                    .build();
            return settingRepository.save(def);
        });

        String effectiveModel = aiProviderService.resolveEffectiveModel(setting.getActiveModel(), setting.getApiKey());
        if (effectiveModel != null && !effectiveModel.isBlank() && !effectiveModel.equals(setting.getActiveModel())) {
            setting.setActiveModel(effectiveModel);
            if (!aiProviderService.isOpenAiModel(effectiveModel)
                    && setting.getApiKey() != null
                    && setting.getApiKey().trim().toLowerCase(Locale.ROOT).startsWith("sk-")) {
                setting.setApiKey(null);
            }
            setting.setApiKeyConfigured(aiProviderService.isApiKeyAvailable(effectiveModel));
            settingRepository.save(setting);
        }

        List<Map<String, Object>> allowedModels = List.of(
                Map.of("id", "gemini-3.5-flash", "name", "Gemini 3.5 Flash (Mặc định - Ổn định, phản hồi nhanh)", "provider", "Google", "costPer1kTokens", 0.0, "isDefault", true),
                Map.of("id", "gemini-3.8-flash", "name", "Gemini 3.8 Flash (Mới - có lúc quá tải, phản hồi chậm)", "provider", "Google", "costPer1kTokens", 0.0, "isDefault", false),
                Map.of("id", "openrouter/free", "name", "OpenRouter Free (Dự phòng miễn phí)", "provider", "OpenRouter", "costPer1kTokens", 0.0, "isDefault", false),
                Map.of("id", "gpt-4o-mini", "name", "GPT-4o Mini (Đa ngôn ngữ phản xạ)", "provider", "OpenAI", "costPer1kTokens", 0.0006, "isDefault", false)
        );

        List<Map<String, Object>> promptHistory = new ArrayList<>();
        String currentVersion = setting.getSystemPromptVersion() != null ? setting.getSystemPromptVersion() : "v2.2.0-stable";
        String updatedDate = setting.getUpdatedAt() != null
                ? setting.getUpdatedAt().toLocalDate().toString()
                : (setting.getCreatedAt() != null ? setting.getCreatedAt().toLocalDate().toString() : "2026-03-20");
        String currentNote = (setting.getSystemPrompt() != null && !setting.getSystemPrompt().isBlank())
                ? setting.getSystemPrompt()
                : "Phản hồi phải dựa trên lịch sử hội thoại thực tế của người học; không sinh điểm số phát âm ảo.";
        promptHistory.add(Map.of(
                "version", currentVersion,
                "releasedAt", updatedDate,
                "author", "System Admin",
                "note", currentNote
        ));
        if (!"v2.1.0".equals(currentVersion)) {
            promptHistory.add(Map.of("version", "v2.1.0", "releasedAt", "2026-02-15", "author", "Senior Engineer", "note", "Cải tiến phân loại từ vựng Bắc - Trung - Nam."));
        }
        if (!"v2.0.0".equals(currentVersion)) {
            promptHistory.add(Map.of("version", "v2.0.0", "releasedAt", "2026-01-10", "author", "AI Architect", "note", "Ra mắt 7 chế độ AI Tutor."));
        }

        List<String> enabledModes = (setting.getEnabledModes() != null && !setting.getEnabledModes().isBlank())
                ? Arrays.stream(setting.getEnabledModes().split(",")).map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList())
                : List.of("tutor", "grammar", "translation", "conversation", "culture_guide", "travel", "regional");
        List<String> contextOptions = (setting.getContextOptions() != null && !setting.getContextOptions().isBlank())
                ? Arrays.stream(setting.getContextOptions().split(",")).map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList())
                : List.of("learner_level", "course", "destination", "vocabulary");

        BigDecimal loggedCost = usageLogRepository.sumCostSince(LocalDateTime.now().minusDays(30));
        BigDecimal currentSpend = loggedCost != null
                ? loggedCost
                : (setting.getCurrentMonthSpendUsd() != null ? setting.getCurrentMonthSpendUsd() : BigDecimal.ZERO);

        Map<String, Object> limits = Map.of(
                "maxTurnsPerSession", setting.getMaxTurnsPerSession(),
                "maxTokensPerResponse", setting.getMaxTokensPerResponse(),
                "rateLimitPerMinute", setting.getRateLimitPerMinute(),
                "dailySessionsPerUser", setting.getDailySessionsPerUser(),
                "monthlyBudgetCapUsd", setting.getMonthlyBudgetCapUsd(),
                "currentMonthSpendUsd", currentSpend,
                "costAlertThresholdPercent", setting.getCostAlertThresholdPercent()
        );

        Map<String, Object> security = Map.of(
                "apiKeyLocation", "Secure Backend Environment (application.yml / ENV)",
                "backendProxyUrl", "/api/ai/sessions/{id}/messages",
                "clientExposedKeys", false,
                "historyPrivacyStrict", true
        );

        String maskedKey = null;
        String rawKey = setting.getApiKey() != null && !setting.getApiKey().isBlank()
                ? setting.getApiKey() : aiProviderService.getEffectiveApiKey(setting.getActiveModel());
        if (rawKey != null && rawKey.length() > 8) {
            maskedKey = rawKey.substring(0, 6) + "..." + rawKey.substring(rawKey.length() - 4);
            if (setting.getApiKey() != null && !setting.getApiKey().isBlank()) {
                aiProviderService.setRuntimeApiKey(setting.getActiveModel(), setting.getApiKey());
            }
        }

        return AiSettingResponse.builder()
                .activeModel(setting.getActiveModel())
                .allowedModels(allowedModels)
                .systemPromptVersion(setting.getSystemPromptVersion())
                .systemPrompt(setting.getSystemPrompt() != null ? setting.getSystemPrompt() : "")
                .promptVersionsHistory(promptHistory)
                .limits(limits)
                .security(security)
                .enabledModes(enabledModes)
                .contextOptions(contextOptions)
                .moderationEnabled(setting.getModerationEnabled() != null ? setting.getModerationEnabled() : true)
                .apiKeyConfigured(aiProviderService.isApiKeyAvailable(setting.getActiveModel()))
                .apiKeyMasked(maskedKey)
                .updatedAt(setting.getUpdatedAt() != null ? setting.getUpdatedAt().toString() : null)
                .build();
    }

    /**
     * UC-107: Update AI Configuration
     */
    @Transactional
    public AiSettingResponse updateAiSettings(AiSettingUpdateRequest request) {
        AiSetting setting = settingRepository.findById(1L).orElseGet(() -> AiSetting.builder().id(1L).build());

        setting.setActiveModel(request.getActiveModel());
        if (request.getSystemPromptVersion() != null) {
            setting.setSystemPromptVersion(request.getSystemPromptVersion().trim());
        }
        if (request.getSystemPrompt() != null) {
            setting.setSystemPrompt(request.getSystemPrompt().trim());
        }
        if (request.getContextOptions() != null) {
            setting.setContextOptions(request.getContextOptions().trim());
        }
        if (request.getModerationEnabled() != null) {
            setting.setModerationEnabled(request.getModerationEnabled());
        }
        setting.setMaxTurnsPerSession(request.getMaxTurnsPerSession());
        setting.setMaxTokensPerResponse(request.getMaxTokensPerResponse());
        setting.setRateLimitPerMinute(request.getRateLimitPerMinute());
        setting.setDailySessionsPerUser(request.getDailySessionsPerUser());
        setting.setMonthlyBudgetCapUsd(request.getMonthlyBudgetCapUsd());
        setting.setCostAlertThresholdPercent(request.getCostAlertThresholdPercent());
        if (request.getEnabledModes() != null) {
            setting.setEnabledModes(request.getEnabledModes());
        }
        if (request.getApiKey() != null && !request.getApiKey().isBlank()) {
            setting.setApiKey(request.getApiKey().trim());
            aiProviderService.setRuntimeApiKey(request.getActiveModel(), request.getApiKey().trim());
        }
        setting.setApiKeyConfigured(aiProviderService.isApiKeyAvailable(setting.getActiveModel()));

        settingRepository.save(setting);
        log.info("Admin updated AI settings: model={}, budgetCap={}", setting.getActiveModel(), setting.getMonthlyBudgetCapUsd());

        return getAiSettings();
    }

    /**
     * UC-108: View AI Usage Statistics (Calls, tokens, cost, latency, mode breakdown, recent logs)
     */
    public AiUsageStatsResponse getUsageStatistics() {
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);

        long totalCalls = usageLogRepository.countRequestsSince(thirtyDaysAgo);
        long totalTokens = usageLogRepository.sumTokensSince(thirtyDaysAgo);
        double avgLatency = usageLogRepository.avgLatencySince(thirtyDaysAgo);
        BigDecimal currentSpend = usageLogRepository.sumCostSince(thirtyDaysAgo);
        long errorCount = usageLogRepository.countErrorsSince(thirtyDaysAgo);

        AiSetting setting = settingRepository.findById(1L).orElse(null);
        BigDecimal budgetCap = setting != null && setting.getMonthlyBudgetCapUsd() != null
                ? setting.getMonthlyBudgetCapUsd()
                : new BigDecimal("150.00");

        long totalSessions = sessionRepository.count();

        // Mode breakdown
        List<Object[]> modeGroups = usageLogRepository.summarizeByModeSince(thirtyDaysAgo);
        List<Map<String, Object>> modeBreakdown = new ArrayList<>();

        if (!modeGroups.isEmpty()) {
            for (Object[] row : modeGroups) {
                String mode = (String) row[0];
                long calls = ((Number) row[1]).longValue();
                int percent = totalCalls > 0 ? (int) Math.round((calls * 100.0) / totalCalls) : 0;
                modeBreakdown.add(Map.of(
                        "mode", mode,
                        "name", getModeDisplayName(mode),
                        "calls", calls,
                        "tokens", ((Number) row[2]).longValue(),
                        "cost", row[3],
                        "percent", percent
                ));
            }
        }

        // Recent logs
        List<AiUsageLog> recentLogs = usageLogRepository.findTop50ByOrderByCreatedAtDesc();
        List<Map<String, Object>> logList = recentLogs.stream().map(l -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", l.getId());
            map.put("timestamp", l.getCreatedAt() != null ? l.getCreatedAt().toString() : "");
            map.put("mode", l.getMode());
            map.put("user", l.getUser() != null ? l.getUser().getUsername() : "anonymous");
            map.put("tokensIn", l.getTokensIn());
            map.put("tokensOut", l.getTokensOut());
            map.put("latency", l.getLatencyMs());
            map.put("cost", "$" + l.getCostUsd().toPlainString());
            map.put("status", l.getStatusCode());
            return map;
        }).collect(Collectors.toList());

        Map<String, Object> summary = Map.of(
                "totalSessions", totalSessions,
                "totalApiCalls", totalCalls,
                "totalTokens", totalTokens,
                "costMonthUsd", currentSpend,
                "budgetLimitUsd", budgetCap,
                "avgResponseTimeMs", Math.round(avgLatency),
                "errorRate", totalCalls > 0 ? String.format(Locale.ROOT, "%.2f%%", errorCount * 100.0 / totalCalls) : "0.00%"
        );

        return AiUsageStatsResponse.builder()
                .summary(summary)
                .modeBreakdown(modeBreakdown)
                .recentLogs(logList)
                .build();
    }

    /**
     * Content Creator Scenario Authoring & Admin Scenario Review Workflow
     */
    public boolean isAdmin(LearnerPrincipal actor) {
        return actor != null && "ADMIN".equals(actor.role());
    }

    /** Người dùng có phải người soạn nội dung không. */
    public boolean isContentCreator(LearnerPrincipal actor) {
        return actor != null && "CONTENT_CREATOR".equals(actor.role());
    }

    /** Danh sách kịch bản (người soạn chỉ thấy của mình). */
    public List<AiScenarioResponse> getAllScenarios(LearnerPrincipal actor) {
        boolean admin = isAdmin(actor);
        Long actorId = actor != null ? actor.id() : null;
        return scenarioRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(sc -> admin
                        || "ACTIVE".equalsIgnoreCase(sc.getStatus())
                        || ((sc.getCreatedBy() == null || Objects.equals(sc.getCreatedBy(), actorId))
                                && !"ARCHIVED".equalsIgnoreCase(sc.getStatus())))
                .map(aiRoleplayService::toScenarioResponse)
                .collect(Collectors.toList());
    }

    /** Lưu kịch bản. */
    @Transactional
    public AiScenarioResponse saveScenario(AiScenarioRequest req, LearnerPrincipal actor) {
        if (!isContentCreator(actor)) {
            throw ContentException.forbidden(
                    "CONTENT_CREATOR_REQUIRED",
                    "Chỉ tài khoản Content Creator mới được thiết kế và chỉnh sửa kịch bản AI.");
        }

        String id = (req.getId() != null && !req.getId().isBlank())
                ? req.getId().trim()
                : "sc-" + UUID.randomUUID().toString().substring(0, 8);
        Optional<AiScenario> existingOpt = scenarioRepository.findById(id);
        AiScenario sc;
        if (existingOpt.isPresent()) {
            sc = existingOpt.get();
            if (sc.getCreatedBy() != null && !Objects.equals(sc.getCreatedBy(), actor.id())) {
                throw ContentException.forbidden(
                        "SCENARIO_NOT_OWNED",
                        "Bạn chỉ có thể chỉnh sửa kịch bản AI do mình tạo.");
            }
            if (!"DRAFT".equalsIgnoreCase(sc.getStatus()) && !"REJECTED".equalsIgnoreCase(sc.getStatus())) {
                throw ContentException.conflict(
                        "SCENARIO_NOT_EDITABLE",
                        "Chỉ kịch bản ở trạng thái Bản nháp hoặc Cần chỉnh sửa mới được phép cập nhật.");
            }
            if (sc.getCreatedBy() == null) {
                sc.setCreatedBy(actor.id());
            }
        } else {
            sc = AiScenario.builder()
                    .id(id)
                    .createdBy(actor.id())
                    .status("DRAFT")
                    .build();
        }

        sc.setTitle(req.getTitle());
        sc.setTitleVi(req.getTitleVi() != null ? req.getTitleVi() : req.getTitle());
        sc.setTitleEn(req.getTitleEn());
        sc.setLevel(req.getLevel());
        sc.setTopic(req.getTopic());
        sc.setDestination(req.getDestination());
        sc.setDifficulty(req.getDifficulty());
        sc.setDuration(req.getDuration());
        sc.setThumbnail(req.getThumbnail());
        sc.setCoverImage(req.getCoverImage());
        sc.setOverview(req.getOverview());
        sc.setOverviewVi(req.getOverviewVi() != null ? req.getOverviewVi() : req.getOverview());
        sc.setOverviewEn(req.getOverviewEn());

        sc.setAiRoleName(req.getAiRoleName());
        sc.setAiRoleTitle(req.getAiRoleTitle());
        sc.setAiRoleAvatar(req.getAiRoleAvatar());
        sc.setAiRoleTone(req.getAiRoleTone());
        sc.setAiRoleInitialGreeting(req.getAiRoleInitialGreeting());

        sc.setLearnerRoleTitle(req.getLearnerRoleTitle());
        sc.setLearnerRoleContext(req.getLearnerRoleContext());

        try {
            if (req.getObjectives() != null) sc.setObjectivesJson(objectMapper.writeValueAsString(req.getObjectives()));
            if (req.getVocabularyHints() != null) sc.setVocabularyHintsJson(objectMapper.writeValueAsString(req.getVocabularyHints()));
            if (req.getSampleHints() != null) sc.setSampleHintsJson(objectMapper.writeValueAsString(req.getSampleHints()));
        } catch (Exception ignored) {}

        sc.setCulturalTip(req.getCulturalTip());
        sc.setMaxTurns(req.getMaxTurns() != null ? req.getMaxTurns() : 10);

        scenarioRepository.save(sc);
        return aiRoleplayService.toScenarioResponse(sc);
    }

    /** Gửi duyệt. */
    @Transactional
    public AiScenarioResponse submitScenario(String id, LearnerPrincipal actor) {
        if (!isContentCreator(actor)) {
            throw ContentException.forbidden(
                    "CONTENT_CREATOR_REQUIRED",
                    "Chỉ tài khoản Content Creator mới có thể gửi kịch bản AI đi kiểm duyệt.");
        }
        AiScenario sc = scenarioRepository.findById(id)
                .orElseThrow(() -> ContentException.missing("SCENARIO_NOT_FOUND"));
        if (sc.getCreatedBy() != null && !Objects.equals(sc.getCreatedBy(), actor.id())) {
            throw ContentException.forbidden(
                    "SCENARIO_NOT_OWNED",
                    "Bạn chỉ có thể gửi duyệt kịch bản AI do mình tạo.");
        }
        if (!"DRAFT".equalsIgnoreCase(sc.getStatus()) && !"REJECTED".equalsIgnoreCase(sc.getStatus())) {
            throw ContentException.conflict(
                    "SCENARIO_NOT_SUBMITTABLE",
                    "Chỉ kịch bản ở trạng thái Bản nháp hoặc Cần chỉnh sửa mới có thể gửi duyệt.");
        }

        List<String> issues = validateScenarioReadiness(sc);
        if (!issues.isEmpty()) {
            throw ContentException.invalid(String.join(" ", issues));
        }

        if (sc.getCreatedBy() == null) {
            sc.setCreatedBy(actor.id());
        }
        sc.setStatus("REVIEW");
        sc.setSubmittedBy(actor.id());
        sc.setSubmittedAt(LocalDateTime.now());
        sc.setReviewedBy(null);
        sc.setReviewedAt(null);
        sc.setReviewNote(null);
        sc.setEditRequestStatus(null);
        sc.setEditRequestReason(null);
        sc.setEditRequestReviewNote(null);
        scenarioRepository.save(sc);

        notifications.sendToRole("ADMIN", NotificationMessage.mandatory(
                "Kịch bản AI mới đang chờ duyệt",
                "Kịch bản AI \"" + sc.getTitle() + "\" vừa được gửi để phê duyệt.",
                NotificationType.CONTENT_REVIEW,
                "/admin/ai-scenarios/" + sc.getId()).withEnglish(
                "New AI scenario awaiting review",
                "The AI scenario \"" + sc.getTitle() + "\" was submitted for approval.")
                .withEvent(NotificationEventCode.CONTENT_REVIEW_SUBMITTED));

        return aiRoleplayService.toScenarioResponse(sc);
    }

    /** Duyệt (đồng ý / từ chối). */
    @Transactional
    public AiScenarioResponse reviewScenario(String id, String decision, String note, LearnerPrincipal actor) {
        if (!isAdmin(actor)) {
            throw ContentException.forbidden(
                    "ADMIN_REQUIRED",
                    "Chỉ Admin mới có quyền phê duyệt kịch bản AI.");
        }
        AiScenario sc = scenarioRepository.findById(id)
                .orElseThrow(() -> ContentException.missing("SCENARIO_NOT_FOUND"));
        if (!"REVIEW".equalsIgnoreCase(sc.getStatus())) {
            throw ContentException.conflict(
                    "SCENARIO_NOT_IN_REVIEW",
                    "Chỉ kịch bản đang chờ duyệt mới có thể phê duyệt hoặc yêu cầu chỉnh sửa.");
        }

        String normalizedDecision = decision != null ? decision.trim().toUpperCase(Locale.ROOT) : "";
        boolean approved;
        if ("APPROVE".equals(normalizedDecision)) {
            List<String> issues = validateScenarioReadiness(sc);
            if (!issues.isEmpty()) {
                throw ContentException.invalid(String.join(" ", issues));
            }
            sc.setStatus("ACTIVE");
            approved = true;
        } else if ("REJECT".equals(normalizedDecision)) {
            if (note == null || note.isBlank()) {
                throw ContentException.invalid("Vui lòng nhập nhận xét cần chỉnh sửa khi từ chối kịch bản.");
            }
            sc.setStatus("REJECTED");
            approved = false;
        } else {
            throw ContentException.invalid("Quyết định kiểm duyệt phải là APPROVE hoặc REJECT.");
        }

        String cleanNote = (note == null || note.isBlank()) ? null : note.trim();
        sc.setReviewedBy(actor.id());
        sc.setReviewedAt(LocalDateTime.now());
        sc.setReviewNote(cleanNote);
        scenarioRepository.save(sc);

        Long recipientId = sc.getSubmittedBy() != null ? sc.getSubmittedBy() : sc.getCreatedBy();
        if (recipientId != null) {
            String detail = approved
                    ? "Kịch bản AI \"" + sc.getTitle() + "\" đã được phê duyệt và xuất bản cho học viên."
                    : "Kịch bản AI \"" + sc.getTitle() + "\" cần chỉnh sửa."
                            + (cleanNote == null ? "" : " Phản hồi: " + cleanNote);
            String detailEn = approved
                    ? "The AI scenario \"" + sc.getTitle() + "\" was approved and published for learners."
                    : "The AI scenario \"" + sc.getTitle() + "\" needs changes."
                            + (cleanNote == null ? "" : " Feedback: " + cleanNote);
            notifications.send(recipientId, NotificationMessage.mandatory(
                    approved ? "Kịch bản AI đã được phê duyệt" : "Kịch bản AI cần chỉnh sửa",
                    detail,
                    NotificationType.CONTENT_REVIEW,
                    "/content/ai-scenarios/" + sc.getId()).withEnglish(
                    approved ? "AI scenario approved" : "AI scenario needs changes",
                    detailEn)
                    .withEvent(NotificationEventCode.CONTENT_REVIEW_DECISION));
        }

        return aiRoleplayService.toScenarioResponse(sc);
    }

    /** Yêu cầu sửa kịch bản đã xuất bản. */
    @Transactional
    public AiScenarioResponse requestScenarioEdit(String id, String reason, LearnerPrincipal actor) {
        if (!isContentCreator(actor)) {
            throw ContentException.forbidden(
                    "CONTENT_CREATOR_REQUIRED",
                    "Chỉ tài khoản Content Creator mới có thể yêu cầu chỉnh sửa kịch bản AI.");
        }
        if (reason == null || reason.isBlank()) {
            throw ContentException.invalid("Vui lòng nhập lý do cần chỉnh sửa kịch bản.");
        }
        AiScenario sc = scenarioRepository.findById(id)
                .orElseThrow(() -> ContentException.missing("SCENARIO_NOT_FOUND"));
        if (sc.getCreatedBy() != null && !Objects.equals(sc.getCreatedBy(), actor.id())) {
            throw ContentException.forbidden(
                    "SCENARIO_NOT_OWNED",
                    "Bạn chỉ có thể yêu cầu chỉnh sửa kịch bản AI do mình phụ trách.");
        }
        if (!"ACTIVE".equalsIgnoreCase(sc.getStatus())) {
            throw ContentException.conflict(
                    "SCENARIO_NOT_PUBLISHED",
                    "Chỉ kịch bản đã xuất bản (ACTIVE) mới cần gửi yêu cầu mở chỉnh sửa.");
        }
        if ("PENDING".equalsIgnoreCase(sc.getEditRequestStatus())) {
            throw ContentException.conflict(
                    "EDIT_REQUEST_PENDING",
                    "Yêu cầu mở chỉnh sửa của kịch bản này đang chờ Admin duyệt.");
        }

        String cleanReason = reason.trim();
        sc.setEditRequestStatus("PENDING");
        sc.setEditRequestReason(cleanReason);
        sc.setEditRequestedBy(actor.id());
        sc.setEditRequestedAt(LocalDateTime.now());
        sc.setEditRequestReviewedBy(null);
        sc.setEditRequestReviewNote(null);
        sc.setEditRequestReviewedAt(null);
        scenarioRepository.save(sc);

        notifications.sendToRole("ADMIN", NotificationMessage.mandatory(
                "Yêu cầu chỉnh sửa kịch bản AI đã xuất bản",
                "Content Creator yêu cầu mở chỉnh sửa kịch bản AI \"" + sc.getTitle() + "\". Lý do: " + cleanReason,
                NotificationType.CONTENT_REVIEW,
                "/admin/ai-scenarios/" + sc.getId()).withEnglish(
                "Edit request for a published AI scenario",
                "A Content Creator asked to edit the AI scenario \"" + sc.getTitle() + "\". Reason: " + cleanReason)
                .withEvent(NotificationEventCode.CONTENT_REVIEW_EDIT_REQUEST));

        return aiRoleplayService.toScenarioResponse(sc);
    }

    /** Duyệt yêu cầu sửa. */
    @Transactional
    public AiScenarioResponse reviewScenarioEditRequest(String id, String decision, String note, LearnerPrincipal actor) {
        if (!isAdmin(actor)) {
            throw ContentException.forbidden(
                    "ADMIN_REQUIRED",
                    "Chỉ Admin mới có quyền xét duyệt yêu cầu chỉnh sửa kịch bản AI.");
        }
        AiScenario sc = scenarioRepository.findById(id)
                .orElseThrow(() -> ContentException.missing("SCENARIO_NOT_FOUND"));
        if (!"ACTIVE".equalsIgnoreCase(sc.getStatus())) {
            throw ContentException.conflict(
                    "SCENARIO_NOT_PUBLISHED",
                    "Kịch bản này không còn ở trạng thái đã xuất bản.");
        }
        if (!"PENDING".equalsIgnoreCase(sc.getEditRequestStatus())) {
            throw ContentException.conflict(
                    "EDIT_REQUEST_NOT_PENDING",
                    "Không có yêu cầu mở chỉnh sửa nào đang chờ duyệt cho kịch bản này.");
        }

        String normalizedDecision = decision != null ? decision.trim().toUpperCase(Locale.ROOT) : "";
        String cleanNote = (note == null || note.isBlank()) ? null : note.trim();
        boolean approved;
        if ("APPROVE".equals(normalizedDecision)) {
            sc.setEditRequestStatus("APPROVED");
            sc.setStatus("DRAFT");
            if (sc.getCreatedBy() == null && sc.getEditRequestedBy() != null) {
                sc.setCreatedBy(sc.getEditRequestedBy());
            }
            approved = true;
        } else if ("REJECT".equals(normalizedDecision)) {
            if (cleanNote == null) {
                throw ContentException.invalid("Vui lòng nhập phản hồi khi từ chối yêu cầu chỉnh sửa.");
            }
            sc.setEditRequestStatus("REJECTED");
            approved = false;
        } else {
            throw ContentException.invalid("Quyết định phải là APPROVE hoặc REJECT.");
        }

        sc.setEditRequestReviewedBy(actor.id());
        sc.setEditRequestReviewNote(cleanNote);
        sc.setEditRequestReviewedAt(LocalDateTime.now());
        scenarioRepository.save(sc);

        Long recipientId = sc.getEditRequestedBy() != null ? sc.getEditRequestedBy() : sc.getCreatedBy();
        if (recipientId != null) {
            String detail = approved
                    ? "Yêu cầu chỉnh sửa kịch bản AI \"" + sc.getTitle() + "\" đã được duyệt. Kịch bản đã chuyển về Bản nháp để bạn chỉnh sửa và gửi kiểm duyệt lại."
                    : "Yêu cầu chỉnh sửa kịch bản AI \"" + sc.getTitle() + "\" đã bị từ chối. Phản hồi: " + cleanNote;
            String detailEn = approved
                    ? "Your edit request for the AI scenario \"" + sc.getTitle() + "\" was approved. The scenario is back in Draft so you can edit it and resubmit it for review."
                    : "Your edit request for the AI scenario \"" + sc.getTitle() + "\" was rejected. Feedback: " + cleanNote;
            notifications.send(recipientId, NotificationMessage.mandatory(
                    approved ? "Đã mở quyền chỉnh sửa kịch bản AI" : "Yêu cầu chỉnh sửa kịch bản AI bị từ chối",
                    detail,
                    NotificationType.CONTENT_REVIEW,
                    "/content/ai-scenarios/" + sc.getId()).withEnglish(
                    approved ? "AI scenario editing unlocked" : "AI scenario edit request rejected",
                    detailEn)
                    .withEvent(NotificationEventCode.CONTENT_REVIEW_EDIT_DECISION));
        }

        return aiRoleplayService.toScenarioResponse(sc);
    }

    private List<String> validateScenarioReadiness(AiScenario sc) {
        List<String> issues = new ArrayList<>();
        if (sc.getTitle() == null || sc.getTitle().isBlank()) {
            issues.add("Bổ sung tên kịch bản.");
        }
        if (sc.getAiRoleName() == null || sc.getAiRoleName().isBlank()) {
            issues.add("Bổ sung tên nhân vật AI.");
        }
        if (sc.getAiRoleInitialGreeting() == null || sc.getAiRoleInitialGreeting().isBlank()) {
            issues.add("Bổ sung câu chào mở đầu của AI.");
        }
        if (sc.getObjectivesJson() == null || sc.getObjectivesJson().isBlank() || "[]".equals(sc.getObjectivesJson().trim())) {
            issues.add("Thêm ít nhất một nhiệm vụ đối thoại.");
        }
        return issues;
    }

    /** Xóa kịch bản. */
    @Transactional
    public void deleteScenario(String id, LearnerPrincipal actor) {
        AiScenario sc = scenarioRepository.findById(id)
                .orElseThrow(() -> ContentException.missing("SCENARIO_NOT_FOUND"));
        if (isAdmin(actor)) {
            if (!"ARCHIVED".equalsIgnoreCase(sc.getStatus()) && sc.getCreatedBy() != null) {
                throw ContentException.conflict(
                        "ARCHIVE_BEFORE_DELETE",
                        "Chỉ có thể xóa kịch bản đã đưa vào lưu trữ.");
            }
        } else if (isContentCreator(actor)) {
            if (sc.getCreatedBy() != null && !Objects.equals(sc.getCreatedBy(), actor.id())) {
                throw ContentException.forbidden("SCENARIO_NOT_OWNED", "Bạn chỉ có thể xóa kịch bản do mình tạo.");
            }
            if (!"DRAFT".equalsIgnoreCase(sc.getStatus()) && !"REJECTED".equalsIgnoreCase(sc.getStatus())) {
                throw ContentException.conflict(
                        "SCENARIO_NOT_DELETABLE",
                        "Chỉ kịch bản ở trạng thái Bản nháp hoặc Cần chỉnh sửa mới có thể xóa.");
            }
        } else {
            throw ContentException.forbidden("FORBIDDEN", "Không có quyền xóa kịch bản.");
        }
        sessionRepository.clearScenarioReference(id);
        scenarioRepository.deleteById(id);
    }

    /** Đổi trạng thái kịch bản. */
    @Transactional
    public AiScenarioResponse updateScenarioStatus(String id, String status, LearnerPrincipal actor) {
        if (!isAdmin(actor)) {
            throw ContentException.forbidden("ADMIN_REQUIRED", "Chỉ Admin mới được đổi trạng thái xuất bản/lưu trữ.");
        }
        AiScenario sc = scenarioRepository.findById(id)
                .orElseThrow(() -> ContentException.missing("SCENARIO_NOT_FOUND"));
        String next = status != null ? status.trim().toUpperCase(Locale.ROOT) : "";
        if (!"ACTIVE".equals(next) && !"ARCHIVED".equals(next)) {
            throw ContentException.invalid("Trạng thái chỉ hỗ trợ ACTIVE hoặc ARCHIVED.");
        }
        if ("DRAFT".equalsIgnoreCase(sc.getStatus())
                || "REVIEW".equalsIgnoreCase(sc.getStatus())
                || "REJECTED".equalsIgnoreCase(sc.getStatus())) {
            throw ContentException.conflict(
                    "SCENARIO_REVIEW_REQUIRED",
                    "Kịch bản của Content Creator phải đi qua quy trình gửi duyệt và phê duyệt.");
        }
        sc.setStatus(next);
        scenarioRepository.save(sc);
        return aiRoleplayService.toScenarioResponse(sc);
    }

    /**
     * Admin AI Reviews Audit
     */
    public List<AiReviewResponse> getReviews() {
        return reviewRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(aiTutorService::toReviewResponse)
                .collect(Collectors.toList());
    }

    /** Cập nhật trạng thái phản hồi. */
    @Transactional
    public AiReviewResponse updateReviewStatus(String reviewId, String status, String adminNote) {
        AiReview rev = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        rev.setStatus(status);
        rev.setAdminNote(adminNote);
        rev.setReviewedByAdmin(true);
        reviewRepository.save(rev);
        return aiTutorService.toReviewResponse(rev);
    }

    private String getModeDisplayName(String mode) {
        if (mode == null) return "AI Service";
        return switch (mode.toLowerCase()) {
            case "tutor" -> "Gia sư toàn diện";
            case "grammar" -> "Ngữ pháp & Sửa câu";
            case "translation" -> "Dịch thuật";
            case "conversation" -> "Luyện hội thoại";
            case "culture_guide" -> "Chỉ dẫn văn hóa";
            case "travel" -> "Du lịch sinh tồn";
            case "regional" -> "Tiếng Việt 3 miền";
            case "roleplay" -> "Kịch bản Roleplay";
            default -> mode;
        };
    }
}
