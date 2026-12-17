package com.sep490.backend.modules.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sep490.backend.common.notification.EmailCategory;
import com.sep490.backend.common.notification.NotificationEventCode;
import com.sep490.backend.common.notification.NotificationMessage;
import com.sep490.backend.common.notification.NotificationProperties;
import com.sep490.backend.common.notification.NotificationType;
import com.sep490.backend.modules.auth.entity.Notification;
import com.sep490.backend.modules.auth.entity.User;
import com.sep490.backend.modules.auth.repository.NotificationRepository;
import com.sep490.backend.modules.auth.repository.UserRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Kiểm thử tùy chọn nhận thông báo và email theo từng nhóm sự kiện.
 * Loại kiểm thử: Unit Test với dịch vụ gửi và repository giả lập.
 * Bao gồm giá trị mặc định, tắt tin trong ứng dụng và bật/tắt email riêng.
 */
@ExtendWith(MockitoExtension.class)
class NotificationPreferencesTests {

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
                Clock.fixed(Instant.parse("2026-12-08T10:00:00Z"), ZoneOffset.UTC),
                emailService);
    }

    // Trường hợp: Tạo User mới chưa thay đổi tùy chọn thông báo.
    // Mong đợi: Tin trong app và các nhóm email cũ bật; nhắc từ vựng,
    // báo cáo tuần và email hệ thống mặc định tắt.
    @Test
    void newUserDefaultsMatchBackwardCompatibleAndOptInPolicy() {
        User user = new User();
        assertThat(user.getNotificationsEnabled()).isTrue();
        assertThat(user.allowsEmail(EmailCategory.SECURITY)).isTrue();
        assertThat(user.allowsEmail(EmailCategory.AUTHENTICATION)).isTrue();
        assertThat(user.allowsEmail(EmailCategory.LEARNING)).isTrue();
        assertThat(user.allowsEmail(EmailCategory.LEARNING_REMINDER)).isTrue();
        assertThat(user.allowsEmail(EmailCategory.ACHIEVEMENT)).isTrue();
        assertThat(user.allowsEmail(EmailCategory.CONTENT_REVIEW)).isTrue();
        // New email categories default to FALSE until opted in
        assertThat(user.allowsEmail(EmailCategory.VOCABULARY_REMINDER)).isFalse();
        assertThat(user.allowsEmail(EmailCategory.WEEKLY_REPORT)).isFalse();
        assertThat(user.allowsEmail(EmailCategory.SYSTEM)).isFalse();
    }

    // Trường hợp: Tắt tin trong app và email học tập nhưng bật email nhắc từ;
    // sau đó gửi nhắc từ, hoàn thành khóa và cảnh báo bảo mật.
    // Mong đợi: Nhắc từ vẫn gửi email, hoàn thành khóa bị chặn,
    // cảnh báo bảo mật vẫn được lưu và gửi.
    @Test
    void mutingInAppDoesNotBlockEnabledVocabEmailWhileOptingOutLearningKeepsSecurityActive() {
        User user = activeUser(21L);
        user.setNotificationsEnabled(false);
        user.setLearningEmailEnabled(false);
        user.setVocabularyReminderEmailEnabled(true);
        when(userRepository.findById(21L)).thenReturn(Optional.of(user));
        when(userRepository.findByIdForUpdate(21L)).thenReturn(Optional.of(user));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> {
            Notification n = inv.getArgument(0);
            n.setId(501L);
            return n;
        });

        // 1. Vocabulary reminder: in-app muted, email enabled -> sends email without storing in-app row
        boolean vocabResult = service.sendOnce(21L, NotificationMessage.standard(
                "Ôn từ", "Có 5 từ.", NotificationType.LESSON, "/vocabulary/review")
                .withEnglish("Your vocabulary is ready", "5 words due.")
                .withEvent(NotificationEventCode.VOCABULARY_REVIEW_REMINDER),
                "VOCABULARY_REVIEW_REMINDER:21:2026-12-08");
        assertThat(vocabResult).isTrue();
        verify(emailService).sendNotification(eq("user21@example.com"), eq("Learner 21"), any(NotificationMessage.class));

        // 2. Learning course completed when learningEmailEnabled=false and notificationsEnabled=false -> nothing sent
        boolean courseBlocked = service.send(21L, NotificationMessage.standard(
                "Xong", "Xong", NotificationType.COURSE, "/learn/1")
                .withEvent(NotificationEventCode.LEARNING_COURSE_COMPLETED));
        assertThat(courseBlocked).isFalse();

        // 3. Security alert still sends in-app and email even when learning + in-app are disabled
        boolean secSent = service.send(21L, NotificationMessage.mandatory(
                "Đổi mật khẩu", "Cảnh báo", NotificationType.SECURITY, "/settings")
                .withEvent(NotificationEventCode.SECURITY_PASSWORD_CHANGED));
        assertThat(secSent).isTrue();
        verify(notificationRepository).save(any(Notification.class));
    }

    // Trường hợp: Bật tin trong app nhưng tắt email nhắc từ vựng.
    // Mong đợi: Nhắc từ được lưu và đẩy qua luồng, không gửi email.
    @Test
    void togglingOffEmailStillKeepsInAppNotificationDelivered() {
        User user = activeUser(22L);
        user.setNotificationsEnabled(true);
        user.setVocabularyReminderEmailEnabled(false);
        when(userRepository.findByIdForUpdate(22L)).thenReturn(Optional.of(user));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> {
            Notification n = inv.getArgument(0);
            n.setId(502L);
            return n;
        });

        boolean sent = service.sendOnce(22L, NotificationMessage.standard(
                "Ôn từ", "3 từ", NotificationType.LESSON, "/vocabulary/review")
                .withEvent(NotificationEventCode.VOCABULARY_REVIEW_REMINDER),
                "VOCABULARY_REVIEW_REMINDER:22:2026-12-08");

        assertThat(sent).isTrue();
        verify(notificationRepository).save(any(Notification.class));
        verify(streamHub).push(eq(22L), any());
        verify(emailService, never()).sendNotification(any(), any(), any());
    }

    private User activeUser(Long id) {
        User user = new User();
        user.setId(id);
        user.setEmail("user" + id + "@example.com");
        user.setFullName("Learner " + id);
        user.setEnabled(true);
        user.setStatus("ACTIVE");
        user.setIsRemoved(false);
        user.setEmailVerified(true);
        return user;
    }
}
