package com.sep490.backend.modules.ai.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.common.security.LearnerPrincipal;
import com.sep490.backend.modules.ai.client.GeminiApiClient;
import com.sep490.backend.modules.ai.dto.request.AiMessageSendRequest;
import com.sep490.backend.modules.ai.dto.response.AiMessageResponse;
import com.sep490.backend.modules.ai.entity.AiMessage;
import com.sep490.backend.modules.ai.entity.AiScenario;
import com.sep490.backend.modules.ai.entity.AiSession;
import com.sep490.backend.modules.ai.entity.AiSetting;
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
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Kiểm thử hội thoại AI Roleplay theo vai tài xế và lễ tân.
 * Loại kiểm thử: Unit Test với provider AI giả lập.
 * Bao gồm lịch sử nhiều lượt, cách xưng hô, phản hồi dự phòng và sửa lời thoại lệch vai.
 */
@ExtendWith(MockitoExtension.class)
class AiRoleplayConversationTests {

    @Mock AiScenarioRepository scenarioRepository;
    @Mock AiSessionRepository sessionRepository;
    @Mock AiMessageRepository messageRepository;
    @Mock AiUsageLogRepository usageLogRepository;
    @Mock AiSettingRepository settingRepository;
    @Mock UserRepository userRepository;
    @Mock AiTutorService aiTutorService;
    @Mock AiProviderService aiProviderService;
    @Mock AchievementService achievementService;
    @Mock UserProgressService userProgressService;
    @Mock NotificationPort notifications;

    private AiRoleplayService service;
    private User learner;

    @BeforeEach
    void setUp() {
        service = new AiRoleplayService(
                scenarioRepository,
                sessionRepository,
                messageRepository,
                usageLogRepository,
                settingRepository,
                userRepository,
                aiTutorService,
                aiProviderService,
                new ObjectMapper(),
                achievementService,
                userProgressService,
                notifications,
                new AiTestGuardService(org.mockito.Mockito.mock(com.sep490.backend.modules.learning.shared.repository.ContentStore.class))
        );

        learner = new User();
        learner.setId(9L);
        learner.setUsername("learner");
        learner.setFullName("Minh");

        LearnerPrincipal principal = new LearnerPrincipal(9L, "learner@test.local", "ROLE_LEARNER", true);
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(principal, "n/a", principal.getAuthorities()));

