/**
 * Hàng đợi email: đưa email vào hàng đợi, gửi theo lô, thử lại khi lỗi, dọn bản ghi cũ.
 */
package com.sep490.backend.modules.auth.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.common.notification.DueVocabularyLookupPort;
import com.sep490.backend.common.notification.DueVocabularyLookupPort.VocabularyDueSnapshot;
import com.sep490.backend.common.notification.EmailCategory;
import com.sep490.backend.common.notification.EmailNotificationPolicy;
import com.sep490.backend.common.notification.EmailOutboxPort;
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
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionOperations;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Coordinates durable transactional email enqueueing, lease-safe background claims,
 * live pre-send verification, bounded retries, and terminal retention cleanup.
 */
@Service
@Slf4j
public class EmailOutboxService implements EmailOutboxPort {

    private static final int CLEANUP_BATCH_SIZE = 500;
    private static final int MAX_CLEANUP_BATCHES_PER_RUN = 20;
    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {};

    private final EmailOutboxRepository outboxRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final NotificationProperties properties;
    private final Clock clock;
    private final TransactionOperations tx;
    private final DueVocabularyLookupPort dueVocabularyLookupPort;
    private final ObjectMapper objectMapper;
    private final String defaultWorkerOwner;

    @Autowired
    public EmailOutboxService(
            EmailOutboxRepository outboxRepository,
            UserRepository userRepository,
            EmailService emailService,
            NotificationProperties properties,
            Clock clock,
            PlatformTransactionManager transactionManager,
            @Autowired(required = false) DueVocabularyLookupPort dueVocabularyLookupPort,
            ObjectMapper objectMapper) {
        this(
                outboxRepository,
                userRepository,
                emailService,
                properties,
                clock,
                transactionManager == null
                        ? TransactionOperations.withoutTransaction()
                        : new TransactionTemplate(transactionManager),
                dueVocabularyLookupPort,
                objectMapper,
                "worker-" + UUID.randomUUID().toString().substring(0, 8));
    }

    EmailOutboxService(
            EmailOutboxRepository outboxRepository,
            UserRepository userRepository,
            EmailService emailService,
            NotificationProperties properties,
            Clock clock,
            TransactionOperations tx,
            DueVocabularyLookupPort dueVocabularyLookupPort,
            ObjectMapper objectMapper,
            String defaultWorkerOwner) {
        this.outboxRepository = outboxRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.properties = properties;
        this.clock = clock == null ? Clock.systemUTC() : clock;
        this.tx = tx == null ? TransactionOperations.withoutTransaction() : tx;
        this.dueVocabularyLookupPort = dueVocabularyLookupPort;
        this.objectMapper = objectMapper == null ? new ObjectMapper() : objectMapper;
        this.defaultWorkerOwner = defaultWorkerOwner;
    }

    /** Đưa một email vào hàng đợi (chống gửi trùng bằng idempotency key). */
    @Override
    public boolean enqueue(
            Long userId,
            String recipientEmail,
            String recipientName,
            NotificationMessage message,
            String idempotencyKey) {
        if (message == null || recipientEmail == null || recipientEmail.isBlank()) {
            return false;
        }
        String normalizedKey = normalizeKey(idempotencyKey);
        if (normalizedKey != null && outboxRepository.existsByIdempotencyKey(normalizedKey)) {
            return false;
        }

        EmailNotificationPolicy.Decision decision = EmailNotificationPolicy.evaluate(message);
        Instant now = clock.instant();

        EmailOutbox row = new EmailOutbox();
        row.setUserId(userId);
        row.setRecipientEmail(truncate(recipientEmail.trim(), 255));
        row.setRecipientName(recipientName == null ? null : truncate(recipientName.trim(), 255));
        row.setEventCode(resolveEventCodeString(message));
        row.setEmailCategory(decision.category().name());
        row.setNotificationType(message.type().name());
        row.setMandatory(message.mandatory());
        row.setTitle(truncate(message.title(), 255));
        row.setMessage(message.message());
        row.setTitleEn(truncate(message.titleEn(), 255));
        row.setMessageEn(message.messageEn());
        row.setLinkUrl(truncate(message.linkUrl(), 500));
        row.setMetadataJson(serializeMetadata(message.metadata()));
        row.setIdempotencyKey(normalizedKey);
        row.setStatus(EmailOutboxStatus.PENDING);
        row.setAttemptCount(0);
        row.setMaxAttempts(Math.max(1, properties.getEmailOutboxMaxAttempts()));
        row.setNextAttemptAt(now);
        row.setCreatedAt(now);
        row.setUpdatedAt(now);

        outboxRepository.save(row);
        return true;
    }

