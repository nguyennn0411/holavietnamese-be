package com.sep490.backend.modules.auth.service;

import com.sep490.backend.common.dto.PageResponse;
import com.sep490.backend.common.exception.AppException;
import com.sep490.backend.common.exception.ErrorCode;
import com.sep490.backend.common.notification.EmailCategory;
import com.sep490.backend.common.notification.EmailNotificationPolicy;
import com.sep490.backend.common.notification.EmailOutboxPort;
import com.sep490.backend.common.notification.NotificationMessage;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.common.notification.NotificationProperties;
import com.sep490.backend.common.notification.NotificationType;
import com.sep490.backend.modules.auth.dto.response.NotificationResponse;
import com.sep490.backend.modules.auth.entity.Notification;
import com.sep490.backend.modules.auth.entity.User;
import com.sep490.backend.modules.auth.repository.NotificationRepository;
import com.sep490.backend.modules.auth.repository.UserRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

/**
 * Nghiệp vụ thông báo: lấy danh sách, đánh dấu đã đọc, xóa, tạo và gửi
 * (kèm đẩy SSE và email).
 */
@Service
@Slf4j
public class NotificationService implements NotificationPort {

    private static final String DEFAULT_TYPE = NotificationType.SYSTEM.name();
    private static final int MAX_MESSAGE_LENGTH = 5_000;

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final NotificationStreamHub streamHub;
    private final NotificationProperties properties;
    private final Clock clock;
    private final EmailService emailService;
    private final EmailOutboxPort emailOutboxPort;