        when(userRepository.findById(9L)).thenReturn(Optional.of(learner));
        when(settingRepository.findById(1L)).thenReturn(Optional.of(
                AiSetting.builder().id(1L).activeModel("openrouter/free").build()));
        when(aiTutorService.toMessageResponse(any(AiMessage.class))).thenAnswer(inv -> {
            AiMessage m = inv.getArgument(0);
            return AiMessageResponse.builder()
                    .id(m.getId())
                    .sender(m.getSender())
                    .name(m.getName())
                    .text(m.getText())
                    .translation(m.getTranslation())
                    .explanation(m.getExplanation())
                    .build();
        });
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // Trường hợp: Tài xế trả lời lượt tiếp theo bằng “Dạ” và xưng “mình” sai vai.
    // Mong đợi: Prompt giữ bối cảnh chú/cháu, gửi đúng ba lượt hội thoại;
    // phản hồi sửa xưng hô nhưng giữ cụm “nhà mình” hợp ngữ cảnh.
    @Test
    void rideHailingScenarioUsesMultiTurnHistoryLocksChuChauPronounsAndFixesDaVangAndMinhDrift() {
        AiScenario driverScenario = AiScenario.builder()
                .id("bat-xe-om-cong-nghe")
                .title("Đón xe ôm công nghệ & Chỉ đường đến điểm hẹn")
                .destination("Hà Nội / TP.HCM")
                .overview("Bạn vừa đặt một chuyến xe ôm công nghệ trên app và bác tài xế gọi điện thoại xác nhận điểm đón.")
                .aiRoleName("Bác Hùng (Tài xế công nghệ)")
                .aiRoleTitle("Tài xế xe ôm nhiều năm kinh nghiệm, nhiệt tình và mến khách")
                .aiRoleTone("Chân chất, hào sảng, xưng chú - cháu/con")
                .aiRoleInitialGreeting("A lô, cháu có phải là người đặt chuyến xe đi Bảo tàng Lịch sử không? Chú đang chạy tới gần rồi, cháu mặc áo màu gì, đứng chỗ nào để chú tấp vào đón?")
                .learnerRoleTitle("Hành khách đang chờ đón ở cổng địa điểm")
                .learnerRoleContext("Mô tả vị trí đang đứng, nhận diện biển số xe, yêu cầu tài xế chạy cẩn thận.")
                .objectivesJson("[{\"id\":\"task-1\",\"label\":\"Mô tả vị trí và trang phục nhận diện cho tài xế\"}]")
                .vocabularyHintsJson("[{\"word\":\"Biển số xe của chú là 29-B1...\",\"meaning\":\"Your license plate\"}]")
                .build();

        AiSession session = AiSession.builder()
                .id("roleplay-bat-xe-om-cong-nghe-12345678")
                .user(learner)
                .mode("roleplay")
                .scenario(driverScenario)
                .status("ACTIVE")
                .turnsCount(1)
                .build();

        AiMessage greeting = AiMessage.builder().id("m0").session(session).sender("ai")
                .text(driverScenario.getAiRoleInitialGreeting()).build();
        AiMessage turn1User = AiMessage.builder().id("m1").session(session).sender("user")
                .text("Cháu mặc áo trắng đứng ở trạm xe buýt ạ").build();
        AiMessage turn1Ai = AiMessage.builder().id("m2").session(session).sender("ai")
                .text("Oke cháu, áo trắng ở trạm xe buýt hả? Đợi chú một tí chú tấp vô liền nha!").build();

        when(sessionRepository.findByIdAndUserId(session.getId(), 9L)).thenReturn(Optional.of(session));
        when(messageRepository.findBySessionIdOrderByCreatedAtAsc(session.getId()))
                .thenReturn(List.of(greeting, turn1User, turn1Ai));
        when(aiTutorService.isEnglishMessage(anyString())).thenReturn(false);

        // Simulate a drifting LLM reply that mistakenly uses "Dạ" and switches from "chú" to "mình"
        when(aiProviderService.generateMultiTurn(anyString(), anyList(), anyString()))
                .thenReturn(new GeminiApiClient.GeminiResponse(
                        "Dạ, cháu ơi, mình đang chờ ở trạm xe bus, mình sẽ chờ cháu xác nhận, nếu chưa khớp thì báo cho mình nhé. Cứ coi như xe nhà mình nha!",
                        120, 60, 200L, true));

        AiMessageSendRequest req = AiMessageSendRequest.builder()
                .text("Chú chờ cháu kiểm tra lại biển số xe đã khớp với trên app chưa đã ạ")
                .mode("roleplay")
                .build();

        AiMessageResponse res = service.sendRoleplayMessage(session.getId(), req);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Map<String, Object>>> contentsCaptor = ArgumentCaptor.forClass(List.class);
        ArgumentCaptor<String> systemCaptor = ArgumentCaptor.forClass(String.class);
        verify(aiProviderService).generateMultiTurn(systemCaptor.capture(), contentsCaptor.capture(), anyString());

        String systemPrompt = systemCaptor.getValue();
        assertThat(systemPrompt)
                .contains("Bạn vừa đặt một chuyến xe ôm công nghệ")
                .contains("Tài xế xe ôm nhiều năm kinh nghiệm")
                .contains("chú")
                .contains("cháu")
                .containsIgnoringCase("không mở đầu bằng \"Dạ\"");

        List<Map<String, Object>> contents = contentsCaptor.getValue();
        assertThat(contents).hasSize(3);
        assertThat(contents.get(0).get("role")).isEqualTo("user");
        assertThat(contents.get(1).get("role")).isEqualTo("model");
        assertThat(contents.get(2).get("role")).isEqualTo("user");
        // Raw user dialogue, not meta-wrapped
        assertThat(contents.get(2).get("parts").toString())
                .contains("Chú chờ cháu kiểm tra lại biển số xe")
                .doesNotContain("Người học vừa nói bằng tiếng Việt:");

        // Pronoun drift ("mình") and unnatural elder "Dạ," opening are cleaned, while "nhà mình" stays intact
        assertThat(res.getText())
                .doesNotStartWith("Dạ")
                .contains("chú đang chờ ở trạm xe bus")
                .contains("chú sẽ chờ cháu xác nhận")
                .contains("báo cho chú nhé")
                .contains("nhà mình");
    }

