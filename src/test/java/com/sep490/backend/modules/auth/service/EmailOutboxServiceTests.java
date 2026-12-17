package com.sep490.backend.modules.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.common.notification.DueVocabularyLookupPort;
import com.sep490.backend.common.notification.DueVocabularyLookupPort.VocabularyDueSnapshot;
import com.sep490.backend.common.notification.NotificationEventCode;
import com.sep490.backend.common.notification.NotificationMessage;
import com.sep490.backend.common.notification.NotificationProperties;
import com.sep490.backend.common.notification.NotificationType;
import com.sep490.backend.modules.auth.entity.EmailOutbox;
import com.sep490.backend.modules.auth.entity.EmailOutboxStatus;
import com.sep490.backend.modules.auth.entity.User;
import com.sep490.backend.modules.auth.repository.EmailOutboxRepository;
import com.sep490.backend.modules.auth.repository.UserRepository;
import com.sep490.backend.modules.auth.service.EmailService.DeliveryResult;
import jakarta.mail.MessagingException;
import jakarta.mail.SendFailedException;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.transaction.support.TransactionOperations;

/**
 * Kiểm thử hàng đợi email và cơ chế xử lý gửi lại.
 * Loại kiểm thử: Unit Test với repository, đồng hồ và SMTP giả lập.
 * Bao gồm chống trùng, phân loại lỗi, giới hạn thử lại, hủy tin cũ và dọn log.
 */
@ExtendWith(MockitoExtension.class)
class EmailOutboxServiceTests {

    @Mock EmailOutboxRepository outboxRepository;
    @Mock UserRepository userRepository;
    @Mock EmailService emailService;
    @Mock DueVocabularyLookupPort dueVocabularyLookupPort;

    private NotificationProperties properties;
    private Clock fixedClock;
    private EmailOutboxService service;

    @BeforeEach
    void setUp() {
        properties = new NotificationProperties();
        fixedClock = Clock.fixed(Instant.parse("2026-12-09T01:00:00Z"), ZoneOffset.UTC);
        service = new EmailOutboxService(
                outboxRepository,
                userRepository,
                emailService,
                properties,
                fixedClock,
                TransactionOperations.withoutTransaction(),
                dueVocabularyLookupPort,
                new ObjectMapper(),
                "worker-test");
    }

    // Trường hợp: Enqueue hai lần báo cáo tuần với cùng idempotency key.
    // Mong đợi: Chỉ lưu một hàng PENDING, đúng loại sự kiện, metadata và tối đa 4 lần gửi.
    @Test
    void enqueueStoresPayloadAndDeduplicatesByIdempotencyKey() {
        when(outboxRepository.existsByIdempotencyKey("WEEKLY_LEARNING_REPORT:9:2026-11-30"))
                .thenReturn(false)
                .thenReturn(true);

        NotificationMessage msg = NotificationMessage.standard(
                "Báo cáo tuần",
                "Nội dung",
                NotificationType.ACHIEVEMENT,
                "/progress")
                .withEnglish("Your weekly Vietnamese learning report", "120 minutes studied")
                .withEvent(NotificationEventCode.WEEKLY_LEARNING_REPORT)
                .withMetadata(Map.of("studyMinutes", 120L, "xpEarned", 240L));

        boolean first = service.enqueue(
                9L, "learner@example.com", "Lan", msg, "WEEKLY_LEARNING_REPORT:9:2026-11-30");
        boolean duplicate = service.enqueue(
                9L, "learner@example.com", "Lan", msg, "WEEKLY_LEARNING_REPORT:9:2026-11-30");

        assertThat(first).isTrue();
        assertThat(duplicate).isFalse();

        ArgumentCaptor<EmailOutbox> savedCaptor = ArgumentCaptor.forClass(EmailOutbox.class);
        verify(outboxRepository, times(1)).save(savedCaptor.capture());
        EmailOutbox row = savedCaptor.getValue();
        assertThat(row.getStatus()).isEqualTo(EmailOutboxStatus.PENDING);
        assertThat(row.getEventCode()).isEqualTo("WEEKLY_LEARNING_REPORT");
        assertThat(row.getEmailCategory()).isEqualTo("WEEKLY_REPORT");
        assertThat(row.getMaxAttempts()).isEqualTo(4);
        assertThat(row.getMetadataJson()).contains("studyMinutes").contains("120");
    }