    @Override
    public boolean existsByIdempotencyKey(String idempotencyKey) {
        String normalizedKey = normalizeKey(idempotencyKey);
        return normalizedKey != null && outboxRepository.existsByIdempotencyKey(normalizedKey);
    }

    /** Gửi một lô email đang chờ. */
    public int processPendingBatch() {
        return processPendingBatch(defaultWorkerOwner);
    }

    int processPendingBatch(String workerOwner) {
        if (!properties.isEmailOutboxEnabled()
                || !properties.isEmailEnabled()
                || !emailService.isConfigured()) {
            return 0;
        }

        int batchSize = Math.max(1, Math.min(200, properties.getEmailOutboxBatchSize()));
        int lockSeconds = Math.max(30, properties.getEmailOutboxLockSeconds());

        List<Long> dueIds = tx.execute(status -> {
            Instant now = clock.instant();
            int exhausted = outboxRepository.recoverExhaustedStaleLocks(now);
            int recovered = outboxRepository.recoverRetryableStaleLocks(now);
            if (exhausted > 0 || recovered > 0) {
                log.warn("Recovered {} expired email outbox lock(s) ({} permanent, {} retryable)",
                        exhausted + recovered, exhausted, recovered);
            }
            return outboxRepository.findDueIds(now, PageRequest.of(0, batchSize));
        });

        if (dueIds == null || dueIds.isEmpty()) {
            return 0;
        }

        int sentCount = 0;
        for (Long outboxId : dueIds) {
            if (processSingleEntry(outboxId, workerOwner, lockSeconds)) {
                sentCount++;
            }
        }
        return sentCount;
    }

    /** Xóa các bản ghi đã xong và quá hạn. */
    public int cleanupExpiredTerminalRows() {
        if (!properties.isEmailOutboxEnabled()) {
            return 0;
        }
        int retentionDays = Math.max(1, properties.getEmailOutboxRetentionDays());
        Instant cutoff = clock.instant().minus(Duration.ofDays(retentionDays));
        Timestamp cutoffTs = Timestamp.from(cutoff);
        int totalDeleted = 0;
        for (int batch = 0; batch < MAX_CLEANUP_BATCHES_PER_RUN; batch++) {
            Integer deleted = tx.execute(status -> outboxRepository.deleteExpiredTerminalRows(cutoffTs, CLEANUP_BATCH_SIZE));
            int removed = deleted == null ? 0 : deleted;
            totalDeleted += removed;
            if (removed < CLEANUP_BATCH_SIZE) {
                break;
            }
        }
        if (totalDeleted > 0) {
            log.info("Cleaned up {} expired email outbox log row(s) older than {} days", totalDeleted, retentionDays);
        }
        return totalDeleted;
    }