    // Trường hợp: Tài xế và lễ tân cùng nhận câu trả lời mở đầu “Dạ vâng”.
    // Mong đợi: Tài xế đổi thành “Oke” tự nhiên; lễ tân giữ “Dạ vâng ạ”.
    @Test
    void elderFirstTurnReplacesStiffDaVangWithNaturalOkeWhileReceptionistKeepsPoliteDa() {
        AiScenario driverScenario = AiScenario.builder()
                .id("bat-xe-om-cong-nghe")
                .title("Đón xe ôm công nghệ")
                .aiRoleName("Bác Hùng (Tài xế công nghệ)")
                .aiRoleTitle("Tài xế xe ôm")
                .aiRoleTone("Chân chất, hào sảng, xưng chú - cháu/con")
                .aiRoleInitialGreeting("A lô, chú đang chạy tới gần rồi, cháu mặc áo màu gì?")
                .build();

        AiSession driverSession = AiSession.builder()
                .id("s-driver")
                .user(learner)
                .mode("roleplay")
                .scenario(driverScenario)
                .status("ACTIVE")
                .build();

        when(sessionRepository.findByIdAndUserId("s-driver", 9L)).thenReturn(Optional.of(driverSession));
        when(messageRepository.findBySessionIdOrderByCreatedAtAsc("s-driver")).thenReturn(List.of());
        when(aiTutorService.isEnglishMessage(anyString())).thenReturn(false);
        when(aiProviderService.generateMultiTurn(anyString(), anyList(), anyString()))
                .thenReturn(new GeminiApiClient.GeminiResponse(
                        "Dạ vâng, cháu mặc áo trắng đứng ở trạm xe bus à? Chú tới liền đây!",
                        80, 40, 150L, true));

        AiMessageResponse driverReply = service.sendRoleplayMessage(
                "s-driver", AiMessageSendRequest.builder().text("Cháu mặc áo trắng ở trạm xe bus ạ").build());
        assertThat(driverReply.getText()).startsWith("Oke, cháu mặc áo trắng");

        // Receptionist scenario ("em - anh/chị") MUST keep polite "Dạ vâng"
        AiScenario hotelScenario = AiScenario.builder()
                .id("checkin-khach-san-da-nang")
                .title("Nhận phòng khách sạn Đà Nẵng")
                .aiRoleName("Lễ tân Như Ý")
                .aiRoleTitle("Nhân viên lễ tân khách sạn Đà Nẵng")
                .aiRoleTone("Lịch thiệp, chuẩn mực dịch vụ")
                .aiRoleInitialGreeting("Dạ em chào quý khách! Em có thể hỗ trợ anh/chị nhận phòng ạ?")
                .build();

        AiSession hotelSession = AiSession.builder()
                .id("s-hotel")
                .user(learner)
                .mode("roleplay")
                .scenario(hotelScenario)
                .status("ACTIVE")
                .build();

        when(sessionRepository.findByIdAndUserId("s-hotel", 9L)).thenReturn(Optional.of(hotelSession));
        when(messageRepository.findBySessionIdOrderByCreatedAtAsc("s-hotel")).thenReturn(List.of());
        when(aiProviderService.generateMultiTurn(anyString(), anyList(), anyString()))
                .thenReturn(new GeminiApiClient.GeminiResponse(
                        "Dạ vâng ạ, em đã tìm thấy mã đặt phòng của anh rồi ạ.",
                        80, 40, 150L, true));

        AiMessageResponse hotelReply = service.sendRoleplayMessage(
                "s-hotel", AiMessageSendRequest.builder().text("Anh đặt phòng tên Minh nhé").build());
        assertThat(hotelReply.getText()).startsWith("Dạ vâng ạ, em đã tìm thấy");
    }