    // Trường hợp: SMTP lỗi tạm thời liên tiếp bốn lần.
    // Mong đợi: Lùi lịch 1, 5, 15 phút; lần thứ tư chuyển FAILED_PERMANENT.
    @Test
    void transientFailuresApplyExponentialBackoffAndStopAtMaxAttempts() {
        EmailOutbox row = baseOutboxRow(101L, 7L, NotificationEventCode.LEARNING_COURSE_ENROLLED, "LEARNING");
        row.setStatus(EmailOutboxStatus.PENDING);
        row.setLockOwner(null);
        row.setMaxAttempts(4);
        User user = activeUser(7L);

        when(emailService.isConfigured()).thenReturn(true);
        when(outboxRepository.recoverExhaustedStaleLocks(any())).thenReturn(0);
        when(outboxRepository.recoverRetryableStaleLocks(any())).thenReturn(0);
        when(outboxRepository.findDueIds(any(), any(Pageable.class))).thenReturn(List.of(101L));
        when(outboxRepository.claimById(eq(101L), any(), any(), eq("worker-test")))
                .thenAnswer(inv -> {
                    if (row.getStatus() == EmailOutboxStatus.PENDING) {
                        row.setStatus(EmailOutboxStatus.PROCESSING);
                        row.setLockOwner("worker-test");
                        return 1;
                    }
                    return 0;
                });
        when(outboxRepository.findById(101L)).thenReturn(Optional.of(row));
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(emailService.deliverNotification(eq("learner7@example.com"), eq("Learner 7"), any()))
                .thenReturn(DeliveryResult.transientFailure("SMTP_TRANSIENT_ERROR", "Connection timed out"));

        // Attempt 1 fails -> PENDING + 1 minute
        service.processPendingBatch();
        assertThat(row.getAttemptCount()).isEqualTo(1);
        assertThat(row.getStatus()).isEqualTo(EmailOutboxStatus.PENDING);
        assertThat(row.getNextAttemptAt()).isEqualTo(fixedClock.instant().plus(Duration.ofMinutes(1)));

        // Attempt 2 fails -> PENDING + 5 minutes
        service.processPendingBatch();
        assertThat(row.getAttemptCount()).isEqualTo(2);
        assertThat(row.getStatus()).isEqualTo(EmailOutboxStatus.PENDING);
        assertThat(row.getNextAttemptAt()).isEqualTo(fixedClock.instant().plus(Duration.ofMinutes(5)));

        // Attempt 3 fails -> PENDING + 15 minutes
        service.processPendingBatch();
        assertThat(row.getAttemptCount()).isEqualTo(3);
        assertThat(row.getStatus()).isEqualTo(EmailOutboxStatus.PENDING);
        assertThat(row.getNextAttemptAt()).isEqualTo(fixedClock.instant().plus(Duration.ofMinutes(15)));

        // Attempt 4 fails -> FAILED_PERMANENT
        service.processPendingBatch();
        assertThat(row.getAttemptCount()).isEqualTo(4);
        assertThat(row.getStatus()).isEqualTo(EmailOutboxStatus.FAILED_PERMANENT);
        assertThat(row.getLockedUntil()).isNull();
        assertThat(row.getLastError()).contains("SMTP_TRANSIENT_ERROR");
    }

