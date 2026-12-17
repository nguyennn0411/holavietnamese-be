package com.sep490.backend.modules.auth.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sep490.backend.common.audit.AuditLogPort;
import com.sep490.backend.common.notification.NotificationProperties;
import com.sep490.backend.modules.auth.repository.UserRepository;
import com.sep490.backend.modules.auth.security.CustomJwtDecoder;
import com.sep490.backend.modules.auth.service.NotificationService;
import com.sep490.backend.modules.auth.service.NotificationStreamHub;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.validation.beanvalidation.MethodValidationPostProcessor;

/**
 * Kiểm thử xác thực đầu vào và audit của controller thông báo.
 * Loại kiểm thử: Unit Test qua MockMvc độc lập với dịch vụ giả lập.
 * Bao gồm tiêu đề rỗng, nội dung quá dài, ID sai và phát thông báo hàng loạt.
 */
class NotificationControllerValidationTests {

    private NotificationService notificationService;
    private AuditLogPort auditLogPort;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        notificationService = mock(NotificationService.class);
        auditLogPort = mock(AuditLogPort.class);
        NotificationController controller = new NotificationController(
                notificationService,
                mock(NotificationStreamHub.class),
                mock(UserRepository.class),
                mock(CustomJwtDecoder.class),
                mock(NotificationProperties.class),
                auditLogPort);

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        MethodValidationPostProcessor validation = new MethodValidationPostProcessor();
        validation.setValidator(validator);
        validation.setProxyTargetClass(true);
        validation.afterPropertiesSet();
        Object validatedController = validation.postProcessAfterInitialization(
                controller, "notificationController");

        mvc = MockMvcBuilders.standaloneSetup(validatedController)
                .setValidator(validator)
                .build();
    }

    // Trường hợp: Gửi thông báo thử với tiêu đề chỉ có khoảng trắng.
    // Mong đợi: HTTP 400 mã 5004, không gọi dịch vụ thông báo.
    @Test
    void blankTestTitleReturnsStableInvalidRequestError() throws Exception {
        mvc.perform(post("/api/notifications/test")
                        .param("title", "   ")
                        .param("message", "Nội dung hợp lệ"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(5004));

        verifyNoInteractions(notificationService);
    }

    // Trường hợp: Gửi thông báo thử với nội dung dài 5.001 ký tự.
    // Mong đợi: HTTP 400 mã 5004, không gọi dịch vụ thông báo.
    @Test
    void oversizedTestMessageReturnsStableInvalidRequestError() throws Exception {
        mvc.perform(post("/api/notifications/test")
                        .param("title", "Tiêu đề hợp lệ")
                        .param("message", "x".repeat(5001)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(5004));

        verifyNoInteractions(notificationService);
    }

    // Trường hợp: Xóa thông báo với ID bằng 0.
    // Mong đợi: HTTP 400 mã 5004, không gọi dịch vụ.
    @Test
    void nonPositiveNotificationIdReturnsStableInvalidRequestError() throws Exception {
        mvc.perform(delete("/api/notifications/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(5004));

        verifyNoInteractions(notificationService);
    }

    /** STC-AUD-001: a broadcast must leave an audit record. */
    // Trường hợp: Phát thông báo hàng loạt hợp lệ cho ba người nhận.
    // Mong đợi: HTTP 200 và audit ghi sự kiện BROADCAST_NOTIFICATION cùng số người nhận.
    @Test
    void broadcastIsRecordedInAuditLog() throws Exception {
        when(notificationService.broadcast(any())).thenReturn(3);

        mvc.perform(post("/api/notifications/broadcast")
                        .contentType("application/json")
                        .content("{\"title\":\"Bảo trì\",\"message\":\"Hệ thống bảo trì tối nay\"}"))
                .andExpect(status().isOk());

        verify(auditLogPort).record(eq("BROADCAST_NOTIFICATION"), eq("All active users"),
                contains("Recipients: 3"), any());
    }

    // Trường hợp: Phát thông báo hàng loạt nhưng nội dung rỗng.
    // Mong đợi: HTTP 400 và không ghi audit.
    @Test
    void rejectedBroadcastIsNotAudited() throws Exception {
        mvc.perform(post("/api/notifications/broadcast")
                        .contentType("application/json")
                        .content("{\"title\":\"Bảo trì\",\"message\":\"\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(auditLogPort);
    }
}