    // Trường hợp: Provider không trả lời phiên tài xế Bác Hùng.
    // Mong đợi: Phản hồi dự phòng vẫn xưng chú/cháu, không dùng câu chung chung.
    @Test
    void offlineFallbackForRideHailingStaysInCharacterAsUncleHung() {
        AiScenario driverScenario = AiScenario.builder()
                .id("bat-xe-om-cong-nghe")
                .title("Đón xe ôm công nghệ")
                .aiRoleName("Bác Hùng (Tài xế công nghệ)")
                .aiRoleTone("Chân chất, hào sảng, xưng chú - cháu/con")
                .aiRoleInitialGreeting("A lô, chú đang chạy tới gần rồi!")
                .build();

        AiSession session = AiSession.builder()
                .id("s-offline")
                .user(learner)
                .mode("roleplay")
                .scenario(driverScenario)
                .status("ACTIVE")
                .build();

        when(sessionRepository.findByIdAndUserId("s-offline", 9L)).thenReturn(Optional.of(session));
        when(messageRepository.findBySessionIdOrderByCreatedAtAsc("s-offline")).thenReturn(List.of());
        when(aiTutorService.isEnglishMessage(anyString())).thenReturn(false);
        when(aiProviderService.generateMultiTurn(anyString(), anyList(), anyString())).thenReturn(null);

        AiMessageResponse fallbackReply = service.sendRoleplayMessage(
                "s-offline", AiMessageSendRequest.builder().text("Cháu mặc áo trắng đứng ngay cổng ạ").build());

        assertThat(fallbackReply.getText())
                .containsIgnoringCase("chú")
                .containsIgnoringCase("cháu")
                .doesNotContain("Tôi hiểu ý bạn rồi");
    }

