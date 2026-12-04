package com.sep490.backend.modules.ai.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.common.exception.ContentException;
import com.sep490.backend.common.notification.NotificationMessage;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.common.security.LearnerPrincipal;
import com.sep490.backend.modules.ai.dto.request.AiScenarioRequest;
import com.sep490.backend.modules.ai.dto.response.AiScenarioResponse;
import com.sep490.backend.modules.ai.entity.AiScenario;
import com.sep490.backend.modules.ai.repository.AiReviewRepository;
import com.sep490.backend.modules.ai.repository.AiScenarioRepository;
import com.sep490.backend.modules.ai.repository.AiSessionRepository;
import com.sep490.backend.modules.ai.repository.AiSettingRepository;
import com.sep490.backend.modules.ai.repository.AiUsageLogRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class AiManagementScenarioWorkflowTests {

    private AiScenarioRepository scenarioRepository;
    private NotificationPort notifications;
    private AiManagementService service;
    private final Map<String, AiScenario> store = new HashMap<>();

    private final LearnerPrincipal creator = new LearnerPrincipal(21L, "creator@hola.vn", "", true, "CONTENT_CREATOR");
    private final LearnerPrincipal admin = new LearnerPrincipal(1L, "admin@hola.vn", "", true, "ADMIN");

    @BeforeEach
    void setUp() {
        scenarioRepository = mock(AiScenarioRepository.class);
        notifications = mock(NotificationPort.class);
        ObjectMapper mapper = new ObjectMapper();
        AiRoleplayService roleplayService = new AiRoleplayService(
                scenarioRepository,
                mock(com.sep490.backend.modules.ai.repository.AiSessionRepository.class),
                mock(com.sep490.backend.modules.ai.repository.AiMessageRepository.class),
                mock(AiUsageLogRepository.class),
                mock(AiSettingRepository.class),
                mock(com.sep490.backend.modules.auth.repository.UserRepository.class),
                mock(AiTutorService.class),
                mock(AiProviderService.class),
                mapper,
                mock(com.sep490.backend.modules.learning.progress.service.AchievementService.class),
                mock(com.sep490.backend.modules.learning.progress.service.UserProgressService.class),
                notifications
        );

        service = new AiManagementService(
                mock(AiSettingRepository.class),
                scenarioRepository,
                mock(AiUsageLogRepository.class),
                mock(AiReviewRepository.class),
                mock(AiSessionRepository.class),
                mock(AiTutorService.class),
                roleplayService,
                mock(AiProviderService.class),
                mapper,
                notifications
        );

        when(scenarioRepository.save(any(AiScenario.class))).thenAnswer(inv -> {
            AiScenario sc = inv.getArgument(0);
            store.put(sc.getId(), sc);
            return sc;
        });
        when(scenarioRepository.findById(any())).thenAnswer(inv -> Optional.ofNullable(store.get(inv.getArgument(0))));
    }

    @Test
    void contentCreatorAuthorsSubmitsRevisesAndAdminReviewsScenarioLikeCourseWorkflow() {
        AiScenarioRequest req = AiScenarioRequest.builder()
                .id("sc-ca-phe-via-he")
                .title("Gọi cà phê sữa đá vỉa hè Sài Gòn")
                .level("A1")
                .topic("dining")
                .destination("TP.HCM")
                .difficulty("Dễ")
                .aiRoleName("Chị Tư (Chủ xe cà phê)")
                .aiRoleInitialGreeting("Chào em, sáng nay uống cà phê sữa đá hay bạc xỉu nè?")
                .objectives(List.of(Map.of("id", "task-1", "label", "Gọi món đồ uống và dặn ít ngọt")))
                .status("ACTIVE") // Even if client passes ACTIVE, new creator scenario must start as DRAFT
                .build();

        // Admin cannot author scenarios directly
        assertThatThrownBy(() -> service.saveScenario(req, admin))
                .isInstanceOf(ContentException.class);

        // 1. Content Creator creates draft
        AiScenarioResponse created = service.saveScenario(req, creator);
        assertThat(created.getStatus()).isEqualTo("DRAFT");
        assertThat(created.getCreatedBy()).isEqualTo(21L);

        // Admin cannot bypass review workflow via direct status toggle
        assertThatThrownBy(() -> service.updateScenarioStatus("sc-ca-phe-via-he", "ACTIVE", admin))
                .isInstanceOf(ContentException.class);

        // 2. Content Creator submits for Admin review
        AiScenarioResponse submitted = service.submitScenario("sc-ca-phe-via-he", creator);
        assertThat(submitted.getStatus()).isEqualTo("REVIEW");
        assertThat(submitted.getSubmittedBy()).isEqualTo(21L);

        ArgumentCaptor<NotificationMessage> adminNotif = ArgumentCaptor.forClass(NotificationMessage.class);
        verify(notifications).sendToRole(eq("ADMIN"), adminNotif.capture());
        assertThat(adminNotif.getValue().linkUrl()).isEqualTo("/admin/ai-scenarios/sc-ca-phe-via-he");

        // Content Creator cannot edit while in REVIEW or review their own scenario
        assertThatThrownBy(() -> service.saveScenario(req, creator))
                .isInstanceOf(ContentException.class);
        assertThatThrownBy(() -> service.reviewScenario("sc-ca-phe-via-he", "APPROVE", "", creator))
                .isInstanceOf(ContentException.class);

        // 3. Admin rejection requires a non-blank note, transitions to REJECTED, and notifies Content Creator
        assertThatThrownBy(() -> service.reviewScenario("sc-ca-phe-via-he", "REJECT", "   ", admin))
                .isInstanceOf(ContentException.class);

        AiScenarioResponse rejected = service.reviewScenario(
                "sc-ca-phe-via-he", "REJECT", "Bổ sung thêm gợi ý câu trả lời mẫu cho học viên.", admin);
        assertThat(rejected.getStatus()).isEqualTo("REJECTED");
        assertThat(rejected.getReviewNote()).isEqualTo("Bổ sung thêm gợi ý câu trả lời mẫu cho học viên.");

        // 4. Content Creator edits REJECTED scenario, resubmits, and Admin approves -> ACTIVE
        req.setSampleHints(List.of("Chị cho em một ly cà phê sữa đá ít ngọt nha!"));
        AiScenarioResponse revised = service.saveScenario(req, creator);
        assertThat(revised.getStatus()).isEqualTo("REJECTED");

        service.submitScenario("sc-ca-phe-via-he", creator);
        AiScenarioResponse approved = service.reviewScenario("sc-ca-phe-via-he", "APPROVE", "Nội dung tự nhiên, duyệt xuất bản.", admin);
        assertThat(approved.getStatus()).isEqualTo("ACTIVE");
        assertThat(approved.getReviewedBy()).isEqualTo(1L);

        // 5. Once ACTIVE, Admin can archive and restore
        assertThat(service.updateScenarioStatus("sc-ca-phe-via-he", "ARCHIVED", admin).getStatus())
                .isEqualTo("ARCHIVED");
        assertThat(service.updateScenarioStatus("sc-ca-phe-via-he", "ACTIVE", admin).getStatus())
                .isEqualTo("ACTIVE");
    }
}
