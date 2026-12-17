package com.sep490.backend.modules.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sep490.backend.common.notification.NotificationMessage;
import com.sep490.backend.common.notification.NotificationProperties;
import com.sep490.backend.common.notification.NotificationType;
import com.sep490.backend.modules.auth.entity.Notification;
import com.sep490.backend.modules.auth.entity.User;
import com.sep490.backend.modules.auth.repository.NotificationRepository;
import com.sep490.backend.modules.auth.repository.UserRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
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
import org.springframework.web.server.ResponseStatusException;

/**
 * Kiểm thử dịch vụ lưu và phát thông báo cho tài khoản.
 * Loại kiểm thử: Unit Test với repository, luồng và email giả lập.
 * Bao gồm tùy chọn nhận tin, thông báo bắt buộc, chống trùng và quyền sở hữu.
 */
@ExtendWith(MockitoExtension.class)
class NotificationServiceTests {

    @Mock NotificationRepository notificationRepository;
    @Mock UserRepository userRepository;
    @Mock NotificationStreamHub streamHub;
    @Mock EmailService emailService;

    private NotificationProperties properties;
    private NotificationService service;

    @BeforeEach
    void setUp() {
        properties = new NotificationProperties();
        service = new NotificationService(
                notificationRepository,
                userRepository,
                streamHub,
                properties,
                Clock.fixed(Instant.parse("2026-10-30T01:00:00Z"), ZoneOffset.UTC),
                emailService);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    // Trường hợp: Người dùng tắt thông báo học tập và nhận thông báo bài học thường.
    // Mong đợi: Không lưu, đẩy luồng hay gửi email.
    @Test
    void normalLearningMessageHonorsUserOptOut() {
        User user = user(7L);
        user.setNotificationsEnabled(false);
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));

        boolean sent = service.send(7L, NotificationMessage.standard(
                "Bài học", "Bạn đã hoàn thành bài học.", NotificationType.LESSON, "/learn/1"));