    private boolean processSingleEntry(Long outboxId, String workerOwner, int lockSeconds) {
        PreparedDelivery prepared = tx.execute(status -> {
            Instant claimNow = clock.instant();
            Instant leaseUntil = claimNow.plusSeconds(lockSeconds);
            int claimed = outboxRepository.claimById(outboxId, claimNow, leaseUntil, workerOwner);
            if (claimed == 0) {
                return PreparedDelivery.skip();
            }
            EmailOutbox row = outboxRepository.findById(outboxId).orElse(null);
            if (row == null || !workerOwner.equals(row.getLockOwner())) {
                return PreparedDelivery.skip();
            }
            return prepareDelivery(row);
        });

        if (prepared == null || prepared.action() == PreparedAction.SKIP) {
            return false;
        }

        if (prepared.action() == PreparedAction.CANCEL) {
            tx.executeWithoutResult(status -> cancelClaimedRow(outboxId, workerOwner, prepared.cancelReason()));
            return false;
        }

        if (!emailService.isConfigured()) {
            tx.executeWithoutResult(status -> releaseForLaterWithoutPenalty(outboxId, workerOwner));
            return false;
        }

        DeliveryResult result = emailService.deliverNotification(
                prepared.recipientEmail(),
                prepared.recipientName(),
                prepared.notificationMessage());

        tx.executeWithoutResult(status -> finalizeClaimedRow(outboxId, workerOwner, result));
        return result.sent();
    }

    private PreparedDelivery prepareDelivery(EmailOutbox row) {
        String recipientEmail = row.getRecipientEmail();
        String recipientName = row.getRecipientName();
        NotificationMessage baseMessage = reconstructNotificationMessage(row);
        EmailNotificationPolicy.Decision decision = EmailNotificationPolicy.evaluate(baseMessage);
        EmailCategory category = parseCategory(row.getEmailCategory(), decision.category());

        if (row.getUserId() != null) {
            Optional<User> userOpt = userRepository.findById(row.getUserId());
            if (userOpt.isEmpty() || Boolean.TRUE.equals(userOpt.get().getIsRemoved())) {
                return PreparedDelivery.cancel("Recipient account is missing or removed");
            }
            User user = userOpt.get();
            if (user.getEmail() != null && !user.getEmail().isBlank()) {
                recipientEmail = user.getEmail().trim();
            }
            if (user.getFullName() != null && !user.getFullName().isBlank()) {
                recipientName = user.getFullName().trim();
            }
            if (recipientEmail == null || recipientEmail.isBlank()) {
                return PreparedDelivery.cancel("Recipient email address is blank");
            }
            if (!isLiveUserEligible(user, category, decision, row.isMandatory())) {
                return PreparedDelivery.cancel("Recipient no longer eligible for " + category.name());
            }
        }

        NotificationMessage effectiveMessage = refreshDynamicPayload(row, baseMessage);
        if (effectiveMessage == null) {
            return PreparedDelivery.cancel("Queued reminder is no longer due");
        }

        return PreparedDelivery.send(recipientEmail, recipientName, effectiveMessage);
    }

    private NotificationMessage refreshDynamicPayload(EmailOutbox row, NotificationMessage baseMessage) {
        if (NotificationEventCode.VOCABULARY_REVIEW_REMINDER.name().equals(row.getEventCode())
                && row.getUserId() != null
                && dueVocabularyLookupPort != null) {
            Optional<VocabularyDueSnapshot> snapshotOpt = dueVocabularyLookupPort.findDueSnapshot(row.getUserId());
            if (snapshotOpt.isEmpty() || snapshotOpt.get().dueWords() <= 0L) {
                return null;
            }
            VocabularyDueSnapshot snapshot = snapshotOpt.get();
            String noun = snapshot.dueWords() == 1L ? "word" : "words";
            return NotificationMessage.standard(
                            baseMessage.title(),
                            "Bạn có " + snapshot.dueWords() + " từ vựng đang chờ ôn tập trong Sổ tay từ vựng.",
                            baseMessage.type(),
                            baseMessage.linkUrl())
                    .withEnglish(
                            "Time to review your Vietnamese vocabulary!",
                            "You have " + snapshot.dueWords() + " " + noun
                                    + " ready for spaced-repetition review in your Vocabulary Notebook.")
                    .withEvent(NotificationEventCode.VOCABULARY_REVIEW_REMINDER)
                    .withMetadata(Map.of(
                            "dueWords", snapshot.dueWords(),
                            "totalWords", snapshot.totalWords(),
                            "masteredWords", snapshot.masteredWords()));
        }
        return baseMessage;
    }

