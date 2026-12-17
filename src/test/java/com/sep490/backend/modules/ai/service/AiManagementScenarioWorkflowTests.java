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

/**
 * Kiểm thử quy trình tạo, duyệt và sửa kịch bản AI Roleplay.
 * Loại kiểm thử: Unit Test với repository và thông báo giả lập.
 * Bao gồm quyền người tạo/admin, từ chối có lý do, mở sửa và xuất bản lại.
 */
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
                notifications,
                new AiTestGuardService(org.mockito.Mockito.mock(com.sep490.backend.modules.learning.shared.repository.ContentStore.class))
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

    // Trường hợp: Người tạo nội dung tạo kịch bản, gửi duyệt, nhận từ chối,
    // sửa/gửi lại rồi được duyệt; admin lưu trữ và khôi phục.
    // Mong đợi: Không bỏ qua DRAFT/REVIEW, từ chối cần ghi chú,
    // chỉ admin phê duyệt và trạng thái cuối trở ACTIVE.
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

    // Trường hợp: Kịch bản ACTIVE xin sửa, yêu cầu lặp bị chặn, admin từ chối
    // rồi phê duyệt yêu cầu mới, người tạo sửa và gửi duyệt lại.
    // Mong đợi: Giữ ACTIVE khi chờ/từ chối, mở DRAFT sau phê duyệt,
    // xóa trạng thái yêu cầu sửa khi gửi lại và xuất bản ACTIVE.
    @Test
    void publishedScenarioEditRequestUnlocksToDraftAndResubmitsForReview() {
        AiScenario seededActive = AiScenario.builder()
                .id("tra-gia-cho-ben-thanh")
                .title("Mặc cả tại chợ Bến Thành")
                .level("A2")
                .topic("shopping")
                .destination("TP. Hồ Chí Minh")
                .difficulty("Dễ - Trung bình")
                .aiRoleName("Chị Mai")
                .aiRoleInitialGreeting("Chào em, em coi thử đồ lưu niệm bên chị đi!")
                .objectivesJson("[{\"id\":\"task-1\",\"label\":\"Hỏi giá sản phẩm\"}]")
                .status("ACTIVE")
                .createdBy(null)
                .build();
        store.put(seededActive.getId(), seededActive);

        // Cannot edit ACTIVE scenario directly without approved edit request
        AiScenarioRequest editReq = AiScenarioRequest.builder()
                .id("tra-gia-cho-ben-thanh")
                .title("Mặc cả tại chợ Bến Thành (Cập nhật)")
                .level("A2")
                .topic("shopping")
                .destination("TP. Hồ Chí Minh")
                .difficulty("Dễ - Trung bình")
                .aiRoleName("Chị Mai")
                .aiRoleInitialGreeting("Chào em, em coi thử đồ lưu niệm bên chị đi!")
                .objectives(List.of(Map.of("id", "task-1", "label", "Hỏi giá và thương lượng lịch sự")))
                .build();
        assertThatThrownBy(() -> service.saveScenario(editReq, creator))
                .isInstanceOf(ContentException.class);

        // 1. Content Creator submits edit request -> status remains ACTIVE, editRequestStatus = PENDING
        AiScenarioResponse requested = service.requestScenarioEdit(
                "tra-gia-cho-ben-thanh", "Cập nhật thêm nhiệm vụ và gợi ý mặc cả tự nhiên hơn.", creator);
        assertThat(requested.getStatus()).isEqualTo("ACTIVE");
        assertThat(requested.getEditRequestStatus()).isEqualTo("PENDING");
        assertThat(requested.getEditRequestReason()).contains("Cập nhật thêm nhiệm vụ");

        // Duplicate pending request is blocked
        assertThatThrownBy(() -> service.requestScenarioEdit("tra-gia-cho-ben-thanh", "Gửi lần 2", creator))
                .isInstanceOf(ContentException.class);

        // 2. Admin rejects without note -> invalid; rejects with note -> stays ACTIVE, editRequestStatus = REJECTED
        assertThatThrownBy(() -> service.reviewScenarioEditRequest("tra-gia-cho-ben-thanh", "REJECT", " ", admin))
                .isInstanceOf(ContentException.class);
        AiScenarioResponse rejectedReq = service.reviewScenarioEditRequest(
                "tra-gia-cho-ben-thanh", "REJECT", "Vui lòng nêu rõ mục tiêu nào cần thay đổi.", admin);
        assertThat(rejectedReq.getStatus()).isEqualTo("ACTIVE");
        assertThat(rejectedReq.getEditRequestStatus()).isEqualTo("REJECTED");
        assertThat(rejectedReq.getEditRequestReviewNote()).isEqualTo("Vui lòng nêu rõ mục tiêu nào cần thay đổi.");

        // 3. Content Creator requests again with detailed reason, Admin approves -> unlocked to DRAFT & assigned to creator
        service.requestScenarioEdit("tra-gia-cho-ben-thanh", "Sửa nhiệm vụ 1 và thêm câu gợi ý lịch sự.", creator);
        AiScenarioResponse unlocked = service.reviewScenarioEditRequest(
                "tra-gia-cho-ben-thanh", "APPROVE", "Đồng ý mở chỉnh sửa.", admin);
        assertThat(unlocked.getStatus()).isEqualTo("DRAFT");
        assertThat(unlocked.getEditRequestStatus()).isEqualTo("APPROVED");
        assertThat(unlocked.getCreatedBy()).isEqualTo(21L);

        // 4. Content Creator saves edits & submits back to Admin -> REVIEW (editRequestStatus cleared) -> Admin approves -> ACTIVE
        AiScenarioResponse savedDraft = service.saveScenario(editReq, creator);
        assertThat(savedDraft.getStatus()).isEqualTo("DRAFT");
        assertThat(savedDraft.getTitle()).isEqualTo("Mặc cả tại chợ Bến Thành (Cập nhật)");

        AiScenarioResponse resubmitted = service.submitScenario("tra-gia-cho-ben-thanh", creator);
        assertThat(resubmitted.getStatus()).isEqualTo("REVIEW");
        assertThat(resubmitted.getEditRequestStatus()).isNull();

        AiScenarioResponse republished = service.reviewScenario("tra-gia-cho-ben-thanh", "APPROVE", "", admin);
        assertThat(republished.getStatus()).isEqualTo("ACTIVE");
    }
}