    // Trường hợp: Model đảo vai khi trả lời về lên xe và quét QR thanh toán.
    // Mong đợi: Prompt không chèn gợi ý của học viên như lời AI;
    // phản hồi đổi thành “lên xe đi cháu” và “chú nhận được tiền rồi”.
    @Test
    void driverScenarioPreventsRoleInversionOnTrafficAndQrPayment() {
        AiScenario driverScenario = AiScenario.builder()
                .id("bat-xe-om-cong-nghe")
                .title("Đón xe ôm công nghệ & Chỉ đường đến điểm hẹn")
                .destination("Hà Nội / TP.HCM")
                .overview("Bạn vừa đặt một chuyến xe ôm công nghệ trên app và bác tài xế gọi điện thoại xác nhận điểm đón.")
                .aiRoleName("Bác Hùng (Tài xế công nghệ)")
                .aiRoleTitle("Tài xế xe ôm nhiều năm kinh nghiệm, nhiệt tình và mến khách")
                .aiRoleTone("Chân chất, hào sảng, xưng chú - cháu/con")
                .aiRoleInitialGreeting("A lô, chú đang chạy tới gần rồi!")
                .learnerRoleTitle("Hành khách đang chờ đón ở cổng địa điểm")
                .learnerRoleContext("Mô tả vị trí đang đứng, nhận diện biển số xe, hỏi han giao thông và quét QR thanh toán.")
                .objectivesJson("[{\"id\":\"task-3\",\"label\":\"Trò chuyện ngắn về đường xá\"},{\"id\":\"task-4\",\"label\":\"Hỏi quét mã QR thanh toán\"}]")
                .vocabularyHintsJson("[{\"word\":\"Đoạn này có hay bị kẹt xe không chú?\"},{\"word\":\"Cháu quét mã QR chuyển khoản nhé\"}]")
                .build();

        AiSession session = AiSession.builder()
                .id("s-role-logic")
                .user(learner)
                .mode("roleplay")
                .scenario(driverScenario)
                .status("ACTIVE")
                .build();

        when(sessionRepository.findByIdAndUserId("s-role-logic", 9L)).thenReturn(Optional.of(session));
        when(messageRepository.findBySessionIdOrderByCreatedAtAsc("s-role-logic")).thenReturn(List.of());
        when(aiTutorService.isEnglishMessage(anyString())).thenReturn(false);

        // Simulate weak free model inverting QR action ("chú đã quét mã QR rồi") and imperative vocative ("lên xe đi chú")
        when(aiProviderService.generateMultiTurn(anyString(), anyList(), anyString()))
                .thenReturn(new GeminiApiClient.GeminiResponse(
                        "Oke cháu, cháu lên xe đi chú. Tới nơi chú đã quét mã QR rồi nhé!",
                        90, 50, 180L, true));

        AiMessageResponse reply = service.sendRoleplayMessage(
                "s-role-logic",
                AiMessageSendRequest.builder()
                        .text("Cảm ơn chú đã đưa cháu tới nơi, cháu quét mã chuyển khoản rồi đó ạ, chú kiểm tra giúp cháu nha!")
                        .build());

        ArgumentCaptor<String> promptCaptor = ArgumentCaptor.forClass(String.class);
        verify(aiProviderService).generateMultiTurn(promptCaptor.capture(), anyList(), anyString());
        String systemPrompt = promptCaptor.getValue();

        // Learner's own sample sentences must NOT be injected as AI hints (which caused AI to parrot them backwards)
        assertThat(systemPrompt)
                .doesNotContain("Cụm từ / chi tiết gợi ý của kịch bản")
                .containsIgnoringCase("KHÔNG hỏi ngược hành khách đang đứng đợi xem đường có kẹt")
                .containsIgnoringCase("nhận được tiền");

        // Post-processor must also catch inverted QR scanning and inverted imperative vocative
        assertThat(reply.getText())
                .doesNotContain("lên xe đi chú")
                .doesNotContain("chú đã quét mã QR")
                .contains("lên xe đi cháu")
                .contains("chú nhận được tiền rồi");
    }

    // Trường hợp: Model nhại lời học viên về thời tiết rồi đưa biển số xe vào câu trả QR.
    // Mong đợi: Lượt đầu mở bằng “Ừ”, không gọi “chú ơi”;
    // lượt sau bỏ biển số, dùng số tài khoản che dạng xxxxxxxxx1234.
    @Test
    void driverScenarioUsesCasualUhAcknowledgementAndMaskedNumericBankAccountInsteadOfLicensePlate() {
        AiScenario driverScenario = AiScenario.builder()
                .id("bat-xe-om-cong-nghe")
                .title("Đón xe ôm công nghệ & Chỉ đường đến điểm hẹn")
                .destination("Hà Nội / TP.HCM")
                .aiRoleName("Bác Hùng (Tài xế công nghệ)")
                .aiRoleTitle("Tài xế xe ôm nhiều năm kinh nghiệm")
                .aiRoleTone("Bình dân, hào sảng, luôn xưng chú - gọi cháu")
                .aiRoleInitialGreeting("A lô, chú đang chạy tới gần rồi!")
                .learnerRoleTitle("Hành khách")
                .build();

        AiSession session = AiSession.builder()
                .id("s-weather-qr")
                .user(learner)
                .mode("roleplay")
                .scenario(driverScenario)
                .status("ACTIVE")
                .build();

        when(sessionRepository.findByIdAndUserId("s-weather-qr", 9L)).thenReturn(Optional.of(session));
        when(messageRepository.findBySessionIdOrderByCreatedAtAsc("s-weather-qr")).thenReturn(List.of());
        when(aiTutorService.isEnglishMessage(anyString())).thenReturn(false);

        // Turn 1: Weak model parrots "Trời mát thật chú ơi, ..." with inverted vocative "chú ơi"
        when(aiProviderService.generateMultiTurn(anyString(), anyList(), anyString()))
                .thenReturn(new GeminiApiClient.GeminiResponse(
                        "Trời mát thật chú ơi, hôm nay đi thoải mái lắm. Đoạn đường này chú quen nên thoáng lắm cháu yên tâm nhé!",
                        80, 45, 150L, true));

        AiMessageResponse weatherReply = service.sendRoleplayMessage(
                "s-weather-qr",
                AiMessageSendRequest.builder()
                        .text("Hôm nay trời mát đi xe máy thích thật, đoạn đường này có hay tắc không chú?")
                        .build());

        ArgumentCaptor<String> promptCaptor = ArgumentCaptor.forClass(String.class);
        verify(aiProviderService).generateMultiTurn(promptCaptor.capture(), anyList(), anyString());
        assertThat(promptCaptor.getValue())
                .contains("xxxxxxxxx1234")
                .containsIgnoringCase("Ừ");

        assertThat(weatherReply.getText())
                .startsWith("Ừ,")
                .doesNotContainIgnoringCase("chú ơi")
                .doesNotContainIgnoringCase("Trời mát thật");

        // Turn 2: Weak model stuffs license plate "29-B1 456.78" into QR / bank account reply
        when(aiProviderService.generateMultiTurn(anyString(), anyList(), anyString()))
                .thenReturn(new GeminiApiClient.GeminiResponse(
                        "Đây mã QR của chú 29-B1 456.78 35.000đ, cháu quét cho chú xem nhé!",
                        70, 35, 140L, true));

        AiMessageResponse qrReply = service.sendRoleplayMessage(
                "s-weather-qr",
                AiMessageSendRequest.builder()
                        .text("Tới nơi rồi, chú cho cháu quét mã QR chuyển khoản nhé. Cảm ơn chú nhiều ạ!")
                        .build());

        assertThat(qrReply.getText())
                .doesNotContain("29-B1")
                .contains("xxxxxxxxx1234");
    }

