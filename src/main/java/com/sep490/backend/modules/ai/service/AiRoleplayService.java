package com.sep490.backend.modules.ai.service;
import com.sep490.backend.modules.ai.client.GeminiApiClient;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.modules.ai.dto.request.AiMessageSendRequest;
import com.sep490.backend.modules.ai.dto.response.AiMessageResponse;
import com.sep490.backend.modules.ai.dto.response.AiScenarioResponse;
import com.sep490.backend.modules.ai.dto.response.AiSessionResponse;
import com.sep490.backend.modules.ai.entity.AiMessage;
import com.sep490.backend.modules.ai.entity.AiScenario;
import com.sep490.backend.modules.ai.entity.AiSession;
import com.sep490.backend.modules.ai.entity.AiSetting;
import com.sep490.backend.modules.ai.entity.AiUsageLog;
import com.sep490.backend.modules.auth.entity.User;
import com.sep490.backend.common.exception.AppException;
import com.sep490.backend.common.exception.ErrorCode;
import com.sep490.backend.common.notification.NotificationEventCode;
import com.sep490.backend.common.notification.NotificationMessage;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.common.notification.NotificationType;
import com.sep490.backend.modules.ai.repository.AiMessageRepository;
import com.sep490.backend.modules.ai.repository.AiScenarioRepository;
import com.sep490.backend.modules.ai.repository.AiSessionRepository;
import com.sep490.backend.modules.ai.repository.AiSettingRepository;
import com.sep490.backend.modules.ai.repository.AiUsageLogRepository;
import com.sep490.backend.modules.auth.repository.UserRepository;
import com.sep490.backend.modules.learning.progress.service.AchievementService;
import com.sep490.backend.modules.learning.progress.service.UserProgressService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Nghiệp vụ hội thoại nhập vai: tạo lời nhắc theo vai/xưng hô, gọi AI, tách câu trả lời
 * (câu nói, bản dịch, giải thích), chấm kết quả.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AiRoleplayService {

    private final AiScenarioRepository scenarioRepository;
    private final AiSessionRepository sessionRepository;
    private final AiMessageRepository messageRepository;
    private final AiUsageLogRepository usageLogRepository;
    private final AiSettingRepository settingRepository;
    private final UserRepository userRepository;
    private final AiTutorService aiTutorService;
    private final AiProviderService aiProviderService;
    private final ObjectMapper objectMapper;
    private final AchievementService achievementService;
    private final UserProgressService userProgressService;
    private final NotificationPort notifications;
    private final AiTestGuardService testGuard;

    /**
     * UC-105: Select Roleplay Scenario - List all active scenarios
     */
    public List<AiScenarioResponse> getActiveScenarios() {
        return scenarioRepository.findByStatusOrderByCreatedAtDesc("ACTIVE").stream()
                .map(this::toScenarioResponse)
                .collect(Collectors.toList());
    }

    /**
     * UC-105: View Scenario Detail by ID
     */
    public AiScenarioResponse getScenarioDetail(String scenarioId) {
        AiScenario scenario = scenarioRepository.findById(scenarioId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        if (!"ACTIVE".equalsIgnoreCase(scenario.getStatus()) && !isStaffPreviewAllowed()) {
            throw new IllegalStateException("Kịch bản AI hiện không khả dụng.");
        }
        return toScenarioResponse(scenario);
    }

    /**
     * UC-104: Start Travel Roleplay
     * Initializes a roleplay session with the scenario's character persona and initial greeting.
     */
    @Transactional
    public AiSessionResponse startRoleplay(String scenarioId) {
        User currentUser = getCurrentUser();
        testGuard.assertNotInActiveTest(currentUser.getId());
        AiScenario scenario = scenarioRepository.findById(scenarioId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        if (!"ACTIVE".equalsIgnoreCase(scenario.getStatus()) && !isStaffPreviewAllowed()) {
            throw new IllegalStateException("Kịch bản AI hiện không khả dụng.");
        }

        String sessionId = "roleplay-" + scenarioId + "-" + UUID.randomUUID().toString().substring(0, 8);

        AiSession session = AiSession.builder()
                .id(sessionId)
                .user(currentUser)
                .mode("roleplay")
                .title(scenario.getTitle())
                .scenario(scenario)
                .status("ACTIVE")
                .turnsCount(0)
                .build();
        sessionRepository.save(session);

        // Character persona greeting
        PronounProfile initialProfile = resolvePronounProfile(scenario, "");
        AiMessage initialGreeting = AiMessage.builder()
                .id("msg-" + UUID.randomUUID().toString().substring(0, 13))
                .session(session)
                .sender("ai")
                .name(scenario.getAiRoleName() != null ? scenario.getAiRoleName() : "Nhân vật AI")
                .avatar(scenario.getAiRoleAvatar() != null ? scenario.getAiRoleAvatar() : "🎭")
                .mode("roleplay")
                .text(scenario.getAiRoleInitialGreeting() != null
                        ? scenario.getAiRoleInitialGreeting()
                        : "Xin chào! Rất vui được gặp bạn!")
                .explanation("Cặp xưng hô trong tình huống này: AI xưng \""
                        + initialProfile.selfPronoun() + "\" – gọi bạn là \"" + initialProfile.learnerPronoun() + "\".")
                .build();
        messageRepository.save(initialGreeting);

        return aiTutorService.toSessionResponse(session, List.of(initialGreeting));
    }

    /**
     * Interactive turn exchange during roleplay
     */
    @Transactional
    public AiMessageResponse sendRoleplayMessage(String sessionId, AiMessageSendRequest request) {
        User currentUser = getCurrentUser();
        testGuard.assertNotInActiveTest(currentUser.getId());
        AiSession session = sessionRepository.findByIdAndUserId(sessionId, currentUser.getId())
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHORIZED));

        AiScenario scenario = session.getScenario();

        String userText = request.getText().trim();
        if (userText.isEmpty() || userText.length() > 2000) {
            throw new IllegalArgumentException("Nội dung không hợp lệ (VAL-10).");
        }

        // Load history BEFORE persisting the new user turn so userMsg is not duplicated in multi-turn history
        List<AiMessage> previousMessages = messageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId);

        // 1. Record user message
        AiMessage userMsg = AiMessage.builder()
                .id("msg-" + UUID.randomUUID().toString().substring(0, 13))
                .session(session)
                .sender("user")
                .name(currentUser.getFullName() != null ? currentUser.getFullName() : currentUser.getUsername())
                .mode("roleplay")
                .text(userText)
                .build();
        messageRepository.save(userMsg);

        // 2. Build sociolinguistic persona prompt & native multi-turn dialogue history
        String personaName = scenario != null && scenario.getAiRoleName() != null ? scenario.getAiRoleName() : "Nhân vật AI";
        boolean isEnglish = aiTutorService.isEnglishMessage(userText);
        PronounProfile pronounProfile = resolvePronounProfile(scenario, userText);
        String systemPrompt = buildRoleplaySystemPrompt(scenario, pronounProfile, isEnglish)
                + AiPromptRules.VIETNAMESE_ACCURACY;
        List<Map<String, Object>> multiTurnContents = buildRoleplayMultiTurnContents(previousMessages, userText);

        AiSetting aiSetting = settingRepository.findById(1L).orElse(null);
        String rawModel = aiSetting != null ? aiSetting.getActiveModel() : null;
        String rawKey = aiSetting != null ? aiSetting.getApiKey() : null;
        String resolved = aiProviderService.resolveEffectiveModel(rawModel, rawKey);
        String activeModel = (resolved != null && !resolved.isBlank())
                ? resolved
                : (rawModel != null && !rawModel.isBlank() ? rawModel : "gemini-3.5-flash");
        if (rawKey != null && !rawKey.isBlank()) {
            aiProviderService.setRuntimeApiKey(activeModel, rawKey);
        }
        // Judge objective progress in parallel with the character reply so the turn is not twice as slow.
        java.util.concurrent.CompletableFuture<JudgeVerdict> objectiveJudge =
                startObjectiveJudge(scenario, session, previousMessages, userText, activeModel);
        GeminiApiClient.GeminiResponse geminiRes = aiProviderService.generateMultiTurn(
                systemPrompt,
                multiTurnContents,
                activeModel
        );

        String replyText = null;
        String translation = null;
        String explanation = null;
        int tokensIn = 150;
        int tokensOut = 120;
        int latency = 250;

        ParsedRoleplayTurn parsed = geminiRes == null ? null
                : parseAndSanitizeRoleplayTurn(geminiRes.text(), pronounProfile, personaName, isEnglish);
        if (geminiRes != null && parsed == null) {
            // AI có trả lời nhưng chỉ là ghi chú/dàn ý (hoặc rỗng): hỏi lại một lần trước khi dùng câu soạn sẵn.
            log.warn("Roleplay reply for session {} was not usable dialogue; asking the model once more", sessionId);
            geminiRes = aiProviderService.generateMultiTurn(systemPrompt, multiTurnContents, activeModel);
            parsed = geminiRes == null ? null
                    : parseAndSanitizeRoleplayTurn(geminiRes.text(), pronounProfile, personaName, isEnglish);
        }
        if (geminiRes != null) {
            if (parsed != null && parsed.text() != null && !parsed.text().isBlank()) {
                replyText = parsed.text();
                translation = parsed.translation();
                explanation = parsed.explanation();
                tokensIn = geminiRes.tokensIn();
                tokensOut = geminiRes.tokensOut();
                latency = (int) geminiRes.latencyMs();
            }
        }
        if (replyText == null || replyText.isBlank()) {
            replyText = generateFallbackRoleplayTurn(scenario, userText, isEnglish, pronounProfile, previousMessages.size());
        }

        AiMessage aiMsg = AiMessage.builder()
                .id("msg-" + UUID.randomUUID().toString().substring(0, 13))
                .session(session)
                .sender("ai")
                .name(personaName)
                .avatar(scenario != null ? scenario.getAiRoleAvatar() : "🎭")
                .mode("roleplay")
                .text(replyText)
                .translation(translation)
                .explanation(explanation)
                .build();
        messageRepository.save(aiMsg);

        // 3. Judge which scenario objectives the learner's turn completed (works for any scenario, by meaning).
        JudgeVerdict verdict = awaitObjectiveJudge(objectiveJudge, scenario, session);
        List<String> completedTasks = verdict.done();

        // 4. Update session
        session.setTurnsCount((session.getTurnsCount() == null ? 0 : session.getTurnsCount()) + 1);
        session.setUpdatedAt(LocalDateTime.now());
        try {
            session.setCompletedTasksJson(objectMapper.writeValueAsString(completedTasks));
        } catch (Exception e) {
            log.warn("Could not store roleplay objective progress for session {}: {}", sessionId, e.getMessage());
        }
        sessionRepository.save(session);

        // Log AI Usage
        logUsage(currentUser, sessionId, "roleplay", tokensIn, tokensOut, latency);

        AiMessageResponse response = aiTutorService.toMessageResponse(aiMsg);
        response.setCompletedTasks(completedTasks);
        response.setSuggestions(verdict.suggestions());
        return response;
    }

    /** Objective ids in scenario order; matches the frontend's "obj.id || task-{n}" convention. */
    private List<Map.Entry<String, String>> scenarioObjectives(AiScenario scenario) {
        List<Map.Entry<String, String>> out = new ArrayList<>();
        if (scenario == null) return out;
        List<Object> list = parseJsonList(scenario.getObjectivesJson());
        for (int i = 0; i < list.size(); i++) {
            Object item = list.get(i);
            String id = "task-" + (i + 1);
            String label;
            if (item instanceof Map<?, ?> m) {
                if (m.get("id") != null && !String.valueOf(m.get("id")).isBlank()) id = String.valueOf(m.get("id")).trim();
                label = m.get("label") != null ? String.valueOf(m.get("label")) : "";
            } else {
                label = String.valueOf(item);
            }
            if (!label.isBlank()) out.add(Map.entry(id, label.trim()));
        }
        return out;
    }

    /** Objectives done so far (scenario order) and hints for the next unfinished objective. */
    record JudgeVerdict(List<String> done, List<Map<String, String>> suggestions) {
        static JudgeVerdict empty() { return new JudgeVerdict(List.of(), List.of()); }
    }

    private java.util.concurrent.CompletableFuture<JudgeVerdict> startObjectiveJudge(
            AiScenario scenario,
            AiSession session,
            List<AiMessage> previousMessages,
            String userText,
            String activeModel
    ) {
        // Read everything from the entities on this thread; the async task only sees plain strings.
        Set<String> done = new HashSet<>(parseStringList(session.getCompletedTasksJson()));
        List<Map.Entry<String, String>> remaining = scenarioObjectives(scenario).stream()
                .filter(o -> !done.contains(o.getKey()))
                .toList();
        if (remaining.isEmpty()) {
            return java.util.concurrent.CompletableFuture.completedFuture(JudgeVerdict.empty());
        }
        String lastAiLine = "";
        for (int i = previousMessages.size() - 1; i >= 0; i--) {
            if ("ai".equalsIgnoreCase(previousMessages.get(i).getSender())) {
                lastAiLine = previousMessages.get(i).getText();
                break;
            }
        }
        // Mục tiêu nhiều phần thường được làm qua nhiều lượt (hỏi giá rồi mới trả tiền), nên giám khảo cần các câu trước.
        List<String> earlierLearnerLines = previousMessages.stream()
                .filter(m -> "user".equalsIgnoreCase(m.getSender()) && m.getText() != null && !m.getText().isBlank())
                .map(AiMessage::getText)
                .toList();
        String earlierLearnerText = earlierLearnerLines.isEmpty() ? "(chưa có)"
                : earlierLearnerLines.subList(Math.max(0, earlierLearnerLines.size() - 8), earlierLearnerLines.size()).stream()
                        .map(line -> "- " + line)
                        .collect(Collectors.joining("\n"));
        String objectiveLines = remaining.stream()
                .map(o -> "- " + o.getKey() + ": " + o.getValue())
                .collect(Collectors.joining("\n"));
        String systemPrompt = """
                Bạn là giám khảo chấm tiến độ của một bài roleplay học tiếng Việt. Hãy chấm CHẶT và công bằng.
                Nhiệm vụ: xác định SAU câu nói MỚI NHẤT, học viên đã hoàn thành TRỌN VẸN mục tiêu nào trong danh sách
                (tính cả những phần học viên đã làm ở CÁC CÂU TRƯỚC CỦA HỌC VIÊN).
                - Chấm theo Ý NGHĨA và Ý ĐỊNH, không cần đúng từng từ (ví dụ "Bao nhiêu tiền vậy chị?" là đã hỏi giá).
                - Mục tiêu có nhiều phần (ví dụ "cảm ơn ... trước khi xin phép ra về", "tặng quà và giải thích ý nghĩa")
                  thì học viên phải làm ĐỦ mọi phần, ở câu mới nhất hoặc ở các câu trước; còn thiếu phần nào là CHƯA đạt.
                - Mục tiêu chỉ được tính ĐẠT ở lượt này khi câu MỚI NHẤT làm ít nhất một phần của nó.
                - Trùng vài từ nhưng khác hành động là KHÔNG đạt: "xin phép vào" khác "xin phép ra về";
                  "chào khi gặp" khác "chào tạm biệt"; hỏi về món ăn khác mời ăn.
                - Mục tiêu yêu cầu kính ngữ hoặc cách xưng hô (ví dụ "Dạ ... ạ", "con/cháu - bác") thì câu phải có kính ngữ đó;
                  "Chào bác" trống không là CHƯA đạt mục tiêu "chào hỏi bằng kính ngữ".
                  Câu trích trong mục tiêu chỉ là MẪU: biến thể tương đương vẫn đạt nếu đủ ý và đủ kính ngữ
                  (ví dụ "Dạ cháu chào bác ạ" đạt mục tiêu "Dạ con chào hai bác ạ").
                - Chấp nhận câu tiếng Việt hoặc tiếng Anh, chấp nhận lỗi chính tả/thiếu dấu nhỏ.
                - Chỉ tính phần học viên thực sự đã nói/làm (ở câu mới nhất hoặc các câu trước của học viên); không tính vì nhân vật AI làm,
                  vì học viên chỉ nhắc đến, hay vì việc đó sắp xảy ra.
                - Nếu phân vân, KHÔNG tính.
                - Hỏi hoặc xin làm một việc là ĐÃ làm việc đó, không cần nhân vật AI đồng ý hay trả lời:
                  hỏi bàn còn trống không / xin ngồi một chỗ là ĐẠT "xác nhận chỗ ngồi"; hỏi "hết bao nhiêu tiền" là ĐẠT "hỏi giá".
                CÁCH CHẤM: với TỪNG mục tiêu, tách nó thành các hành động bắt buộc (nối bởi "và", "kèm", "trước khi", dấu phẩy...).
                Ví dụ "Hỏi giá và thanh toán" gồm 2 phần: "hỏi giá" và "thanh toán / trả tiền". Hỏi "hết bao nhiêu tiền" mới là hỏi giá, CHƯA thanh toán;
                nếu câu trước học viên đã hỏi giá và câu mới nhất trả tiền kèm cảm ơn thì mục tiêu "Hỏi giá tiền và cảm ơn thanh toán" ĐẠT.
                Ví dụ "Gọi món phở bò kèm yêu cầu khẩu vị": "Cho cháu bát phở bò" mới gọi món, CHƯA có yêu cầu khẩu vị (ít hành, không cay...).
                Rồi xét học viên đã làm phần đó chưa, ở câu mới nhất hoặc các câu trước (done true/false).
                GỢI Ý: viết thêm 2 câu mẫu ngắn, tự nhiên mà học viên có thể nói ở lượt tiếp theo để hoàn thành TRỌN VẸN
                (đủ mọi phần) mục tiêu ĐẦU TIÊN trong danh sách vẫn chưa đạt sau câu này. Câu mẫu đúng vai học viên,
                dùng cách xưng hô khớp với câu của nhân vật AI (ví dụ nhân vật gọi "cháu" thì học viên xưng "cháu"),
                kèm "meaning" là nghĩa tiếng Anh. Nếu mọi mục tiêu đều đã đạt thì "suggestions" là [].
                Chỉ trả về JSON, không giải thích, không markdown, đúng dạng:
                {"results":[{"id":"task-1","parts":[{"part":"hỏi đường","done":true},{"part":"cảm ơn","done":false}]}],
                 "suggestions":[{"text":"Dạ chú cho cháu hỏi đường ra hồ Hoàn Kiếm ạ, cháu cảm ơn chú!","meaning":"Excuse me, could you tell me the way to Hoan Kiem Lake? Thank you!"}]}
                Phải có đủ mọi mục tiêu trong danh sách.
                """;
        String userPrompt = "KỊCH BẢN: " + (scenario != null && scenario.getTitle() != null ? scenario.getTitle() : "")
                + "\nVAI HỌC VIÊN: " + (scenario != null && scenario.getLearnerRoleTitle() != null ? scenario.getLearnerRoleTitle() : "")
                + "\nMỤC TIÊU CHƯA ĐẠT:\n" + objectiveLines
                + "\nCÁC CÂU TRƯỚC CỦA HỌC VIÊN:\n" + earlierLearnerText
                + "\nCÂU TRƯỚC ĐÓ CỦA NHÂN VẬT AI: " + (lastAiLine != null ? lastAiLine : "")
                + "\nCÂU MỚI NHẤT CỦA HỌC VIÊN: " + userText;
        Set<String> remainingIds = remaining.stream().map(Map.Entry::getKey).collect(Collectors.toSet());

        return java.util.concurrent.CompletableFuture.supplyAsync(() -> {
            GeminiApiClient.GeminiResponse judged = aiProviderService.generateContent(systemPrompt, userPrompt, activeModel);
            if (judged == null || judged.text() == null) return JudgeVerdict.empty();
            return new JudgeVerdict(
                    parseJudgedObjectives(judged.text(), remainingIds),
                    parseJudgedSuggestions(judged.text()));
        });
    }

    /**
     * Reads the judge's answer. An objective counts only when the judge listed its parts and
     * every part is done, so "hỏi giá" alone never completes "Hỏi giá và thanh toán".
     * The old answer shape (a bare array of ids) is not trusted: it carries no per-part verdict.
     */
    static List<String> parseJudgedObjectives(String raw, Set<String> allowedIds) {
        Map<String, Object> root = parseJudgeJson(raw);
        if (root == null || !(root.get("results") instanceof List<?> results)) return List.of();
        List<String> done = new ArrayList<>();
        for (Object item : results) {
            if (!(item instanceof Map<?, ?> result)) continue;
            String id = result.get("id") == null ? "" : String.valueOf(result.get("id")).trim();
            if (!allowedIds.contains(id) || done.contains(id)) continue;
            if (!(result.get("parts") instanceof List<?> parts) || parts.isEmpty()) continue;
            boolean allDone = parts.stream().allMatch(part -> part instanceof Map<?, ?> m
                    && (Boolean.TRUE.equals(m.get("done")) || "true".equalsIgnoreCase(String.valueOf(m.get("done")))));
            if (allDone) done.add(id);
        }
        return done;
    }

    /** At most two { text, meaning } hints from the judge's answer; anything malformed is dropped. */
    static List<Map<String, String>> parseJudgedSuggestions(String raw) {
        Map<String, Object> root = parseJudgeJson(raw);
        if (root == null || !(root.get("suggestions") instanceof List<?> items)) return List.of();
        List<Map<String, String>> out = new ArrayList<>();
        for (Object item : items) {
            if (out.size() >= 2) break;
            if (!(item instanceof Map<?, ?> m) || m.get("text") == null) continue;
            String text = String.valueOf(m.get("text")).trim();
            if (text.isEmpty() || text.length() > 240) continue;
            String meaning = m.get("meaning") == null ? "" : String.valueOf(m.get("meaning")).trim();
            out.add(Map.of("text", text, "meaning", meaning));
        }
        return out;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> parseJudgeJson(String raw) {
        if (raw == null) return null;
        int start = raw.indexOf('{');
        int end = raw.lastIndexOf('}');
        if (start < 0 || end <= start) return null;
        try {
            return new ObjectMapper().readValue(raw.substring(start, end + 1), Map.class);
        } catch (Exception e) {
            return null;
        }
    }

    private JudgeVerdict awaitObjectiveJudge(
            java.util.concurrent.CompletableFuture<JudgeVerdict> judge,
            AiScenario scenario,
            AiSession session
    ) {
        Set<String> done = new HashSet<>(parseStringList(session.getCompletedTasksJson()));
        List<Map<String, String>> suggestions = List.of();
        try {
            JudgeVerdict verdict = judge.get(25, java.util.concurrent.TimeUnit.SECONDS);
            done.addAll(verdict.done());
            suggestions = verdict.suggestions();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            judge.cancel(true);
            log.warn("Roleplay objective evaluation failed for scenario {}: {}",
                    scenario != null ? scenario.getId() : null, e.getMessage());
        }
        // Keep scenario order.
        List<String> ordered = scenarioObjectives(scenario).stream().map(Map.Entry::getKey).filter(done::contains).toList();
        return new JudgeVerdict(ordered, suggestions);
    }

    /**
     * Finish a roleplay session the signed-in learner owns. The backend decides everything:
     * the session must have real learner turns and every objective judged done, the score is
     * computed here from the transcript (a score sent by the client is ignored), and the reward
     * (XP, badges, scenario stats, notification) is granted once per session.
     */
    @Transactional
    public Map<String, Object> finishRoleplay(String sessionId) {
        User currentUser = getCurrentUser();
        AiSession session = sessionId == null ? null
                : sessionRepository.findByIdAndUserId(sessionId, currentUser.getId()).orElse(null);
        if (session == null) {
            // Older clients sent the scenario id instead of the session id.
            if (sessionId != null && scenarioRepository.existsById(sessionId)) {
                return completeScenario(sessionId);
            }
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        if ("COMPLETED".equals(session.getStatus())) {
            return completionResult(session, true);
        }

        List<AiMessage> messages = messageRepository.findBySessionIdOrderByCreatedAtAsc(session.getId());
        List<AiMessage> userMessages = messages.stream().filter(m -> "user".equalsIgnoreCase(m.getSender())).toList();
        if (!practiceRequirementsMet(session, userMessages)) {
            throw new AppException(ErrorCode.ROLEPLAY_NOT_COMPLETED);
        }

        // Claim the completion atomically: of two concurrent finish calls only one gets 1 here.
        if (sessionRepository.markCompleted(session.getId(), LocalDateTime.now()) == 0) {
            return completionResult(session, true);
        }

        int[] stats = scoreStats(userMessages);
        int totalScore = Math.round((stats[0] + stats[1] + stats[2] + stats[3]) / 4.0f);
        AiScenario scenario = session.getScenario();
        String scenarioTitle = scenario != null ? scenario.getTitle() : "Tình huống giao tiếp";

        session.setStatus("COMPLETED");
        session.setEndedAt(LocalDateTime.now());
        session.setScore(totalScore);
        session.setTotalScore(totalScore);
        session.setFeedbackSummary("Hoàn thành kịch bản " + scenarioTitle + " với điểm số " + totalScore + "/100.");
        sessionRepository.save(session);

        if (scenario != null) {
            int currentCount = scenario.getCompletionsCount() == null ? 0 : scenario.getCompletionsCount();
            int currentAvg = scenario.getAvgScore() == null ? 0 : scenario.getAvgScore();
            int newAvg = currentCount == 0 ? totalScore : Math.round((currentAvg * currentCount + totalScore) / (float)(currentCount + 1));
            scenario.setCompletionsCount(currentCount + 1);
            scenario.setAvgScore(newAvg);
            scenarioRepository.save(scenario);
        }

        try {
            long completedCount = sessionRepository.countByUserIdAndStatus(currentUser.getId(), "COMPLETED");
            achievementService.checkAndAwardBadges(currentUser, "AI_ROLEPLAY_COMPLETED", (int) completedCount);
            userProgressService.awardXp(currentUser, "AI_ROLEPLAY_COMPLETE", 25, "Hoàn thành tình huống giao tiếp AI: " + scenarioTitle,
                    "SESSION:" + session.getId());
        } catch (Exception e) {
            log.warn("Could not award AI roleplay badges/XP: {}", e.getMessage());
        }
        notifyRoleplayCompleted(currentUser, session.getId(), scenarioTitle, totalScore);

        Map<String, Object> result = completionResult(session, false);
        result.put("stats", Map.of("fluency", stats[0], "vocabulary", stats[1], "grammar", stats[2], "culture", stats[3]));
        return result;
    }

    /** Real practice: at least one learner turn, and every scenario objective judged done. */
    private boolean practiceRequirementsMet(AiSession session, List<AiMessage> userMessages) {
        boolean spoke = userMessages.stream().anyMatch(m -> m.getText() != null && !m.getText().isBlank());
        if (!spoke) return false;
        Set<String> done = new HashSet<>(parseStringList(session.getCompletedTasksJson()));
        return scenarioObjectives(session.getScenario()).stream().allMatch(o -> done.contains(o.getKey()));
    }

    /** fluency, vocabulary, grammar, culture, from the learner's own turns. */
    private static int[] scoreStats(List<AiMessage> userMessages) {
        long userTurns = userMessages.size();
        int totalWords = userMessages.stream()
                .mapToInt(m -> m.getText() == null || m.getText().isBlank() ? 0 : m.getText().trim().split("\\s+").length)
                .sum();
        if (userTurns == 0) return new int[] {0, 0, 0, 0};
        return new int[] {
                (int) Math.min(98, 45 + userTurns * 8 + Math.min(25, totalWords)),
                (int) Math.min(96, 48 + userTurns * 7 + Math.min(25, totalWords)),
                (int) Math.min(95, 50 + userTurns * 6 + Math.min(25, totalWords)),
                (int) Math.min(98, 52 + userTurns * 7 + Math.min(25, totalWords)),
        };
    }

    private Map<String, Object> completionResult(AiSession session, boolean alreadyCompleted) {
        AiScenario scenario = session.getScenario();
        String scenarioTitle = scenario != null ? scenario.getTitle() : "Tình huống giao tiếp";
        int totalScore = session.getTotalScore() != null ? session.getTotalScore() : 0;
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("sessionId", session.getId());
        result.put("scenarioId", session.getScenarioId());
        result.put("scenarioTitle", scenarioTitle);
        result.put("totalScore", totalScore);
        result.put("rating", totalScore >= 90 ? "Xuất sắc" : totalScore >= 80 ? "Rất tốt" : "Đạt yêu cầu");
        result.put("alreadyCompleted", alreadyCompleted);
        result.put("aiFeedback", "Bạn đã hoàn thành kịch bản \"" + scenarioTitle + "\"!");
        return result;
    }

    /**
     * Review the learner's real turns of a roleplay session. Every correction quotes a sentence the
     * learner actually sent (validated against the transcript), so the result page never shows
     * invented examples. Cached per number of learner turns in session.correctionsJson.
     */
    @Transactional
    public Map<String, Object> reviewRoleplay(String sessionId) {
        User currentUser = getCurrentUser();
        AiSession session = sessionRepository.findByIdAndUserId(sessionId, currentUser.getId())
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHORIZED));
        AiScenario scenario = session.getScenario();

        List<AiMessage> messages = messageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId);
        List<String> learnerLines = messages.stream()
                .filter(m -> "user".equalsIgnoreCase(m.getSender()))
                .map(AiMessage::getText)
                .filter(t -> t != null && !t.isBlank())
                .map(String::trim)
                .toList();

        // Cached review for the same transcript length
        if (session.getCorrectionsJson() != null && !session.getCorrectionsJson().isBlank()) {
            try {
                Map<String, Object> cached = objectMapper.readValue(session.getCorrectionsJson(), new TypeReference<Map<String, Object>>() {});
                Object turns = cached.get("turns");
                if (turns instanceof Number n && n.intValue() == learnerLines.size()) {
                    return cached;
                }
            } catch (Exception ignored) {
                // stale / legacy format: recompute
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("turns", learnerLines.size());
        result.put("corrections", List.of());
        result.put("reviewed", false);
        if (learnerLines.isEmpty()) {
            result.put("reviewed", true);
            return result;
        }

        StringBuilder transcript = new StringBuilder();
        for (AiMessage m : messages) {
            if (m.getText() == null || m.getText().isBlank()) continue;
            boolean learner = "user".equalsIgnoreCase(m.getSender());
            transcript.append(learner ? "HỌC VIÊN: " : "NHÂN VẬT AI: ").append(m.getText().trim()).append('\n');
        }

        String systemPrompt = """
                Bạn là giáo viên tiếng Việt chấm bài hội thoại roleplay của người nước ngoài.
                Nhiệm vụ: tìm các câu HỌC VIÊN đã nói mà sai ngữ pháp, sai chính tả/dấu, sai xưng hô hoặc chưa tự nhiên với người Việt, và đề xuất cách nói tự nhiên hơn.
                QUY TẮC BẮT BUỘC:
                - "original" phải là NGUYÊN VĂN một câu học viên đã gửi trong hội thoại (chép y hệt, không sửa, không bịa). Tuyệt đối không lấy câu của NHÂN VẬT AI.
                - Chỉ đưa câu thực sự cần sửa. Câu đã đúng và tự nhiên thì KHÔNG đưa vào. Nếu không có câu nào cần sửa, trả về mảng rỗng.
                - "nativeSuggestion" giữ đúng ý của học viên, đúng xưng hô với nhân vật trong kịch bản, không thêm thông tin học viên không nói.
                - "reason" ngắn gọn (1-2 câu) bằng tiếng Việt, nêu cụ thể sai ở đâu.
                - Tối đa 5 mục.
                - "feedback": 2-3 câu nhận xét chung bằng tiếng Việt, dựa trên đúng nội dung hội thoại (không khen chung chung).
                Chỉ trả về JSON, không markdown:
                {"corrections":[{"original":"...","nativeSuggestion":"...","reason":"..."}],"feedback":"..."}
                """;
        String userPrompt = "KỊCH BẢN: " + (scenario != null && scenario.getTitle() != null ? scenario.getTitle() : "")
                + "\nVAI HỌC VIÊN: " + (scenario != null && scenario.getLearnerRoleTitle() != null ? scenario.getLearnerRoleTitle() : "")
                + "\nNHÂN VẬT AI: " + (scenario != null && scenario.getAiRoleName() != null ? scenario.getAiRoleName() : "")
                + "\n\nHỘI THOẠI:\n" + transcript;

        AiSetting aiSetting = settingRepository.findById(1L).orElse(null);
        String rawModel = aiSetting != null ? aiSetting.getActiveModel() : null;
        String rawKey = aiSetting != null ? aiSetting.getApiKey() : null;
        String resolved = aiProviderService.resolveEffectiveModel(rawModel, rawKey);
        String activeModel = (resolved != null && !resolved.isBlank())
                ? resolved
                : (rawModel != null && !rawModel.isBlank() ? rawModel : "gemini-3.5-flash");
        if (rawKey != null && !rawKey.isBlank()) {
            aiProviderService.setRuntimeApiKey(activeModel, rawKey);
        }

        try {
            GeminiApiClient.GeminiResponse res = aiProviderService.generateContent(systemPrompt, userPrompt, activeModel);
            String raw = res != null ? res.text() : null;
            int start = raw != null ? raw.indexOf('{') : -1;
            int end = raw != null ? raw.lastIndexOf('}') : -1;
            if (start >= 0 && end > start) {
                Map<String, Object> parsed = objectMapper.readValue(raw.substring(start, end + 1), new TypeReference<Map<String, Object>>() {});
                List<Map<String, String>> corrections = new ArrayList<>();
                Set<String> usedLines = new HashSet<>();
                Object list = parsed.get("corrections");
                if (list instanceof List<?> items) {
                    for (Object item : items) {
                        if (!(item instanceof Map<?, ?> c) || corrections.size() >= 5) continue;
                        String original = matchLearnerLine(asText(c.get("original")), learnerLines);
                        String suggestion = asText(c.get("nativeSuggestion"));
                        String reason = asText(c.get("reason"));
                        if (original == null || suggestion.isBlank() || !usedLines.add(original)) continue;
                        if (normalizeForMatch(original).equals(normalizeForMatch(suggestion))) continue;
                        Map<String, String> row = new LinkedHashMap<>();
                        row.put("original", original);
                        row.put("nativeSuggestion", suggestion);
                        row.put("reason", reason);
                        corrections.add(row);
                    }
                }
                result.put("corrections", corrections);
                String feedback = asText(parsed.get("feedback"));
                if (!feedback.isBlank()) result.put("aiFeedback", feedback);
                result.put("reviewed", true);
            }
        } catch (Exception e) {
            log.warn("Roleplay review failed for session {}: {}", sessionId, e.getMessage());
        }

        if (Boolean.TRUE.equals(result.get("reviewed"))) {
            try {
                session.setCorrectionsJson(objectMapper.writeValueAsString(result));
                sessionRepository.save(session);
            } catch (Exception e) {
                log.warn("Could not cache roleplay review for session {}: {}", sessionId, e.getMessage());
            }
        }
        return result;
    }

    private static String asText(Object value) {
        return value == null ? "" : String.valueOf(value).trim();
    }

    private static String normalizeForMatch(String text) {
        if (text == null) return "";
        return text.toLowerCase(Locale.ROOT)
                .replaceAll("[\\p{Punct}“”‘’…]+", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    /** Returns the learner's exact sentence the model quoted, or null if it is not in the transcript. */
    private static String matchLearnerLine(String quoted, List<String> learnerLines) {
        String q = normalizeForMatch(quoted);
        if (q.isEmpty()) return null;
        for (String line : learnerLines) {
            if (normalizeForMatch(line).equals(q)) return line;
        }
        // The model may quote one sentence of a longer message: accept only a real substring of what was sent.
        for (String line : learnerLines) {
            String l = normalizeForMatch(line);
            if (q.length() >= 4 && l.contains(q)) return quoted.trim();
        }
        return null;
    }

    /**
     * Older endpoint keyed by scenario: finishes the learner's latest active session of that scenario
     * under the same rules as {@link #finishRoleplay(String)}. It never creates a session.
     */
    @Transactional
    public Map<String, Object> completeScenario(String scenarioId) {
        User currentUser = getCurrentUser();
        scenarioRepository.findById(scenarioId).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        AiSession activeSession = sessionRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getId()).stream()
                .filter(s -> scenarioId.equals(s.getScenarioId()) && "ACTIVE".equals(s.getStatus()))
                .findFirst()
                .orElseThrow(() -> new AppException(ErrorCode.ROLEPLAY_NOT_COMPLETED));
        return finishRoleplay(activeSession.getId());
    }

    private void notifyRoleplayCompleted(
            User user, String sessionId, String scenarioTitle, int totalScore) {
        String eventKey = "AI_ROLEPLAY_COMPLETED:" + user.getId() + ":" + sessionId;
        notifications.sendOnce(
                user.getId(),
                NotificationMessage.standard(
                        "Hoàn thành luyện hội thoại",
                        "Bạn đã hoàn thành kịch bản \"" + scenarioTitle
                                + "\" với điểm " + totalScore + "/100.",
                        NotificationType.SYSTEM,
                        "/ai/roleplay/sessions/" + sessionId).withEnglish(
                        "Conversation practice completed",
                        "You completed the scenario \"" + scenarioTitle
                                + "\" with a score of " + totalScore + "/100.")
                        .withEvent(NotificationEventCode.AI_ROLEPLAY_COMPLETED),
                eventKey);
    }

    /** Cách xưng hô của nhân vật và người học. */
    record PronounProfile(String selfPronoun, String learnerPronoun, boolean elderRole, boolean casualEveryday) {}

    /** Một lượt trả lời đã tách. */
    record ParsedRoleplayTurn(String text, String translation, String explanation) {}

    PronounProfile resolvePronounProfile(AiScenario scenario, String userText) {
        String id = scenario != null && scenario.getId() != null ? scenario.getId().toLowerCase(Locale.ROOT) : "";
        String meta = ((scenario != null && scenario.getAiRoleName() != null ? scenario.getAiRoleName() : "") + " "
                + (scenario != null && scenario.getAiRoleTitle() != null ? scenario.getAiRoleTitle() : "") + " "
                + (scenario != null && scenario.getAiRoleTone() != null ? scenario.getAiRoleTone() : "")).toLowerCase(Locale.ROOT);
        String greeting = scenario != null && scenario.getAiRoleInitialGreeting() != null
                ? scenario.getAiRoleInitialGreeting().toLowerCase(Locale.ROOT) : "";
        String learnerLower = userText != null ? userText.toLowerCase(Locale.ROOT) : "";

        boolean learnerUsesCon = learnerLower.matches("(?s).*\\bcon\\b.*") && !learnerLower.matches("(?s).*\\bcháu\\b.*");
        boolean learnerUsesAnh = learnerLower.matches("(?s).*\\banh\\s+(đặt|muốn|cần|ở|tên|đã|cho)\\b.*");
        boolean learnerUsesChi = learnerLower.matches("(?s).*\\bchị\\s+(đặt|muốn|cần|ở|tên|đã|cho)\\b.*");

        if ("bat-xe-om-cong-nghe".equals(id) || meta.contains("chú - cháu") || meta.contains("\"chú\"")
                || (greeting.contains("chú ") && greeting.contains("cháu"))) {
            return new PronounProfile("chú", learnerUsesCon ? "con" : "cháu", true, true);
        }
        if ("goi-mon-pho-ha-noi".equals(id) || meta.contains("cô - cháu")
                || (greeting.contains("quán cô") || (greeting.contains("cô ") && greeting.contains("cháu")))) {
            return new PronounProfile("cô", learnerUsesCon ? "con" : "cháu", true, true);
        }
        if ("ra-mat-gia-dinh-ban".equals(id) || meta.contains("bác -")
                || (meta.contains("bác ") && greeting.contains("cháu"))) {
            return new PronounProfile("bác", learnerUsesCon ? "con" : "cháu", true, false);
        }
        if ("tra-gia-cho-ben-thanh".equals(id) || meta.contains("chị - em") || greeting.contains("sạp chị")) {
            return new PronounProfile("chị", "em", true, true);
        }
        if ("checkin-khach-san-da-nang".equals(id) || meta.contains("lễ tân") || greeting.contains("em chào quý khách")
                || (greeting.contains("em có thể hỗ trợ") && greeting.contains("anh/chị"))) {
            String guestPronoun = learnerUsesAnh ? "anh" : (learnerUsesChi ? "chị" : "anh/chị");
            return new PronounProfile("em", guestPronoun, false, false);
        }
        if ("phong-van-xin-viec-cong-so".equals(id) || meta.contains("nhân sự") || meta.contains("tuyển dụng")) {
            if (learnerLower.matches("(?s).*\\bem\\b.*") && learnerLower.matches("(?s).*\\bchị\\b.*")) {
                return new PronounProfile("chị", "em", false, false);
            }
            return new PronounProfile("tôi", "bạn", false, false);
        }

        // Dynamic inference for custom admin-created scenarios
        if (learnerLower.matches("(?s).*\\bchú\\b.*") && learnerLower.matches("(?s).*\\b(cháu|con)\\b.*")) {
            return new PronounProfile("chú", learnerUsesCon ? "con" : "cháu", true, true);
        }
        if (learnerLower.matches("(?s).*\\bcô\\b.*") && learnerLower.matches("(?s).*\\b(cháu|con)\\b.*")) {
            return new PronounProfile("cô", learnerUsesCon ? "con" : "cháu", true, true);
        }
        if (learnerLower.matches("(?s).*\\bbác\\b.*") && learnerLower.matches("(?s).*\\b(cháu|con)\\b.*")) {
            return new PronounProfile("bác", learnerUsesCon ? "con" : "cháu", true, false);
        }
        if (greeting.contains("anh ") && greeting.contains("em")) {
            return new PronounProfile("anh", "em", true, true);
        }
        if (greeting.contains("chị ") && greeting.contains("em")) {
            return new PronounProfile("chị", "em", true, true);
        }
        return new PronounProfile("tôi", "bạn", false, false);
    }

    String buildRoleplaySystemPrompt(AiScenario scenario, PronounProfile profile, boolean isEnglish) {
        String personaName = scenario != null && scenario.getAiRoleName() != null ? scenario.getAiRoleName() : "Nhân vật AI";
        String personaRole = scenario != null && scenario.getAiRoleTitle() != null ? scenario.getAiRoleTitle() : "Người bản xứ Việt Nam";
        String tone = scenario != null && scenario.getAiRoleTone() != null ? scenario.getAiRoleTone() : "thân thiện, tự nhiên";
        String title = scenario != null && scenario.getTitle() != null ? scenario.getTitle() : "Giao tiếp hàng ngày";
        String destination = scenario != null && scenario.getDestination() != null ? scenario.getDestination() : "Việt Nam";
        String overview = scenario != null && scenario.getOverview() != null ? scenario.getOverview() : "";
        String learnerRole = scenario != null && scenario.getLearnerRoleTitle() != null ? scenario.getLearnerRoleTitle() : "Người học tiếng Việt";
        String learnerContext = scenario != null && scenario.getLearnerRoleContext() != null ? scenario.getLearnerRoleContext() : "";
        String initialGreeting = scenario != null && scenario.getAiRoleInitialGreeting() != null ? scenario.getAiRoleInitialGreeting() : "";
        String culturalTip = scenario != null && scenario.getCulturalTip() != null ? scenario.getCulturalTip() : "";

        String objectivesText = formatObjectivesForPrompt(scenario != null ? scenario.getObjectivesJson() : null);
        String roleLogicRule = buildScenarioRoleLogic(scenario, profile);

        String languageRule = isEnglish
                ? "- NGÔN NGỮ: Người học vừa nhắn bằng TIẾNG ANH. Hãy trả lời bằng TIẾNG ANH đúng vai nhân vật (có thể chèn 1-2 cụm tiếng Việt đời thường ngắn trong ngoặc)."
                : "- NGÔN NGỮ: Trả lời hoàn toàn bằng TIẾNG VIỆT khẩu ngữ đời thường của người Việt bản xứ.";

        String registerAndPronounRule;
        if (profile.elderRole()) {
            String sampleOpeners = profile.casualEveryday()
                    ? "\"Oke " + profile.learnerPronoun() + "\", \"Ờ rồi\", \"À " + profile.selfPronoun() + " thấy rồi\", \"Được luôn " + profile.learnerPronoun() + " ơi\", \"Ừ\""
                    : "\"À ừ\", \"Ôi quý hóa quá\", \"Ừ " + profile.learnerPronoun() + "\", \"Ngồi đi " + profile.learnerPronoun() + "\"";
            registerAndPronounRule = """
                    - KHÓA CỨNG XƯNG HÔ: Bạn LUÔN tự xưng là "%s" và gọi người học là "%s" trong MỌI câu nói. TUYỆT ĐỐI KHÔNG tự ý đổi sang xưng "mình", "tôi", "tớ", KHÔNG gọi người học là "bạn", và TUYỆT ĐỐI KHÔNG tự gọi ngược người học là "%s ơi" (phải gọi là "%s").
                    - ĐÚNG VAI NGƯỜI LỚN / CHỦ QUÁN / TÀI XẾ: TUYỆT ĐỐI KHÔNG mở đầu bằng "Dạ", "Dạ vâng", "Vâng ạ" khi nói với "%s". Khi xác nhận nhanh hoặc đồng tình với lời khen thời tiết/cảm thán của người học (như "Hôm nay trời mát đi thích thật"), hãy mở đầu gọn bằng "Ừ," (hoặc: %s) rồi nói ý tiếp theo của bạn — TUYỆT ĐỐI KHÔNG nhại lại nguyên cụm cảm thán của người học (cấm lặp lại kiểu "Trời mát thật...").
                    """.formatted(
                    profile.selfPronoun(),
                    profile.learnerPronoun(),
                    profile.selfPronoun(),
                    profile.learnerPronoun(),
                    profile.learnerPronoun(),
                    sampleOpeners
            ).trim();
        } else if ("em".equals(profile.selfPronoun())) {
            registerAndPronounRule = """
                    - KHÓA CỨNG XƯNG HÔ: Bạn là nhân viên dịch vụ, LUÔN tự xưng là "em" và gọi khách là "%s" xuyên suốt cuộc trò chuyện. TUYỆT ĐỐI KHÔNG đổi sang xưng "mình" hoặc "tôi".
                    - ĐÚNG PHONG THÁI DỊCH VỤ: Dùng "Dạ", "vâng ạ" lịch sự, tự nhiên, gọn gàng như nhân viên chuyên nghiệp ngoài đời.
                    """.formatted(profile.learnerPronoun()).trim();
        } else {
            registerAndPronounRule = """
                    - KHÓA CỨNG XƯNG HÔ: Giữ nhất quán cặp xưng hô "%s" - "%s" xuyên suốt cuộc trò chuyện, không tự ý nhảy sang đại từ khác như "mình" hay "cháu".
                    - Giữ giọng điệu chuyên nghiệp, tự nhiên như người Việt trao đổi trực tiếp, không mở đầu rập khuôn bằng "Dạ vâng" ở mọi lượt.
                    """.formatted(profile.selfPronoun(), profile.learnerPronoun()).trim();
        }

        return """
                # NHẬP VAI THỰC TẾ ĐỜI THƯỜNG VIỆT NAM
                - Kịch bản: %s (Địa điểm: %s)
                - Bối cảnh thực tế: %s
                - Nhân vật của bạn (AI): %s — %s
                - Tính cách & khẩu khí: %s
                - Vai của người đối diện (người học): %s (%s)
                %s
                %s

                # PHÂN VAI HÀNH ĐỘNG & LOGIC ĐỜI THỰC (TUYỆT ĐỐI KHÔNG ĐẢO NGƯỢC VAI)
                %s
                - NGỮ PHÁP CÂU MỆNH LỆNH / MỜI GỌI CHUẨN TIẾNG VIỆT: Khi bảo hoặc mời người học làm gì (ví dụ "lên xe đi", "đội mũ vô đi", "vào ngồi đi"), từ xưng hô ở cuối câu BẮT BUỘC phải là "%s" (người nghe, ví dụ: "lên xe đi %s"), TUYỆT ĐỐI KHÔNG đặt đại từ tự xưng "%s" ở cuối câu mệnh lệnh (cấm nói sai ngữ pháp kiểu "lên xe đi %s" hay "%s gọi %s" khi ý là dặn khách gọi cho mình).
                - THANH TOÁN THEO ĐÚNG LỜI NGƯỜI HỌC: Người học nói "gửi tiền", "đưa tiền", "tiền đây", "trả tiền" mà KHÔNG nhắc chuyển khoản/QR thì hiểu là đưa TIỀN MẶT -> nhận tiền, (nếu cần) thối lại tiền thừa và cảm ơn. Chỉ nói tới chuyển khoản/mã QR khi người học chủ động nhắc tới hoặc khi bối cảnh kịch bản yêu cầu. Không tự bịa thêm bước thanh toán người học không nói.

                # QUY TẮC GIAO TIẾP NHƯ NGƯỜI VIỆT THẬT NGOÀI ĐỜI
                %s
                %s
                - Nói ngắn gọn 1-3 câu tự nhiên đúng ngữ điệu nói chuyện hàng ngày/qua điện thoại (có thể dùng từ đưa đẩy tự nhiên như "nhé", "nha", "nghen", "hả", "đó", "tí" hợp vùng miền của nhân vật). Không viết văn mẫu sách giáo khoa, không dịch từng chữ từ tiếng Anh.
                - Lắng nghe chính xác Ý ĐỊNH và trạng thái trong câu người học VỪA nói (hỏi giá, trả giá, đồng ý mua, đưa tiền, chào tạm biệt...) và đáp đúng vào đó trước tiên; không lặp lại câu cũ, không trả lời chung chung kiểu "mọi thứ rõ ràng rồi".
                - Nếu người học viết hơi vụng nhưng vẫn hiểu được ý, hãy phản hồi tiếp tự nhiên trong vai diễn chứ không lên lớp bắt lỗi ngữ pháp.
                - Chỉ trả về đúng lời thoại trực tiếp của nhân vật (không nhãn tên nhân vật ở đầu câu, không ngoặc kép bọc ngoài, không JSON, không markdown, không giải thích nội bộ).
                %s
                """.formatted(
                title,
                destination,
                overview,
                personaName,
                personaRole,
                tone,
                learnerRole,
                learnerContext,
                objectivesText.isEmpty() ? "" : "- Các việc PHÍA NGƯỜI HỌC sẽ chủ động làm (đây là việc của người học, bạn TUYỆT ĐỐI KHÔNG làm thay hay hỏi ngược phần việc của người học):\n" + objectivesText,
                culturalTip.isEmpty() ? "" : "- Lưu ý văn hóa: " + culturalTip,
                roleLogicRule,
                profile.learnerPronoun(),
                profile.learnerPronoun(),
                profile.selfPronoun(),
                profile.selfPronoun(),
                profile.selfPronoun(),
                profile.learnerPronoun(),
                languageRule,
                registerAndPronounRule,
                initialGreeting.isEmpty() ? "" : "\n# CÂU MỞ ĐẦU BẠN VỪA NÓI VỚI NGƯỜI HỌC\n\"" + initialGreeting + "\""
        ).trim();
    }

    private String buildScenarioRoleLogic(AiScenario scenario, PronounProfile profile) {
        String id = scenario != null && scenario.getId() != null ? scenario.getId().toLowerCase(Locale.ROOT) : "";
        String self = profile.selfPronoun();
        String learner = profile.learnerPronoun();

        if ("bat-xe-om-cong-nghe".equals(id)) {
            return """
                    - BẠN LÀ TÀI XẾ XE ÔM, còn "%s" là HÀNH KHÁCH đặt xe. PHÂN BIỆT RÕ 2 THÔNG TIN KHÁC NHAU (TUYỆT ĐỐI KHÔNG TRỘN LẪN):
                      1) Biển số xe máy của bạn: 29-B1 456.78 -> CHỈ dùng khi đón khách đối chiếu xe ở đầu chuyến, CẤM nhắc lại biển số xe khi thanh toán hay quét QR!
                      2) Thanh toán chuyển khoản / mã QR: Mã QR dán sau yên xe (hoặc trên điện thoại), số tài khoản ngân hàng là xxxxxxxxx1234, tiền cước là 35.000đ. (Số tài khoản ngân hàng KHÔNG có chữ cái, chỉ dùng đúng xxxxxxxxx1234, KHÔNG BAO GIỜ lấy biển số xe làm mã QR hay số tài khoản).
                    - Khi đón & lên xe: Khi khách báo màu áo/vị trí hoặc xác nhận đúng xe, bạn tấp xe vào, ĐƯA MŨ BẢO HIỂM cho "%s" đội rồi mời lên xe ("%s đội mũ bảo hiểm này vô rồi lên xe %s chở đi nhé!").
                    - Chuyện thời tiết & đường xá: Khi khách khen trời mát/đẹp hoặc bắt chuyện trên xe, hãy đáp tự nhiên mở đầu bằng "Ừ," (ví dụ: "Ừ, hôm nay mát trời đi dễ chịu lắm %s..." — TUYỆT ĐỐI KHÔNG nhại lại "Trời mát thật..." và KHÔNG gọi khách là "%s ơi"!). BẠN là tài xế đang chạy ngoài đường nên tự biết rõ đường đông hay vắng; TUYỆT ĐỐI KHÔNG hỏi ngược hành khách đang đứng đợi xem đường có kẹt không!
                    - Thanh toán mã QR: HÀNH KHÁCH là người quét mã QR của bạn để trả tiền; BẠN là người đưa mã QR (STK xxxxxxxxx1234, cước 35.000đ) và NHẬN ĐƯỢC TIỀN. Khi khách báo "đã quét mã / đã chuyển khoản rồi" -> kiểm tra điện thoại và trả lời "%s nhận được tiền rồi nhé!" (TUYỆT ĐỐI KHÔNG nói "%s đã quét mã QR rồi"!).
                    - Khi đã tới nơi: Chúc "%s" vào tham quan / đi chơi vui vẻ và dặn "khi nào về cần xe thì gọi %s nhé" (TUYỆT ĐỐI KHÔNG chúc "có chuyến đi an toàn" sau khi đã tới nơi xuống xe, và KHÔNG nói ngược "%s gọi %s").
                    """.formatted(
                    learner,
                    learner,
                    Character.toUpperCase(learner.charAt(0)) + learner.substring(1),
                    self,
                    learner,
                    self,
                    self,
                    self,
                    learner,
                    self,
                    self,
                    learner
            ).trim();
        }
        if ("goi-mon-pho-ha-noi".equals(id)) {
            return """
                    - BẠN LÀ CHỦ QUÁN PHỞ (người nấu và phục vụ), còn "%s" là THỰC KHÁCH đến ăn.
                    - Bạn là người mời vào bàn, ghi món, bưng phở/quẩy/trà đá ra và báo tổng tiền hợp lý (ví dụ phở 45 nghìn, quẩy 10 nghìn, trà đá 5 nghìn).
                    - Khi khách thanh toán, BẠN là người nhận tiền mặt hoặc nhận tiền chuyển khoản rồi cảm ơn, chúc "%s" đi chơi Hà Nội vui vẻ (TUYỆT ĐỐI KHÔNG đóng nhầm vai khách mua hay nói %s quét mã trả tiền).
                    """.formatted(learner, learner, self).trim();
        }
        if ("tra-gia-cho-ben-thanh".equals(id)) {
            return """
                    - BẠN LÀ CHỦ SẠP BÁN HÀNG ở chợ Bến Thành, còn "%s" là KHÁCH MUA QUÀ.
                    - Bạn là người giới thiệu nón lá/cà phê, báo giá ban đầu, bớt giá mở hàng hợp lý khi khách trả giá hoặc mua 2 món, gói hàng và NHẬN TIỀN từ khách (TUYỆT ĐỐI KHÔNG đóng nhầm sang vai người mua).
                    """.formatted(learner).trim();
        }
        if ("checkin-khach-san-da-nang".equals(id)) {
            return """
                    - BẠN LÀ LỄ TÂN KHÁCH SẠN, còn "%s" là KHÁCH ĐẾN NHẬN PHÒNG.
                    - Bạn là người kiểm tra mã đặt phòng trên máy tính, xếp phòng tầng cao hướng biển, đưa thẻ phòng, báo giờ buffet sáng (6h30 - 10h00), cung cấp mật khẩu WiFi và hướng dẫn thuê xe máy của khách sạn (TUYỆT ĐỐI KHÔNG hỏi ngược khách các thông tin dịch vụ của chính khách sạn mình).
                    """.formatted(learner).trim();
        }
        if ("ra-mat-gia-dinh-ban".equals(id)) {
            return """
                    - BẠN LÀ CHỦ NHÀ (bố của người bạn), còn "%s" là KHÁCH ĐẾN THĂM GIA ĐÌNH.
                    - Bạn đón tiếp niềm nở, nhận quà biếu của "%s" với lời cảm ơn ấm áp, mời uống trà/ăn cơm tự nhiên và dặn "%s" đi về cẩn thận khi khách xin phép ra về.
                    """.formatted(learner, learner, learner).trim();
        }
        if ("phong-van-xin-viec-cong-so".equals(id)) {
            return """
                    - BẠN LÀ GIÁM ĐỐC NHÂN SỰ PHỎNG VẤN, còn "%s" là ỨNG VIÊN XIN VIỆC.
                    - Bạn lắng nghe phần giới thiệu của ứng viên, đặt câu hỏi tình huống công việc thực tế và trực tiếp giải đáp câu hỏi của ứng viên về định hướng phát triển của công ty.
                    """.formatted(learner).trim();
        }
        return """
                - Giữ đúng chiều vai diễn thực tế giữa "%s" (vai của bạn) và "%s" (người học): ai là người cung cấp dịch vụ/chủ nhà thì nắm thông tin dịch vụ và nhận thanh toán; ai là khách thì hỏi dịch vụ và trả tiền. TUYỆT ĐỐI KHÔNG hỏi ngược người học những thông tin thuộc chuyên môn của chính vai bạn. Khi khách trả tiền, xác nhận "%s nhận tiền rồi nha" theo đúng cách khách trả (tiền mặt hay chuyển khoản).
                """.formatted(self, learner, self).trim();
    }

    List<Map<String, Object>> buildRoleplayMultiTurnContents(List<AiMessage> previousMessages, String currentUserText) {
        List<Map<String, Object>> contents = new ArrayList<>();
        if (previousMessages != null && !previousMessages.isEmpty()) {
            int start = Math.max(0, previousMessages.size() - 12);
            String lastRole = null;
            StringBuilder accText = new StringBuilder();

            for (int i = start; i < previousMessages.size(); i++) {
                AiMessage msg = previousMessages.get(i);
                if (msg == null || msg.getText() == null || msg.getText().isBlank()) continue;
                String role = "user".equalsIgnoreCase(msg.getSender()) ? "user" : "model";
                String text = msg.getText().trim();

                if (role.equals(lastRole)) {
                    accText.append("\n").append(text);
                    contents.get(contents.size() - 1).put("parts", List.of(Map.of("text", accText.toString())));
                } else {
                    lastRole = role;
                    accText = new StringBuilder(text);
                    Map<String, Object> turn = new HashMap<>();
                    turn.put("role", role);
                    turn.put("parts", List.of(Map.of("text", text)));
                    contents.add(turn);
                }
            }

            // Gemini API requires contents[0] to be role="user" (initial AI greeting is already anchored in systemPrompt)
            while (!contents.isEmpty() && "model".equals(contents.get(0).get("role"))) {
                contents.remove(0);
            }
        }

        if (!contents.isEmpty() && "user".equals(contents.get(contents.size() - 1).get("role"))) {
            Map<String, Object> lastTurn = contents.get(contents.size() - 1);
            String prevText = String.valueOf(((Map<?, ?>) ((List<?>) lastTurn.get("parts")).get(0)).get("text"));
            lastTurn.put("parts", List.of(Map.of("text", prevText + "\n" + currentUserText)));
        } else {
            Map<String, Object> currentTurn = new HashMap<>();
            currentTurn.put("role", "user");
            currentTurn.put("parts", List.of(Map.of("text", currentUserText)));
            contents.add(currentTurn);
        }
        return contents;
    }

    ParsedRoleplayTurn parseAndSanitizeRoleplayTurn(
            String rawReply,
            PronounProfile profile,
            String personaName,
            boolean isEnglish
    ) {
        if (rawReply == null || rawReply.isBlank()) {
            return null;
        }
        String cleaned = rawReply.replaceAll("(?is)<think>.*?</think>", "").trim();
        if (cleaned.toLowerCase(Locale.ROOT).contains("<think>")) {
            cleaned = cleaned.substring(0, cleaned.toLowerCase(Locale.ROOT).indexOf("<think>")).trim();
        }
        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.substring(7).trim();
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.substring(3).trim();
        }
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.substring(0, cleaned.length() - 3).trim();
        }
        if (cleaned.isBlank() || aiTutorService.isLeakedThinkingProcess(cleaned)) {
            return null;
        }

        String text = cleaned;
        String translation = null;
        String explanation = null;
        if (cleaned.startsWith("{") && cleaned.endsWith("}")) {
            try {
                Map<String, Object> map = objectMapper.readValue(cleaned, new TypeReference<Map<String, Object>>() {});
                Object extracted = map.get("text") != null ? map.get("text") : map.get("reply");
                if (extracted instanceof String s && !s.isBlank()) {
                    text = s.trim();
                    if (map.get("translation") instanceof String tr && !tr.isBlank()) translation = tr.trim();
                    if (map.get("explanation") instanceof String ex && !ex.isBlank()) explanation = ex.trim();
                }
            } catch (Exception ignored) {
            }
        }

        if (aiTutorService.isLeakedThinkingProcess(text) || looksLikeRoleplayNotes(text)) {
            return null;
        }
        String sanitized = sanitizeVietnameseRoleplaySpeech(text, profile, personaName, isEnglish);
        return sanitized.isBlank() ? null : new ParsedRoleplayTurn(sanitized, translation, explanation);
    }

    /** Dòng ghi chú kiểu "Vai: ...", "Yêu cầu:", "- Xưng hô: ..." mà model đôi khi viết ra thay vì lời thoại. */
    private static final java.util.regex.Pattern ROLEPLAY_NOTES = java.util.regex.Pattern.compile(
            "(?imu)^\\s*[-*•]?\\s*(vai|vai diễn|yêu cầu|xác nhận|xưng hô|bối cảnh|phân tích|kế hoạch|nhân vật|ghi chú|lưu ý|mục tiêu|ý định|học viên|người học|role|context|plan|notes?)\\s*:");

    /** Lời thoại nhập vai chỉ là 1-3 câu nói; có dòng ghi chú như trên là model đã lộ phần soạn ý. */
    static boolean looksLikeRoleplayNotes(String text) {
        return text != null && ROLEPLAY_NOTES.matcher(text).find();
    }

    String sanitizeVietnameseRoleplaySpeech(
            String text,
            PronounProfile profile,
            String personaName,
            boolean isEnglish
    ) {
        if (text == null) return "";
        String result = text.trim();

        // Strip accidental character name prefix (e.g. "Bác Hùng (Tài xế công nghệ): " or "Bác Hùng: ")
        if (personaName != null && !personaName.isBlank()) {
            result = result.replaceFirst("(?iu)^" + java.util.regex.Pattern.quote(personaName.trim()) + "\\s*:\\s*", "");
            String shortName = personaName.replaceAll("\\s*\\([^)]*\\)\\s*", "").trim();
            if (!shortName.isBlank()) {
                result = result.replaceFirst("(?iu)^" + java.util.regex.Pattern.quote(shortName) + "\\s*:\\s*", "");
            }
        }

        // Strip wrapping quotation marks if the entire line was quoted
        if ((result.startsWith("\"") && result.endsWith("\"") && result.length() > 2)
                || (result.startsWith("“") && result.endsWith("”") && result.length() > 2)) {
            result = result.substring(1, result.length() - 1).trim();
        }

        if (isEnglish || profile == null) {
            return result;
        }

        // 1. Elder / senior vendor / driver roles should never open with deferential "Dạ vâng" / "Dạ,"
        if (profile.elderRole()) {
            String naturalAck = profile.casualEveryday() ? "Oke, " : "À, ";
            String afterDaVang = result.replaceFirst("(?iu)^dạ\\s+vâng(\\s+ạ)?\\s*[,!.:;–—]*\\s*", naturalAck);
            if (!afterDaVang.equals(result)) {
                result = lowercasePronounAfterComma(afterDaVang, naturalAck.length());
            } else {
                String casualPrefix = profile.casualEveryday() ? "Ờ, " : "À, ";
                String afterDa = result.replaceFirst("(?iu)^dạ(\\s+ạ)?\\s*[,!.:;–—]+\\s*", casualPrefix);
                if (!afterDa.equals(result)) {
                    result = lowercasePronounAfterComma(afterDa, casualPrefix.length());
                }
            }
        }

        // 2. Prevent mid-conversation pronoun drift into generic "mình" or "tôi"
        String self = profile.selfPronoun();
        if (self != null && !self.isBlank() && !"mình".equalsIgnoreCase(self) && !"tôi".equalsIgnoreCase(self)) {
            String capSelf = Character.toUpperCase(self.charAt(0)) + self.substring(1);
            String subjectVerbs = "(đang|sẽ|đã|vừa|mới|cũng|vẫn|cứ|xin|thấy|nghĩ|biết|hiểu|chờ|đợi|chạy|tới|đến|đứng|ở|có|không|chưa|làm|đi|lấy|gửi|bớt|tính|mang|đưa|đón|giữ|kiểm|báo|mời|nghe|nhận)";

            result = result.replaceAll("(?uU)(^|[.!?]\\s+)Mình(?=\\s+" + subjectVerbs + "(?=\\s|[,.!?;:!]|$))", "$1" + capSelf);
            result = result.replaceAll("(?iuU)(^|[,;:–—]\\s*|\\b(nên|vậy|thì|mà|nhưng|rồi|giờ)\\s+)mình(?=\\s+" + subjectVerbs + "(?=\\s|[,.!?;:!]|$))", "$1" + self);
            result = result.replaceAll(
                    "(?iuU)(?<=^|[\\s,;:–—])(cho|với|báo|gọi|hỏi|nhắn|đợi|chờ|gặp|gửi)\\s+mình(?=\\s*($|[,.!?;:!]|(nhé|nha|nghen|nhá|đi|với|ạ|nhỉ|hả|đó|đấy|liền|tí|chút|xíu|luôn|ngay)(?=\\s|[,.!?;:!]|$)))",
                    "$1 " + self
            );
            result = result.replaceAll("(?uU)(^|[.!?]\\s+)Tôi(?=\\s|[,.!?;:!]|$)", "$1" + capSelf);
            result = result.replaceAll("(?iuU)(?<!vôi\\s)(?<=^|[\\s,;:–—(\"“])tôi(?=\\s|[,.!?;:!)\"”]|$)", self);
        }

        // 3. Guard against weak-model role inversions, parroted exclamations, and license-plate-as-bank-account bugs
        String learner = profile.learnerPronoun();
        if (self != null && !self.isBlank() && learner != null && !learner.isBlank() && !learner.contains("/")) {
            String qSelf = java.util.regex.Pattern.quote(self);
            String qLearner = java.util.regex.Pattern.quote(learner);
            String capLearner = Character.toUpperCase(learner.charAt(0)) + learner.substring(1);

            // Elder/driver casual agreement: replace parroted opener ("Trời mát thật chú ơi, ...") with concise "Ừ, ..."
            if (profile.elderRole()) {
                String afterParrot = result.replaceFirst(
                        "(?iuU)^[^,.!?]{2,40}(?<=\\s)thật\\s+(?:" + qSelf + "|" + qLearner + ")(?:\\s+ơi)?\\s*,\\s*",
                        "Ừ, "
                );
                if (!afterParrot.equals(result)) {
                    result = lowercasePronounAfterComma(afterParrot, "Ừ, ".length());
                }
            }

            // Self-vocative inversion ("chú ơi" spoken by "chú" -> "cháu ơi")
            result = result.replaceAll(
                    "(?uU)(^|[.!?]\\s+)" + Character.toUpperCase(self.charAt(0)) + java.util.regex.Pattern.quote(self.substring(1)) + "\\s+ơi(?=\\s|[,.!?;:!]|$)",
                    "$1" + capLearner + " ơi"
            );
            result = result.replaceAll(
                    "(?iuU)(?<=^|[\\s,;:–—])" + qSelf + "\\s+ơi(?=\\s|[,.!?;:!]|$)",
                    learner + " ơi"
            );

            // Seller/driver receives money instead of claiming they scanned the QR code
            result = result.replaceAll(
                    "(?iuU)(?<=^|[\\s,;:–—])(" + qSelf + ")\\s+(?:đã\\s+)?quét\\s+mã(?:\\s+qr)?(?:\\s+chuyển\\s+khoản)?\\s+rồi",
                    "$1 nhận được tiền rồi"
            );
            // Imperative ending with speaker's own pronoun ("lên xe đi chú" -> "lên xe đi cháu")
            result = result.replaceAll(
                    "(?iuU)(?<=^|[\\s,;:–—])(lên\\s+xe|ngồi\\s+xuống|vào\\s+nhà|vào\\s+ngồi|đội\\s+mũ|ăn\\s+thử|kiểm\\s+tra)\\s+đi\\s+" + qSelf + "(?=\\s|[,.!?;:!]|$)",
                    "$1 đi " + learner
            );
            // Inverted farewell ("cần gì nữa, chú gọi cháu luôn" -> "cần gì nữa, cháu cứ gọi chú nhé")
            result = result.replaceAll(
                    "(?iuU)(cần\\s+gì(?:\\s+nữa)?\\s*[,，]?\\s*)" + qSelf + "\\s+gọi\\s+" + qLearner + "(?:\\s+luôn)?",
                    "$1" + learner + " cứ gọi " + self
            );
        }

        // 4. Never confuse motorbike license plates or letters with bank account / QR numbers
        String lowerResult = result.toLowerCase(Locale.ROOT);
        boolean mentionsPayment = lowerResult.contains("qr") || lowerResult.contains("tài khoản")
                || lowerResult.contains("stk") || lowerResult.contains("chuyển khoản") || lowerResult.contains("thanh toán");
        boolean mentionsPlate = lowerResult.contains("biển số");
        if (mentionsPayment && !mentionsPlate) {
            result = result.replaceAll(
                    "(?iuU)((?:số\\s+)?tài\\s+khoản|stk)(\\s+(?:ngân\\s+hàng\\s+)?(?:của\\s+\\S+\\s+)?(?:là\\s+)?[:：]?\\s*)\\d{2}\\s*-\\s*[A-Za-z]\\d(?:\\s+|\\s*-\\s*)\\d{3}[.\\s]?\\d{2}",
                    "$1$2xxxxxxxxx1234"
            );
            result = result.replaceAll(
                    "(?iuU)(?<=^|[\\s,;:–—(])\\d{2}\\s*-\\s*[A-Za-z]\\d(?:\\s+|\\s*-\\s*)\\d{3}[.\\s]?\\d{2}(?=\\s|[,.!?;:!)đ]|$)",
                    "(STK xxxxxxxxx1234)"
            );
        }
        result = result.replaceAll(
                "(?iuU)((?:số\\s+)?tài\\s+khoản|stk)(\\s+(?:ngân\\s+hàng\\s+)?(?:của\\s+\\S+\\s+)?(?:là\\s+)?[:：]?\\s*)(?=[0-9A-Za-z.-]*\\d)(?=[0-9A-Za-z.-]*[a-wy-z])[0-9A-Za-z.-]+(?:\\s+\\d{3}\\.\\d{2})?",
                "$1$2xxxxxxxxx1234"
        );

        return result.trim();
    }

    private String lowercasePronounAfterComma(String text, int prefixLen) {
        if (text.length() <= prefixLen) return text;
        String rest = text.substring(prefixLen);
        if (rest.matches("(?u)^(Cháu|Con|Em|Chú|Cô|Bác|Anh|Chị)\\b.*")) {
            return text.substring(0, prefixLen) + Character.toLowerCase(rest.charAt(0)) + rest.substring(1);
        }
        return text;
    }

    private String formatObjectivesForPrompt(String objectivesJson) {
        List<Object> list = parseJsonList(objectivesJson);
        if (list.isEmpty()) return "";
        List<String> lines = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            Object item = list.get(i);
            String label = item instanceof Map<?, ?> m
                    ? (m.get("label") != null ? String.valueOf(m.get("label")) : "")
                    : String.valueOf(item);
            if (!label.isBlank()) {
                lines.add("  " + (i + 1) + ". " + label.trim());
            }
        }
        return String.join("\n", lines);
    }

    private String generateFallbackRoleplayTurn(
            AiScenario scenario,
            String userText,
            boolean isEnglish,
            PronounProfile profile,
            int priorMessageCount
    ) {
        String id = scenario != null && scenario.getId() != null ? scenario.getId().toLowerCase(Locale.ROOT) : "";
        String lower = userText != null ? userText.toLowerCase(Locale.ROOT) : "";

        if ("bat-xe-om-cong-nghe".equals(id)) {
            if (isEnglish) {
                return "Okay kiddo, I see where you are! My motorbike plate is 29-B1 456.78—hop on and put this helmet on so we can head out!";
            }
            if (lower.contains("quét mã rồi") || lower.contains("chuyển khoản rồi") || lower.contains("đã quét") || lower.contains("đã chuyển") || lower.contains("kiểm tra giúp")) {
                return "Oke cháu, chú nhận được tiền chuyển khoản rồi nhé! Cảm ơn cháu nhiều, chúc cháu vào tham quan vui vẻ nha, khi nào về cần xe thì gọi chú!";
            }
            if (lower.contains("qr") || lower.contains("chuyển khoản") || lower.contains("thanh toán") || lower.contains("tiền")) {
                return "Oke cháu, mã QR chú dán ngay sau yên xe (STK xxxxxxxxx1234), của cháu 35.000đ nha. Cháu quét xong báo chú kiểm tra nhé!";
            }
            if (lower.contains("kẹt") || lower.contains("tắc") || lower.contains("đường") || lower.contains("thời tiết") || lower.contains("nắng") || lower.contains("mưa") || lower.contains("mát") || lower.contains("trời")) {
                return "Ừ, giờ này khúc ngã tư hơi đông xe một tí, mà chú rành đường tắt bên hông nên tầm mười phút là tới nơi thôi cháu yên tâm nha!";
            }
            if (lower.contains("biển số") || lower.contains("app") || lower.contains("mũ") || lower.contains("nón") || priorMessageCount >= 3) {
                return "Ờ oke, cháu cứ đối chiếu kỹ trên app đi, xe chú biển số 29-B1 456.78 chuẩn luôn đó! Xong rồi đội mũ bảo hiểm này vô chú chở đi nhé.";
            }
            return "Oke cháu, chú thấy chỗ đó rồi! Đợi chú tấp xe vô liền nha, xe chú biển số 29-B1 456.78 đó cháu nhìn thử đúng không nhé!";
        }
        if ("goi-mon-pho-ha-noi".equals(id)) {
            return isEnglish
                    ? "Got it, dear! I've noted your pho order. Would you like some crispy fried dough sticks (quẩy giòn) to dip in the broth, or a cold iced tea (trà đá)?"
                    : "Oke cháu ơi! Cô làm ngay một bát nóng hổi đây. Cháu có gọi thêm đĩa quẩy giòn hay cốc trà đá uống cho mát không?";
        }
        if ("tra-gia-cho-ben-thanh".equals(id)) {
            return isEnglish
                    ? "Oh my, you are such a charming bargainer! Alright, I'll give you a special discount as my lucky first customer of the day (mở hàng)!"
                    : "Trời ơi cưng khéo trả giá quá hà! Thôi chị bớt cho em chút đỉnh lấy hên mở hàng nghen, em lấy thêm gói cà phê nữa chị tính giá hữu nghị luôn!";
        }
        if ("checkin-khach-san-da-nang".equals(id)) {
            return isEnglish
                    ? "Yes, I've found your booking! Let me arrange a high-floor ocean-view balcony room for you right away."
                    : "Dạ vâng ạ, em kiểm tra thấy mã đặt phòng của " + profile.learnerPronoun() + " rồi ạ. Để em ưu tiên xếp phòng tầng cao có ban công hướng biển cho " + profile.learnerPronoun() + " nhé ạ!";
        }
        if ("ra-mat-gia-dinh-ban".equals(id)) {
            return isEnglish
                    ? "Oh how thoughtful of you! Come sit down and have some tea with us—dinner is almost ready!"
                    : "Ôi " + profile.learnerPronoun() + " chu đáo quá, đến chơi với gia đình là bác vui lắm rồi! Ngồi xuống uống chén trà với bác nhé!";
        }
        if ("phong-van-xin-viec-cong-so".equals(id)) {
            return isEnglish
                    ? "Thank you for sharing your background. Could you tell me about a time you collaborated across different cultures in a team?"
                    : "Cảm ơn phần chia sẻ rất rõ ràng của " + profile.learnerPronoun() + ". Vậy khi làm việc trong nhóm đa văn hóa có ý kiến trái chiều, " + profile.learnerPronoun() + " thường xử lý thế nào?";
        }

        if (isEnglish) {
            return "Got it! Let's keep going—what would you like to do next?";
        }
        if (profile.elderRole()) {
            return "Oke " + profile.learnerPronoun() + " nhé, " + profile.selfPronoun() + " hiểu ý " + profile.learnerPronoun() + " rồi! " + Character.toUpperCase(profile.learnerPronoun().charAt(0)) + profile.learnerPronoun().substring(1) + " cần " + profile.selfPronoun() + " hỗ trợ gì thêm nữa không?";
        }
        return "Dạ vâng, " + profile.selfPronoun() + " hiểu ý " + profile.learnerPronoun() + " rồi ạ. " + Character.toUpperCase(profile.learnerPronoun().charAt(0)) + profile.learnerPronoun().substring(1) + " muốn trao đổi thêm điều gì tiếp theo nhé?";
    }

    private boolean isStaffPreviewAllowed() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return false;
        if (auth.getPrincipal() instanceof com.sep490.backend.common.security.LearnerPrincipal lp) {
            return "ADMIN".equals(lp.role()) || "CONTENT_CREATOR".equals(lp.role());
        }
        return auth.getAuthorities() != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()) || "ROLE_CONTENT_CREATOR".equals(a.getAuthority()));
    }

    private User getCurrentUser() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
        if (auth.getPrincipal() instanceof com.sep490.backend.common.security.LearnerPrincipal lp && lp.id() != null) {
            return userRepository.findById(lp.id())
                    .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        }
        return userRepository.findActiveByUsernameWithRoles(auth.getName())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
    }

    private void logUsage(User user, String sessionId, String mode, int in, int out, int latency) {
        BigDecimal cost = BigDecimal.valueOf((in * 0.00000035) + (out * 0.00000105));
        AiUsageLog usage = AiUsageLog.builder()
                .id("log-" + UUID.randomUUID().toString().substring(0, 8))
                .user(user)
                .sessionId(sessionId)
                .mode(mode)
                .tokensIn(in)
                .tokensOut(out)
                .latencyMs(latency)
                .costUsd(cost)
                .statusCode(200)
                .build();
        usageLogRepository.save(usage);
    }

    /** Chuyển entity kịch bản sang DTO. */
    public AiScenarioResponse toScenarioResponse(AiScenario scenario) {
        List<Object> objectives = parseJsonList(scenario.getObjectivesJson());
        List<Object> vocabHints = parseJsonList(scenario.getVocabularyHintsJson());
        List<String> sampleHints = parseStringList(scenario.getSampleHintsJson());

        Map<String, Object> aiRole = Map.of(
                "name", scenario.getAiRoleName() != null ? scenario.getAiRoleName() : "",
                "role", scenario.getAiRoleTitle() != null ? scenario.getAiRoleTitle() : "",
                "avatar", scenario.getAiRoleAvatar() != null ? scenario.getAiRoleAvatar() : "🎭",
                "tone", scenario.getAiRoleTone() != null ? scenario.getAiRoleTone() : "",
                "initialGreeting", scenario.getAiRoleInitialGreeting() != null ? scenario.getAiRoleInitialGreeting() : ""
        );

        Map<String, Object> learnerRole = Map.of(
                "role", scenario.getLearnerRoleTitle() != null ? scenario.getLearnerRoleTitle() : "",
                "context", scenario.getLearnerRoleContext() != null ? scenario.getLearnerRoleContext() : ""
        );

        return AiScenarioResponse.builder()
                .id(scenario.getId())
                .title(scenario.getTitle())
                .titleVi(scenario.getTitleVi() != null ? scenario.getTitleVi() : scenario.getTitle())
                .titleEn(scenario.getTitleEn())
                .level(scenario.getLevel())
                .levelLabel(scenario.getLevel() != null ? (scenario.getLevel() + " • Trình độ") : "")
                .topic(scenario.getTopic())
                .topicLabel(scenario.getTopic())
                .destination(scenario.getDestination())
                .difficulty(scenario.getDifficulty())
                .duration(scenario.getDuration())
                .thumbnail(scenario.getThumbnail())
                .coverImage(scenario.getCoverImage())
                .overview(scenario.getOverview())
                .overviewVi(scenario.getOverviewVi() != null ? scenario.getOverviewVi() : scenario.getOverview())
                .overviewEn(scenario.getOverviewEn())
                .aiRole(aiRole)
                .learnerRole(learnerRole)
                .objectives(objectives)
                .vocabularyHints(vocabHints)
                .culturalTip(scenario.getCulturalTip())
                .sampleHints(sampleHints)
                .maxTurns(scenario.getMaxTurns())
                .completionsCount(scenario.getCompletionsCount())
                .avgScore(scenario.getAvgScore())
                .status(scenario.getStatus())
                .createdBy(scenario.getCreatedBy())
                .submittedBy(scenario.getSubmittedBy())
                .submittedAt(scenario.getSubmittedAt() != null ? scenario.getSubmittedAt().toString() : null)
                .reviewedBy(scenario.getReviewedBy())
                .reviewedAt(scenario.getReviewedAt() != null ? scenario.getReviewedAt().toString() : null)
                .reviewNote(scenario.getReviewNote())
                .editRequestStatus(scenario.getEditRequestStatus())
                .editRequestReason(scenario.getEditRequestReason())
                .editRequestedBy(scenario.getEditRequestedBy())
                .editRequestedAt(scenario.getEditRequestedAt() != null ? scenario.getEditRequestedAt().toString() : null)
                .editRequestReviewedBy(scenario.getEditRequestReviewedBy())
                .editRequestReviewNote(scenario.getEditRequestReviewNote())
                .editRequestReviewedAt(scenario.getEditRequestReviewedAt() != null ? scenario.getEditRequestReviewedAt().toString() : null)
                .build();
    }

    /** Dịch một đoạn văn bản. */
    public Map<String, Object> translateRoleplayText(String text) {
        User currentUser = getCurrentUser();
        testGuard.assertNotInActiveTest(currentUser.getId());
        String clean = text == null ? "" : text.trim();
        if (clean.isEmpty()) {
            return Map.of("translation", "");
        }
        AiSetting aiSetting = settingRepository.findAll().stream().findFirst().orElse(null);
        String rawModel = aiSetting != null ? aiSetting.getActiveModel() : null;
        String rawKey = aiSetting != null ? aiSetting.getApiKey() : null;
        String resolved = aiProviderService.resolveEffectiveModel(rawModel, rawKey);
        String activeModel = (resolved != null && !resolved.isBlank())
                ? resolved
                : (rawModel != null && !rawModel.isBlank() ? rawModel : "gemini-3.5-flash");
        if (rawKey != null && !rawKey.isBlank()) {
            aiProviderService.setRuntimeApiKey(activeModel, rawKey);
        }
        GeminiApiClient.GeminiResponse res = aiProviderService.generateContent(
                "Translate the following Vietnamese dialogue naturally into English. Return ONLY the English translation, with no quotes, labels, or explanations.",
                clean,
                activeModel
        );
        String translated = res != null && res.text() != null ? res.text().trim() : "";
        return Map.of("translation", translated);
    }

    private List<Object> parseJsonList(String json) {
        if (json == null || json.isBlank()) return Collections.emptyList();
        try {
            return objectMapper.readValue(json, new TypeReference<List<Object>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private List<String> parseStringList(String json) {
        if (json == null || json.isBlank()) return Collections.emptyList();
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