    private boolean isLiveUserEligible(
            User user,
            EmailCategory category,
            EmailNotificationPolicy.Decision decision,
            boolean mandatoryFlag) {
        if (!properties.isEmailEnabled() || Boolean.TRUE.equals(user.getIsRemoved())) {
            return false;
        }
        if (category == EmailCategory.SECURITY) {
            return true;
        }
        if (!user.allowsEmail(category)) {
            return false;
        }
        if (category == EmailCategory.WEEKLY_REPORT || category == EmailCategory.VOCABULARY_REMINDER) {
            return Boolean.TRUE.equals(user.getEmailVerified())
                    && user.isEnabled()
                    && "ACTIVE".equalsIgnoreCase(user.getStatus());
        }
        if (decision.mandatoryEmail() || mandatoryFlag) {
            return true;
        }
        return user.isEnabled() && "ACTIVE".equalsIgnoreCase(user.getStatus());
    }

    private void cancelClaimedRow(Long outboxId, String workerOwner, String reason) {
        EmailOutbox row = outboxRepository.findById(outboxId).orElse(null);
        if (row == null
                || row.getStatus() != EmailOutboxStatus.PROCESSING
                || !workerOwner.equals(row.getLockOwner())) {
            return;
        }
        Instant now = clock.instant();
        row.setStatus(EmailOutboxStatus.CANCELLED);
        row.setLockedUntil(null);
        row.setLockOwner(null);
        row.setLastError(truncate(reason, 1000));
        row.setUpdatedAt(now);
        outboxRepository.save(row);
    }

    private void releaseForLaterWithoutPenalty(Long outboxId, String workerOwner) {
        EmailOutbox row = outboxRepository.findById(outboxId).orElse(null);
        if (row == null
                || row.getStatus() != EmailOutboxStatus.PROCESSING
                || !workerOwner.equals(row.getLockOwner())) {
            return;
        }
        Instant now = clock.instant();
        row.setStatus(EmailOutboxStatus.PENDING);
        row.setLockedUntil(null);
        row.setLockOwner(null);
        row.setUpdatedAt(now);
        outboxRepository.save(row);
    }

    private void finalizeClaimedRow(Long outboxId, String workerOwner, DeliveryResult result) {
        EmailOutbox row = outboxRepository.findById(outboxId).orElse(null);
        if (row == null
                || row.getStatus() != EmailOutboxStatus.PROCESSING
                || !workerOwner.equals(row.getLockOwner())) {
            return;
        }
        Instant now = clock.instant();
        int nextAttempt = row.getAttemptCount() + 1;
        row.setAttemptCount(nextAttempt);
        row.setLockedUntil(null);
        row.setLockOwner(null);
        row.setUpdatedAt(now);

        if (result.sent()) {
            row.setStatus(EmailOutboxStatus.SENT);
            row.setSentAt(now);
            row.setLastError(null);
            outboxRepository.save(row);
            return;
        }

        String errorDetail = truncate(
                (result.errorCode() == null ? "ERROR" : result.errorCode())
                        + ": "
                        + (result.errorMessage() == null ? "Email delivery failed" : result.errorMessage()),
                1000);
        row.setLastError(errorDetail);

        if (result.permanentFailure() || nextAttempt >= Math.max(1, row.getMaxAttempts())) {
            row.setStatus(EmailOutboxStatus.FAILED_PERMANENT);
            log.warn(
                    "Email outbox [id={}, event={}] failed permanently for [{}]: {}",
                    row.getId(),
                    row.getEventCode(),
                    EmailService.maskEmail(row.getRecipientEmail()),
                    errorDetail);
        } else {
            row.setStatus(EmailOutboxStatus.PENDING);
            row.setNextAttemptAt(computeNextAttemptAt(now, nextAttempt));
        }
        outboxRepository.save(row);
    }