    // Trường hợp: SMTP trả lỗi vĩnh viễn 550 5.1.1 ngay lần đầu.
    // Mong đợi: Không gửi thành công, ghi một lần thử rồi chuyển FAILED_PERMANENT.
    @Test
    void permanentFailureDeadLettersImmediatelyWithoutRetries() {
        EmailOutbox row = baseOutboxRow(102L, 8L, NotificationEventCode.LEARNING_COURSE_ENROLLED, "LEARNING");
        User user = activeUser(8L);

        when(emailService.isConfigured()).thenReturn(true);
        when(outboxRepository.findDueIds(any(), any(Pageable.class))).thenReturn(List.of(102L));
        when(outboxRepository.claimById(eq(102L), any(), any(), eq("worker-test"))).thenReturn(1);
        when(outboxRepository.findById(102L)).thenReturn(Optional.of(row));
        when(userRepository.findById(8L)).thenReturn(Optional.of(user));
        when(emailService.deliverNotification(anyString(), anyString(), any()))
                .thenReturn(DeliveryResult.permanent("SMTP_PERMANENT_REJECT", "550 5.1.1 User unknown"));

        int sent = service.processPendingBatch();

        assertThat(sent).isZero();
        assertThat(row.getAttemptCount()).isEqualTo(1);
        assertThat(row.getStatus()).isEqualTo(EmailOutboxStatus.FAILED_PERMANENT);
        assertThat(row.getLastError()).contains("550 5.1.1");
    }

    // Trường hợp: Một worker khác đã nhận email ID 103 trước.
    // Mong đợi: Worker hiện tại không gửi email.
    @Test
    void skipsEntryWhenAlreadyClaimedByAnotherWorker() {
        when(emailService.isConfigured()).thenReturn(true);
        when(outboxRepository.findDueIds(any(), any(Pageable.class))).thenReturn(List.of(103L));
        when(outboxRepository.claimById(eq(103L), any(), any(), eq("worker-test"))).thenReturn(0);

        int sent = service.processPendingBatch();

        assertThat(sent).isZero();
        verify(emailService, never()).deliverNotification(any(), any(), any());
    }

    // Trường hợp: Người dùng tắt email nhắc học sau khi email vào hàng đợi.
    // Mong đợi: Hủy hàng đợi và không gọi dịch vụ gửi.
    @Test
    void cancelsQueuedOptionalEmailWhenUserOptedOutBeforeDelivery() {
        EmailOutbox row = baseOutboxRow(104L, 10L, NotificationEventCode.LEARNING_REMINDER, "LEARNING_REMINDER");
        User user = activeUser(10L);
        user.setLearningReminderEmailEnabled(false);

        when(emailService.isConfigured()).thenReturn(true);
        when(outboxRepository.findDueIds(any(), any(Pageable.class))).thenReturn(List.of(104L));
        when(outboxRepository.claimById(eq(104L), any(), any(), eq("worker-test"))).thenReturn(1);
        when(outboxRepository.findById(104L)).thenReturn(Optional.of(row));
        when(userRepository.findById(10L)).thenReturn(Optional.of(user));

        int sent = service.processPendingBatch();

        assertThat(sent).isZero();
        assertThat(row.getStatus()).isEqualTo(EmailOutboxStatus.CANCELLED);
        assertThat(row.getLastError()).contains("no longer eligible");
        verify(emailService, never()).deliverNotification(any(), any(), any());
    }

