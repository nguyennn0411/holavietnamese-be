package com.sep490.backend.modules.ai.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.common.exception.AppException;
import com.sep490.backend.common.exception.ErrorCode;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.common.security.LearnerPrincipal;
import com.sep490.backend.modules.ai.entity.AiMessage;
import com.sep490.backend.modules.ai.entity.AiScenario;
import com.sep490.backend.modules.ai.entity.AiSession;
import com.sep490.backend.modules.ai.repository.AiMessageRepository;
import com.sep490.backend.modules.ai.repository.AiScenarioRepository;
import com.sep490.backend.modules.ai.repository.AiSessionRepository;
import com.sep490.backend.modules.ai.repository.AiSettingRepository;
import com.sep490.backend.modules.ai.repository.AiUsageLogRepository;
import com.sep490.backend.modules.auth.entity.User;
import com.sep490.backend.modules.auth.repository.UserRepository;
import com.sep490.backend.modules.learning.progress.service.AchievementService;
import com.sep490.backend.modules.learning.progress.service.UserProgressService;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Kiểm thử điều kiện hoàn thành AI Roleplay và phần thưởng do backend quyết định.
 * Loại kiểm thử: Unit Test với repository/dịch vụ điểm giả lập.
 * Bao gồm luyện tập thật, mục tiêu, điểm từ hội thoại, quyền sở hữu và chống thưởng trùng.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AiRoleplayCompletionTests {

    @Mock AiScenarioRepository scenarioRepository;
    @Mock AiSessionRepository sessionRepository;
    @Mock AiMessageRepository messageRepository;
    @Mock AiUsageLogRepository usageLogRepository;
    @Mock AiSettingRepository settingRepository;
    @Mock UserRepository userRepository;
    @Mock AiTutorService aiTutorService;
    @Mock AiProviderService aiProviderService;
    @Spy ObjectMapper objectMapper = new ObjectMapper();
    @Mock AchievementService achievementService;
    @Mock UserProgressService userProgressService;
    @Mock NotificationPort notifications;

    @InjectMocks AiRoleplayService service;

    private User user;
    private AiScenario scenario;

    @BeforeEach
    void signIn() {
        user = new User();
        user.setId(7L);
        scenario = AiScenario.builder()
                .id("goi-mon")
                .title("Gọi món")
                .objectivesJson("[{\"id\":\"task-1\",\"label\":\"Chào\"},{\"id\":\"task-2\",\"label\":\"Gọi món\"}]")
                .completionsCount(0)
                .avgScore(0)
                .build();
        LearnerPrincipal principal = new LearnerPrincipal(7L, "learner@test.local", "", true);
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(principal, "n/a", principal.getAuthorities()));
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(sessionRepository.markCompleted(anyString(), any())).thenReturn(1);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private AiSession session(String id, String status, String doneJson) {
        AiSession s = AiSession.builder().id(id).user(user).mode("roleplay").scenario(scenario)
                .status(status).completedTasksJson(doneJson).build();
        when(sessionRepository.findByIdAndUserId(id, 7L)).thenReturn(Optional.of(s));
        return s;
    }

    private void turns(String sessionId, String... texts) {
        List<AiMessage> messages = java.util.Arrays.stream(texts)
                .map(t -> AiMessage.builder().id("m-" + t.hashCode()).sender("user").text(t).build())
                .toList();
        when(messageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId)).thenReturn(messages);
    }

    private void assertNoReward() {
        verify(userProgressService, never()).awardXp(any(), anyString(), anyInt(), anyString(), any());
        verify(scenarioRepository, never()).save(any());
        verify(notifications, never()).sendOnce(any(), any(), anyString());
    }

    // Trường hợp: Đánh dấu hoàn thành kịch bản khi học viên chưa có phiên active.
    // Mong đợi: Báo ROLEPLAY_NOT_COMPLETED, không tạo phiên hoặc trao thưởng.
    @Test
    void bug01_completingAScenarioWithoutAnActiveSessionIsRefusedAndCreatesNothing() {
        when(scenarioRepository.findById("goi-mon")).thenReturn(Optional.of(scenario));
        when(sessionRepository.findByUserIdOrderByCreatedAtDesc(7L)).thenReturn(List.of());

        assertThatThrownBy(() -> service.completeScenario("goi-mon"))
                .isInstanceOf(AppException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.ROLEPLAY_NOT_COMPLETED);
        verify(sessionRepository, never()).save(any());
        assertNoReward();
    }

    // Trường hợp: Phiên đủ mục tiêu nhưng chưa có lời thoại hoặc có lời thoại nhưng thiếu mục tiêu.
    // Mong đợi: Cả hai báo ROLEPLAY_NOT_COMPLETED, không trao thưởng.
    @Test
    void bug01_finishingWithoutPracticeOrWithUnfinishedObjectivesIsRefused() {
        session("s-empty", "ACTIVE", "[\"task-1\",\"task-2\"]");
        turns("s-empty");
        assertThatThrownBy(() -> service.finishRoleplay("s-empty"))
                .extracting("errorCode").isEqualTo(ErrorCode.ROLEPLAY_NOT_COMPLETED);

        session("s-half", "ACTIVE", "[\"task-1\"]");
        turns("s-half", "Dạ cháu chào cô ạ");
        assertThatThrownBy(() -> service.finishRoleplay("s-half"))
                .extracting("errorCode").isEqualTo(ErrorCode.ROLEPLAY_NOT_COMPLETED);
        assertNoReward();
    }

    // Trường hợp: Hoàn thành phiên hai lượt với 15 từ và đủ hai mục tiêu.
    // Mong đợi: Điểm tính từ hội thoại là 78, lưu vào phiên và trao 25 XP một lần.
    @Test
    void bug02_scoreIsComputedFromTheTranscript() {
        AiSession s = session("s-done", "ACTIVE", "[\"task-1\",\"task-2\"]");
        turns("s-done", "Dạ cháu chào cô ạ", "Cho cháu một bát phở bò ít hành nhé cô");

        Map<String, Object> result = service.finishRoleplay("s-done");

        // 2 turns, 15 words: (76 + 77 + 77 + 81) / 4 = 77.75 -> 78
        assertThat(result.get("totalScore")).isEqualTo(78);
        assertThat(s.getTotalScore()).isEqualTo(78);
        verify(userProgressService).awardXp(eq(user), eq("AI_ROLEPLAY_COMPLETE"), eq(25), anyString(), eq("SESSION:s-done"));
    }

    // Trường hợp: Học viên thử kết thúc phiên không thuộc mình rồi đăng xuất và thử tiếp.
    // Mong đợi: Báo UNAUTHORIZED hoặc UNAUTHENTICATED, không truy vấn phiên chung
    // hay trao thưởng.
    @Test
    void bug03_signedOutOrNotTheOwnerCannotFinish() {
        when(sessionRepository.findByIdAndUserId("someone-else", 7L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.finishRoleplay("someone-else"))
                .extracting("errorCode").isEqualTo(ErrorCode.UNAUTHORIZED);

        SecurityContextHolder.clearContext();
        assertThatThrownBy(() -> service.finishRoleplay("s-any"))
                .extracting("errorCode").isEqualTo(ErrorCode.UNAUTHENTICATED);
        verify(sessionRepository, never()).findById(anyString());
        assertNoReward();
    }

    // Trường hợp: Kết thúc lại phiên đã COMPLETED có điểm 80.
    // Mong đợi: Trả điểm cũ với alreadyCompleted=true và không thưởng lại.
    @Test
    void bug04_anAlreadyCompletedSessionIsNotRewardedAgain() {
        AiSession s = session("s-old", "COMPLETED", "[\"task-1\",\"task-2\"]");
        s.setTotalScore(80);

        Map<String, Object> result = service.finishRoleplay("s-old");

        assertThat(result.get("alreadyCompleted")).isEqualTo(true);
        assertThat(result.get("totalScore")).isEqualTo(80);
        assertNoReward();
    }

    // Trường hợp: Hai yêu cầu hoàn thành đồng thời, yêu cầu này không giành được claim.
    // Mong đợi: Trả alreadyCompleted=true và không trao thưởng trùng.
    @Test
    void bug04_aConcurrentSecondFinishLosesTheClaimAndIsNotRewarded() {
        session("s-race", "ACTIVE", "[\"task-1\",\"task-2\"]");
        turns("s-race", "Dạ cháu chào cô ạ, cho cháu bát phở bò ít hành");
        when(sessionRepository.markCompleted(eq("s-race"), any())).thenReturn(0);

        Map<String, Object> result = service.finishRoleplay("s-race");

        assertThat(result.get("alreadyCompleted")).isEqualTo(true);
        assertNoReward();
    }
}