    /** Backoff schedule: attempt 1 failure -> +1m, attempt 2 failure -> +5m, attempt 3+ failure -> +15m. */
    static Instant computeNextAttemptAt(Instant now, int failedAttemptCount) {
        Duration delay = switch (failedAttemptCount) {
            case 1 -> Duration.ofMinutes(1);
            case 2 -> Duration.ofMinutes(5);
            default -> Duration.ofMinutes(15);
        };
        return now.plus(delay);
    }

    private NotificationMessage reconstructNotificationMessage(EmailOutbox row) {
        NotificationType type = parseNotificationType(row.getNotificationType());
        NotificationEventCode eventCode = parseEventCode(row.getEventCode());
        Map<String, Object> metadata = deserializeMetadata(row.getMetadataJson());
        return new NotificationMessage(
                row.getTitle(),
                row.getMessage(),
                type,
                row.getLinkUrl(),
                row.isMandatory(),
                row.getTitleEn(),
                row.getMessageEn(),
                eventCode,
                metadata);
    }

    private String resolveEventCodeString(NotificationMessage message) {
        if (message.eventCode() != null) {
            return message.eventCode().name();
        }
        return truncate("TYPE_" + message.type().name(), 80);
    }

    private static NotificationType parseNotificationType(String raw) {
        if (raw == null || raw.isBlank()) {
            return NotificationType.SYSTEM;
        }
        try {
            return NotificationType.valueOf(raw.trim());
        } catch (IllegalArgumentException ignored) {
            return NotificationType.SYSTEM;
        }
    }

    private static NotificationEventCode parseEventCode(String raw) {
        if (raw == null || raw.isBlank() || raw.startsWith("TYPE_")) {
            return null;
        }
        try {
            return NotificationEventCode.valueOf(raw.trim());
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static EmailCategory parseCategory(String raw, EmailCategory fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return EmailCategory.valueOf(raw.trim());
        } catch (IllegalArgumentException ignored) {
            return fallback;
        }
    }

    private String serializeMetadata(Map<String, Object> metadata) {
        if (metadata == null || metadata.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(metadata);
        } catch (JsonProcessingException ex) {
            log.warn("Could not serialize notification metadata JSON: {}", ex.getMessage());
            return null;
        }
    }

    private Map<String, Object> deserializeMetadata(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyMap();
        }
        try {
            Map<String, Object> parsed = objectMapper.readValue(json, MAP_TYPE);
            return parsed == null ? Collections.emptyMap() : parsed;
        } catch (JsonProcessingException ex) {
            log.warn("Could not parse outbox metadata JSON: {}", ex.getMessage());
            return Collections.emptyMap();
        }
    }

    private static String normalizeKey(String key) {
        if (key == null || key.isBlank()) {
            return null;
        }
        String trimmed = key.trim();
        return trimmed.length() > 200 ? trimmed.substring(0, 200) : trimmed;
    }

    private static String truncate(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        return value.length() > maxLength ? value.substring(0, maxLength) : value;
    }

    private enum PreparedAction {
        SEND,
        CANCEL,
        SKIP
    }

    private record PreparedDelivery(
            PreparedAction action,
            String recipientEmail,
            String recipientName,
            NotificationMessage notificationMessage,
            String cancelReason) {

        static PreparedDelivery send(String email, String name, NotificationMessage msg) {
            return new PreparedDelivery(PreparedAction.SEND, email, name, msg, null);
        }

        static PreparedDelivery cancel(String reason) {
            return new PreparedDelivery(PreparedAction.CANCEL, null, null, null, reason);
        }

        static PreparedDelivery skip() {
            return new PreparedDelivery(PreparedAction.SKIP, null, null, null, null);
        }
    }
}