    // Trường hợp: Một học viên đã ôn hết từ đến hạn; học viên khác còn 2 từ
    // dù hàng đợi cũ ghi 9 từ.
    // Mong đợi: Hủy email đầu, gửi email thứ hai với số liệu 2/21/8 được cập nhật.
    @Test
    void cancelsVocabularyReminderIfAllDueWordsWereReviewedBeforeSendAndRefreshesStaleCountsOtherwise() {
        EmailOutbox rowCancelled = baseOutboxRow(
                105L, 11L, NotificationEventCode.VOCABULARY_REVIEW_REMINDER, "VOCABULARY_REMINDER");
        rowCancelled.setMetadataJson("{\"dueWords\":5,\"totalWords\":10,\"masteredWords\":2}");
        User user11 = activeUser(11L);
        user11.setVocabularyReminderEmailEnabled(true);

        EmailOutbox rowUpdated = baseOutboxRow(
                106L, 12L, NotificationEventCode.VOCABULARY_REVIEW_REMINDER, "VOCABULARY_REMINDER");
        rowUpdated.setMetadataJson("{\"dueWords\":9,\"totalWords\":20,\"masteredWords\":5}");
        User user12 = activeUser(12L);
        user12.setVocabularyReminderEmailEnabled(true);

        when(emailService.isConfigured()).thenReturn(true);
        when(outboxRepository.findDueIds(any(), any(Pageable.class))).thenReturn(List.of(105L, 106L));
        when(outboxRepository.claimById(eq(105L), any(), any(), eq("worker-test"))).thenReturn(1);
        when(outboxRepository.claimById(eq(106L), any(), any(), eq("worker-test"))).thenReturn(1);
        when(outboxRepository.findById(105L)).thenReturn(Optional.of(rowCancelled));
        when(outboxRepository.findById(106L)).thenReturn(Optional.of(rowUpdated));
        when(userRepository.findById(11L)).thenReturn(Optional.of(user11));
        when(userRepository.findById(12L)).thenReturn(Optional.of(user12));
        when(dueVocabularyLookupPort.findDueSnapshot(11L))
                .thenReturn(Optional.of(new VocabularyDueSnapshot(0L, 10L, 6L)));
        when(dueVocabularyLookupPort.findDueSnapshot(12L))
                .thenReturn(Optional.of(new VocabularyDueSnapshot(2L, 21L, 8L)));
        when(emailService.deliverNotification(eq("learner12@example.com"), eq("Learner 12"), any()))
                .thenReturn(DeliveryResult.ok());

        int sent = service.processPendingBatch();

        assertThat(sent).isEqualTo(1);
        assertThat(rowCancelled.getStatus()).isEqualTo(EmailOutboxStatus.CANCELLED);
        assertThat(rowUpdated.getStatus()).isEqualTo(EmailOutboxStatus.SENT);
        assertThat(rowUpdated.getSentAt()).isEqualTo(fixedClock.instant());

        ArgumentCaptor<NotificationMessage> sentMessage = ArgumentCaptor.forClass(NotificationMessage.class);
        verify(emailService, times(1)).deliverNotification(
                eq("learner12@example.com"), eq("Learner 12"), sentMessage.capture());
        assertThat(sentMessage.getValue().metadata())
                .containsEntry("dueWords", 2L)
                .containsEntry("totalWords", 21L)
                .containsEntry("masteredWords", 8L);
        assertThat(sentMessage.getValue().messageEn()).contains("2 words ready");
    }

    // Trường hợp: SMTP chưa được cấu hình khi chạy xử lý hàng đợi.
    // Mong đợi: Không gửi hoặc truy cập repository, không tiêu hao lượt thử.
    @Test
    void doesNotBurnAttemptsWhenMailTransportIsNotConfigured() {
        when(emailService.isConfigured()).thenReturn(false);

        int sent = service.processPendingBatch();

        assertThat(sent).isZero();
        verifyNoInteractions(outboxRepository);
    }

    // Trường hợp: Xóa log trạng thái cuối cũ hơn 30 ngày theo lô 500 rồi 120.
    // Mong đợi: Trả tổng 620 và dùng đúng thời điểm cắt cho cả hai lô.
    @Test
    void cleanupDeletesExpiredTerminalLogsAcrossBatches() {
        properties.setEmailOutboxRetentionDays(30);
        when(outboxRepository.deleteExpiredTerminalRows(any(Timestamp.class), eq(500)))
                .thenReturn(500)
                .thenReturn(120);

        int removed = service.cleanupExpiredTerminalRows();

        assertThat(removed).isEqualTo(620);
        ArgumentCaptor<Timestamp> cutoffCaptor = ArgumentCaptor.forClass(Timestamp.class);
        verify(outboxRepository, times(2)).deleteExpiredTerminalRows(cutoffCaptor.capture(), eq(500));
        assertThat(cutoffCaptor.getValue().toInstant())
                .isEqualTo(fixedClock.instant().minus(Duration.ofDays(30)));
    }