        assertThat(sent).isFalse();
        verify(notificationRepository, never()).save(any());
        verify(streamHub, never()).push(eq(7L), any());
        verify(emailService, never()).sendNotification(any(), any(), any());
    }

    // Trường hợp: Tài khoản bị vô hiệu hóa/tắt thông báo nhận tin bảo mật bắt buộc.
    // Mong đợi: Vẫn lưu SECURITY tại thời điểm cố định, đẩy luồng và gửi email.
    @Test
    void mandatorySecurityMessageBypassesPreferenceAndAccountStatus() {
        User user = user(8L);
        user.setNotificationsEnabled(false);
        user.setEnabled(false);
        user.setStatus("DISABLED");
        when(userRepository.findById(8L)).thenReturn(Optional.of(user));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(invocation -> {
            Notification notification = invocation.getArgument(0);
            notification.setId(99L);
            return notification;
        });

        boolean sent = service.send(8L, NotificationMessage.mandatory(
                "Bảo mật", "Mật khẩu đã thay đổi.", NotificationType.SECURITY, "/settings"));

        assertThat(sent).isTrue();
        ArgumentCaptor<Notification> saved = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(saved.capture());
        assertThat(saved.getValue().getType()).isEqualTo("SECURITY");
        assertThat(saved.getValue().getCreatedAt())
                .isEqualTo(LocalDateTime.parse("2026-10-30T01:00:00"));
        verify(streamHub).push(eq(8L), any());
        verify(emailService).sendNotification(eq("user8@example.com"), eq("Learner 8"), any(NotificationMessage.class));
    }

    // Trường hợp: Sự kiện hoàn thành khóa học đã có cùng event key.
    // Mong đợi: sendOnce trả false, không lưu hay gửi email lần hai.
    @Test
    void duplicateOutboxEventIsNotStoredAgain() {
        User user = user(9L);
        when(userRepository.findByIdForUpdate(9L)).thenReturn(Optional.of(user));
        when(notificationRepository.findByUserIdAndEventKey(9L, "COURSE_COMPLETED:9:3"))
                .thenReturn(Optional.of(new Notification()));

        boolean sent = service.sendOnce(9L, NotificationMessage.standard(
                "Hoàn thành", "Đã hoàn thành khóa học.", NotificationType.COURSE, "/learn/3"),
                "COURSE_COMPLETED:9:3");

        assertThat(sent).isFalse();
        verify(userRepository).findByIdForUpdate(9L);
        verify(notificationRepository, never()).save(any());
        verify(emailService, never()).sendNotification(any(), any(), any());
    }

    // Trường hợp: Cấu hình tắt email nhưng còn thông báo trong ứng dụng.
    // Mong đợi: Lưu và đẩy thông báo; không gọi EmailService.
    @Test
    void disabledEmailPropertyStoresInAppNotificationWithoutCallingEmailService() {
        properties.setEmailEnabled(false);
        User user = user(12L);
        when(userRepository.findById(12L)).thenReturn(Optional.of(user));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(invocation -> {
            Notification notification = invocation.getArgument(0);
            notification.setId(101L);
            return notification;
        });

        boolean sent = service.send(12L, NotificationMessage.standard(
                "Thông báo", "Nội dung", NotificationType.SYSTEM, "/courses")
                .withEnglish("System notice", "Test content"));

        assertThat(sent).isTrue();
        verify(streamHub).push(eq(12L), any());
        verify(emailService, never()).sendNotification(any(), any(), any());
    }

    // Trường hợp: Nội dung thông báo dài 5.001 ký tự, vượt giới hạn 5.000.
    // Mong đợi: Ném IllegalArgumentException trước khi lưu.
    @Test
    void messageLongerThanStorageContractIsRejectedBeforeSave() {
        User user = user(11L);
        when(userRepository.findById(11L)).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> service.send(11L, NotificationMessage.standard(
                "Thông báo", "x".repeat(5_001), NotificationType.SYSTEM, null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("message")
                .hasMessageContaining("5000");

        verify(notificationRepository, never()).save(any());
    }

    // Trường hợp: Người dùng xóa thông báo ID 123 không thuộc tài khoản mình.
    // Mong đợi: API dịch vụ báo HTTP 404.
    @Test
    void deletingAnotherUsersNotificationReturnsNotFound() {
        authenticate("learner");
        User user = user(10L);
        when(userRepository.findActiveByUsernameWithRoles("learner")).thenReturn(Optional.of(user));
        when(notificationRepository.deleteByIdAndUserId(123L, 10L)).thenReturn(0);

        assertThatThrownBy(() -> service.deleteNotification(123L))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(error -> assertThat(((ResponseStatusException) error).getStatusCode().value())
                        .isEqualTo(404));
    }

    // Trường hợp: Lưu sự kiện hoàn thành bài học và AI Roleplay chỉ trong ứng dụng.
    // Mong đợi: Lưu hai thông báo, không gửi email.
    @Test
    void inAppOnlyEventsStoreNotificationWithoutSendingEmail() {
        User user = user(14L);
        when(userRepository.findById(14L)).thenReturn(Optional.of(user));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(invocation -> {
            Notification notification = invocation.getArgument(0);
            notification.setId(202L);
            return notification;
        });

        boolean lessonSaved = service.send(14L, NotificationMessage.standard(
                "Hoàn thành bài học", "Bài 1", NotificationType.LESSON, "/learn/1/lesson/1")
                .withEnglish("Lesson completed", "Lesson 1")
                .withEvent(com.sep490.backend.common.notification.NotificationEventCode.LEARNING_LESSON_COMPLETED));
        boolean roleplaySaved = service.send(14L, NotificationMessage.standard(
                "Roleplay", "95/100", NotificationType.SYSTEM, "/ai/roleplay/sessions/s1")
                .withEnglish("Conversation practice completed", "Score 95/100")
                .withEvent(com.sep490.backend.common.notification.NotificationEventCode.AI_ROLEPLAY_COMPLETED));

        assertThat(lessonSaved).isTrue();
        assertThat(roleplaySaved).isTrue();
        verify(notificationRepository, org.mockito.Mockito.times(2)).save(any());
        verify(emailService, never()).sendNotification(any(), any(), any());
    }

    // Trường hợp: Bật outbox, người dùng chỉ nhận email nhắc ôn và gửi cùng key hai lần.
    // Mong đợi: Chỉ enqueue một email, không lưu thông báo trong app hoặc gửi SMTP trực tiếp.
    @Test
    void whenOutboxEnabledNotificationServiceEnqueuesWithoutDirectSmtpAndDeduplicatesEmailOnlyEvents() {
        com.sep490.backend.common.notification.EmailOutboxPort outboxPort =
                org.mockito.Mockito.mock(com.sep490.backend.common.notification.EmailOutboxPort.class);
        NotificationService outboxBacked = new NotificationService(
                notificationRepository,
                userRepository,
                streamHub,
                properties,
                Clock.fixed(Instant.parse("2026-10-30T01:00:00Z"), ZoneOffset.UTC),
                emailService,
                outboxPort);

        User emailOnlyUser = user(25L);
        emailOnlyUser.setNotificationsEnabled(false);
        emailOnlyUser.setVocabularyReminderEmailEnabled(true);
        emailOnlyUser.setEmailVerified(true);

        when(userRepository.findByIdForUpdate(25L)).thenReturn(Optional.of(emailOnlyUser));
        when(notificationRepository.findByUserIdAndEventKey(25L, "VOCABULARY_REVIEW_REMINDER:25:2026-10-30"))
                .thenReturn(Optional.empty());
        when(outboxPort.existsByIdempotencyKey("VOCABULARY_REVIEW_REMINDER:25:2026-10-30"))
                .thenReturn(false)
                .thenReturn(true);

        NotificationMessage reminder = NotificationMessage.standard(
                "Nhắc ôn", "3 từ", NotificationType.LESSON, "/vocabulary/review")
                .withEnglish("Time to review your Vietnamese vocabulary!", "You have 3 words ready")
                .withEvent(com.sep490.backend.common.notification.NotificationEventCode.VOCABULARY_REVIEW_REMINDER);

        boolean first = outboxBacked.sendOnce(25L, reminder, "VOCABULARY_REVIEW_REMINDER:25:2026-10-30");
        boolean second = outboxBacked.sendOnce(25L, reminder, "VOCABULARY_REVIEW_REMINDER:25:2026-10-30");

        assertThat(first).isTrue();
        assertThat(second).isFalse();
        verify(notificationRepository, never()).save(any());
        verify(outboxPort, org.mockito.Mockito.times(1))
                .enqueue(eq(25L), eq("user25@example.com"), eq("Learner 25"), eq(reminder),
                        eq("VOCABULARY_REVIEW_REMINDER:25:2026-10-30"));
        verify(emailService, never()).sendNotification(any(), any(), any());
    }

    private User user(Long id) {
        User user = new User();
        user.setId(id);
        user.setEmail("user" + id + "@example.com");
        user.setFullName("Learner " + id);
        user.setEnabled(true);
        user.setStatus("ACTIVE");
        user.setNotificationsEnabled(true);
        user.setIsRemoved(false);
        return user;
    }

    private void authenticate(String username) {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(username, "n/a", java.util.List.of()));
    }
}