    @Autowired
    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository,
            NotificationStreamHub streamHub,
            NotificationProperties properties,
            Clock clock,
            EmailService emailService,
            @Autowired(required = false) EmailOutboxPort emailOutboxPort) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.streamHub = streamHub;
        this.properties = properties;
        this.clock = clock;
        this.emailService = emailService;
        this.emailOutboxPort = emailOutboxPort;
    }

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository,
            NotificationStreamHub streamHub,
            NotificationProperties properties,
            Clock clock,
            EmailService emailService) {
        this(notificationRepository, userRepository, streamHub, properties, clock, emailService, null);
    }

    NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository,
            NotificationStreamHub streamHub,
            NotificationProperties properties,
            Clock clock) {
        this(notificationRepository, userRepository, streamHub, properties, clock, null, null);
    }

    /** Danh sách thông báo của tôi. */
    @Transactional(readOnly = true)
    public List<NotificationResponse> getUserNotifications() {
        User user = getCurrentUser();
        return notificationRepository.findByUserIdOrderByCreatedAtDescIdDesc(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    /** Danh sách có phân trang và lọc đã đọc. */
    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> getUserNotifications(int page, int size, Boolean isRead) {
        User user = getCurrentUser();
        int safePage = Math.max(1, page);
        int safeSize = Math.min(Math.max(1, size), Math.max(1, properties.getMaxPageSize()));
        PageRequest pageable = PageRequest.of(safePage - 1, safeSize);

        Page<Notification> notifications = isRead == null
                ? notificationRepository.findByUserIdOrderByCreatedAtDescIdDesc(user.getId(), pageable)
                : notificationRepository.findByUserIdAndIsReadOrderByCreatedAtDescIdDesc(
                        user.getId(), isRead, pageable);

        return PageResponse.<NotificationResponse>builder()
                .content(notifications.getContent().stream().map(this::mapToResponse).toList())
                .page(safePage)
                .size(safeSize)
                .totalElements(notifications.getTotalElements())
                .totalPages(notifications.getTotalPages())
                .build();
    }

    /** Số thông báo chưa đọc. */
    @Transactional(readOnly = true)
    public long countUnread() {
        return notificationRepository.countByUserIdAndIsReadFalse(getCurrentUser().getId());
    }

    /** Đánh dấu một thông báo đã đọc. */
    @Transactional
    public void markAsRead(Long notificationId) {
        User user = getCurrentUser();
        Notification notification = notificationRepository.findByIdAndUserId(notificationId, user.getId())
                .orElseThrow(() -> notFound());

        if (Boolean.TRUE.equals(notification.getIsRead())) {
            return;
        }

        notification.setIsRead(true);
        notificationRepository.saveAndFlush(notification);
        long unreadCount = notificationRepository.countByUserIdAndIsReadFalse(user.getId());
        afterCommit(() -> streamHub.pushRead(user.getId(), notificationId, unreadCount));
    }

    /** Đánh dấu tất cả đã đọc. */
    @Transactional
    public void markAllAsRead() {
        User user = getCurrentUser();
        int changed = notificationRepository.markAllAsReadByUserId(user.getId());
        if (changed > 0) {
            afterCommit(() -> streamHub.pushReadAll(user.getId()));
        }
    }

    /** Xóa thông báo. */
    @Transactional
    public void deleteNotification(Long notificationId) {
        User user = getCurrentUser();
        if (notificationRepository.deleteByIdAndUserId(notificationId, user.getId()) == 0) {
            throw notFound();
        }
        long unreadCount = notificationRepository.countByUserIdAndIsReadFalse(user.getId());
        afterCommit(() -> streamHub.pushDeleted(user.getId(), notificationId, unreadCount));
    }

    /** Direct creation API retained for administrative/dev use. */
    @Transactional
    public NotificationResponse createNotification(User user, NotificationMessage message) {
        return persist(user, message, null, isInAppEligible(user, message), isEmailEligible(user, message));
    }

    /** Direct creation API retained for administrative/dev use. */
    @Transactional
    public NotificationResponse createNotification(
            User user, String title, String message, String type, String linkUrl) {
        return createNotification(user, NotificationMessage.standard(
                title, message, parseType(type), linkUrl));
    }

    /** Tạo thông báo. */
    @Transactional
    public NotificationResponse createNotification(
            Long userId, String title, String message, String type, String linkUrl) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        return createNotification(user, title, message, type, linkUrl);
    }

    /** Broadcasts a non-mandatory message to active users matching in-app or email preferences. */
    @Transactional
    public int createNotificationForAll(
            String title, String message, String type, String linkUrl) {
        return broadcast(NotificationMessage.standard(title, message, parseType(type), linkUrl));
    }

    /** Gửi thông báo cho một người. */
    @Override
    @Transactional
    public boolean send(Long userId, NotificationMessage message) {
        return sendOnce(userId, message, null);
    }

    /** Gửi một lần duy nhất cho một sự kiện (không gửi trùng). */
    @Override
    @Transactional
    public boolean sendOnce(Long userId, NotificationMessage message, String eventKey) {
        if (!properties.isEnabled()) {
            return false;
        }

        String normalizedEventKey = normalizeEventKey(eventKey);
        User user = normalizedEventKey == null
                ? userRepository.findById(userId).orElse(null)
                : userRepository.findByIdForUpdate(userId).orElse(null);
        if (user == null) {
            log.debug("Bỏ qua thông báo vì user {} không còn tồn tại", userId);
            return false;
        }
        boolean sendInApp = isInAppEligible(user, message);
        boolean sendEmail = isEmailEligible(user, message);
        if (!sendInApp && !sendEmail) {
            return false;
        }

        if (normalizedEventKey != null && isDuplicateEvent(userId, normalizedEventKey, sendEmail)) {
            return false;
        }

        persist(user, message, normalizedEventKey, sendInApp, sendEmail);
        return true;
    }

    /** Gửi cho tất cả người có vai trò. */
    @Override
    @Transactional
    public int sendToRole(String role, NotificationMessage message) {
        if (!properties.isEnabled() || role == null || role.isBlank()) {
            return 0;
        }
        int sent = 0;
        for (User user : userRepository.findActiveUsersByRole(role.trim().toUpperCase(Locale.ROOT))) {
            boolean sendInApp = isInAppEligible(user, message);
            boolean sendEmail = isEmailEligible(user, message);
            if (sendInApp || sendEmail) {
                persist(user, message, null, sendInApp, sendEmail);
                sent++;
            }
        }
        return sent;
    }

    /** Gửi cho tất cả người dùng. */
    @Override
    @Transactional
    public int broadcast(NotificationMessage message) {
        if (!properties.isEnabled()) {
            return 0;
        }
        int sent = 0;
        for (User user : userRepository.findAllActiveUsers()) {
            boolean sendInApp = isInAppEligible(user, message);
            boolean sendEmail = isEmailEligible(user, message);
            if (sendInApp || sendEmail) {
                persist(user, message, null, sendInApp, sendEmail);
                sent++;
            }
        }
        return sent;
    }

    /** Người dùng đang đăng nhập. */
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
        return userRepository.findActiveByUsernameWithRoles(authentication.getName())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
    }

    private NotificationResponse persist(
            User user,
            NotificationMessage message,
            String eventKey,
            boolean sendInApp,
            boolean sendEmail) {
        NotificationResponse response = null;
        if (sendInApp) {
            Notification notification = new Notification();
            notification.setUser(user);
            notification.setTitle(requireLength(message.title(), 200, "title"));
            notification.setMessage(requireLength(message.message(), MAX_MESSAGE_LENGTH, "message"));
            notification.setTitleEn(requireLength(message.titleEn(), 200, "titleEn"));
            notification.setMessageEn(requireLength(message.messageEn(), MAX_MESSAGE_LENGTH, "messageEn"));
            notification.setType(message.type().name());
            notification.setLinkUrl(requireLength(message.linkUrl(), 500, "linkUrl"));
            notification.setEventKey(requireLength(eventKey, 200, "eventKey"));
            notification.setIsRead(false);
            notification.setCreatedAt(LocalDateTime.ofInstant(clock.instant(), ZoneOffset.UTC));

            Notification saved = notificationRepository.save(notification);
            response = mapToResponse(saved);
            NotificationResponse ssePayload = response;
            afterCommit(() -> streamHub.push(user.getId(), ssePayload));
        }
        if (sendEmail) {
            if (useOutbox()) {
                emailOutboxPort.enqueue(user.getId(), user.getEmail(), user.getFullName(), message, eventKey);
            } else if (emailService != null) {
                afterCommit(() -> emailService.sendNotification(
                        user.getEmail(), user.getFullName(), message));
            }
        }
        return response;
    }

    private boolean isDuplicateEvent(Long userId, String normalizedEventKey, boolean sendEmail) {
        if (notificationRepository.findByUserIdAndEventKey(userId, normalizedEventKey).isPresent()) {
            return true;
        }
        return sendEmail && useOutbox() && emailOutboxPort.existsByIdempotencyKey(normalizedEventKey);
    }

    private boolean useOutbox() {
        return properties.isEmailOutboxEnabled() && emailOutboxPort != null;
    }

    private boolean isInAppEligible(User user, NotificationMessage message) {
        if (Boolean.TRUE.equals(user.getIsRemoved())) {
            return false;
        }
        if (message.mandatory()) {
            return true;
        }
        return user.isEnabled()
                && "ACTIVE".equalsIgnoreCase(user.getStatus())
                && !Boolean.FALSE.equals(user.getNotificationsEnabled());
    }

    private boolean isEmailEligible(User user, NotificationMessage message) {
        if (!properties.isEmailEnabled() || Boolean.TRUE.equals(user.getIsRemoved())) {
            return false;
        }
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            return false;
        }
        EmailNotificationPolicy.Decision decision = EmailNotificationPolicy.evaluate(message);
        if (!decision.emailEligible()) {
            return false;
        }
        if (decision.category() == EmailCategory.SECURITY) {
            return true;
        }
        if (!user.allowsEmail(decision.category())) {
            return false;
        }
        if (decision.mandatoryEmail() || message.mandatory()) {
            return true;
        }
        return user.isEnabled() && "ACTIVE".equalsIgnoreCase(user.getStatus());
    }

    private void afterCommit(Runnable action) {
        if (TransactionSynchronizationManager.isActualTransactionActive()
                && TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    safelyRun(action);
                }
            });
        } else {
            safelyRun(action);
        }
    }

    private void safelyRun(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            log.warn("Không thể đẩy sự kiện thông báo realtime: {}", exception.getMessage());
        }
    }

    private NotificationResponse mapToResponse(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .titleEn(notification.getTitleEn())
                .messageEn(notification.getMessageEn())
                .type(notification.getType())
                .linkUrl(notification.getLinkUrl())
                .isRead(notification.getIsRead())
                .createdAt(notification.getCreatedAt())
                .targetType(resolveTargetType(notification))
                .targetId(resolveTargetId(notification))
                .build();
    }

    private String resolveTargetType(Notification notification) {
        String linkUrl = notification.getLinkUrl();
        if (linkUrl != null && !linkUrl.isBlank()) {
            if (linkUrl.contains("badgeId=")) return "BADGE";
            if (linkUrl.contains("/courses/")) return "COURSE";
            if (linkUrl.contains("/lessons/")) return "LESSON";
        }
        if ("ACHIEVEMENT".equalsIgnoreCase(notification.getType())) return "BADGE";
        return notification.getType();
    }

    private String resolveTargetId(Notification notification) {
        String linkUrl = notification.getLinkUrl();
        if (linkUrl != null && !linkUrl.isBlank()) {
            java.util.regex.Matcher badgeMatcher = java.util.regex.Pattern.compile("[?&]badgeId=([^&#]+)").matcher(linkUrl);
            if (badgeMatcher.find()) return badgeMatcher.group(1);
            java.util.regex.Matcher courseMatcher = java.util.regex.Pattern.compile("/courses/([^/?&#]+)").matcher(linkUrl);
            if (courseMatcher.find()) return courseMatcher.group(1);
            java.util.regex.Matcher lessonMatcher = java.util.regex.Pattern.compile("/lessons/([^/?&#]+)").matcher(linkUrl);
            if (lessonMatcher.find()) return lessonMatcher.group(1);
        }
        return null;
    }

    private NotificationType parseType(String type) {
        if (type == null || type.isBlank()) {
            return NotificationType.SYSTEM;
        }
        try {
            return NotificationType.valueOf(type.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            log.debug("Loại thông báo '{}' không hợp lệ; dùng {}", type, DEFAULT_TYPE);
            return NotificationType.SYSTEM;
        }
    }

    private String normalizeEventKey(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String requireLength(String value, int maxLength, String field) {
        if (value != null && value.length() > maxLength) {
            throw new IllegalArgumentException(field + " must not exceed " + maxLength + " characters");
        }
        return value;
    }

    private ResponseStatusException notFound() {
        return new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Thông báo không tồn tại hoặc không thuộc về bạn");
    }
}