    // Trường hợp: Địa chỉ sai, SMTP lỗi 550 và SMTP lỗi tạm 421.
    // Mong đợi: Phân loại hai lỗi đầu là vĩnh viễn, lỗi 421 là tạm thời.
    @Test
    void emailServiceClassifiesPermanentVsTransientSmtpFailures() throws Exception {
        JavaMailSender sender = mock(JavaMailSender.class);
        JavaMailSenderImpl factory = new JavaMailSenderImpl();
        when(sender.createMimeMessage()).thenAnswer(inv -> factory.createMimeMessage());
        EmailProperties emailProps = new EmailProperties();
        emailProps.setEnabled(true);
        EmailService realEmailService = new EmailService(
                sender,
                new EmailTemplateRenderer(new EmailLinkResolver("https://holavietnamese.online", emailProps), fixedClock),
                emailProps,
                true,
                "no-reply@holavietnamese.com",
                "secret");

        NotificationMessage msg = NotificationMessage.standard(
                "Khóa học", "Đã đăng ký", NotificationType.COURSE, "/learn/1")
                .withEnglish("Enrolled", "You joined Course 1")
                .withEvent(NotificationEventCode.LEARNING_COURSE_ENROLLED);

        assertThat(realEmailService.deliverNotification("bad address", "User", msg).permanentFailure()).isTrue();

        doThrow(new MailSendException(
                "Failed",
                new SendFailedException(
                        "550 5.1.1 User unknown",
                        null,
                        null,
                        null,
                        new InternetAddress[] {new InternetAddress("nobody@example.com")})))
                .when(sender).send(any(MimeMessage.class));
        DeliveryResult permanentSmtp = realEmailService.deliverNotification("nobody@example.com", "User", msg);
        assertThat(permanentSmtp.sent()).isFalse();
        assertThat(permanentSmtp.permanentFailure()).isTrue();

        doThrow(new MailSendException("Connection timed out", new MessagingException("421 Try again later")))
                .when(sender).send(any(MimeMessage.class));
        DeliveryResult transientSmtp = realEmailService.deliverNotification("user@example.com", "User", msg);
        assertThat(transientSmtp.sent()).isFalse();
        assertThat(transientSmtp.permanentFailure()).isFalse();

        assertThat(EmailService.classifySendFailure(new AddressException("Bad address")).permanentFailure()).isTrue();
    }

    private static EmailOutbox baseOutboxRow(
            Long id, Long userId, NotificationEventCode eventCode, String category) {
        EmailOutbox row = new EmailOutbox();
        row.setId(id);
        row.setUserId(userId);
        row.setRecipientEmail("learner" + userId + "@example.com");
        row.setRecipientName("Learner " + userId);
        row.setEventCode(eventCode.name());
        row.setEmailCategory(category);
        row.setNotificationType(NotificationType.LESSON.name());
        row.setTitle("Title");
        row.setMessage("Message");
        row.setTitleEn("Title EN");
        row.setMessageEn("Message EN");
        row.setLinkUrl("/vocabulary/review");
        row.setStatus(EmailOutboxStatus.PROCESSING);
        row.setLockOwner("worker-test");
        row.setMaxAttempts(4);
        row.setAttemptCount(0);
        return row;
    }

    private static User activeUser(Long id) {
        User u = new User();
        u.setId(id);
        u.setEmail("learner" + id + "@example.com");
        u.setFullName("Learner " + id);
        u.setEnabled(true);
        u.setStatus("ACTIVE");
        u.setIsRemoved(false);
        u.setEmailVerified(true);
        return u;
    }
}