    @Test
    void leakedPlanningNotesAreNeverShownAndTheModelIsAskedOnceMore() {
        AiScenario scenario = AiScenario.builder()
                .id("goi-mon-pho-ha-noi").title("Gọi món phở").aiRoleName("Cô Mai (Chủ quán Phở)")
                .aiRoleTone("luôn xưng \"cô\" – gọi \"cháu\"")
                .build();
        AiSession session = AiSession.builder().id("s-leak").user(learner).mode("roleplay").scenario(scenario).status("ACTIVE").build();
        when(sessionRepository.findByIdAndUserId("s-leak", 9L)).thenReturn(Optional.of(session));
        when(messageRepository.findBySessionIdOrderByCreatedAtAsc("s-leak")).thenReturn(List.of());
        when(aiTutorService.isEnglishMessage(anyString())).thenReturn(false);
        String leaked = """
                Xác nhận: Khách gọi 1 phở bò tái ít hành, thêm đĩa quẩy giòn và cốc sữa đậu.
                Vai: Cô Mai (chủ quán phở).
                Yêu cầu:
                - Xưng hô: cô - cháu.
                - Nhắc khách đợi một lát.Sữa đậu mát lạnh với đĩa quẩy giòn đây cháu nhé!""";
        when(aiProviderService.generateMultiTurn(anyString(), anyList(), anyString()))
                .thenReturn(new GeminiApiClient.GeminiResponse(leaked, 90, 60, 900L, true))
                .thenReturn(new GeminiApiClient.GeminiResponse("Sữa đậu với quẩy giòn đây cháu nhé!", 90, 20, 900L, true));

        AiMessageResponse reply = service.sendRoleplayMessage(
                "s-leak", AiMessageSendRequest.builder().text("Cô cho cháu thêm cốc sữa đậu và đĩa quẩy giòn ạ").build());

        assertThat(reply.getText()).isEqualTo("Sữa đậu với quẩy giòn đây cháu nhé!");
        verify(aiProviderService, org.mockito.Mockito.times(2)).generateMultiTurn(anyString(), anyList(), anyString());
        assertThat(AiRoleplayService.looksLikeRoleplayNotes("Ừ, cháu ngồi đi. Thế cháu ăn tái hay chín nào?")).isFalse();
    }
}
