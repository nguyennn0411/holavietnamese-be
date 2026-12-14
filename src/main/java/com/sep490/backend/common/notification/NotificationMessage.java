/**
 * Nội dung một thông báo (tiêu đề, nội dung song ngữ, liên kết, loại, có gửi email không).
 */
package com.sep490.backend.common.notification;

import java.util.Map;
import java.util.Objects;

/**
 * Channel-neutral notification content. {@code title}/{@code message} are the Vietnamese text;
 * {@code titleEn}/{@code messageEn} are the optional English text shown when the learner uses the
 * English interface (in the app and in the notification email).
 */
public record NotificationMessage(
        String title,
        String message,
        NotificationType type,
        String linkUrl,
        boolean mandatory,
        String titleEn,
        String messageEn,
        NotificationEventCode eventCode,
        Map<String, Object> metadata) {

    public NotificationMessage {
        title = requireText(title, "title");
        message = requireText(message, "message");
        type = Objects.requireNonNullElse(type, NotificationType.SYSTEM);
        linkUrl = normalize(linkUrl);
        titleEn = normalize(titleEn);
        messageEn = normalize(messageEn);
        metadata = metadata == null || metadata.isEmpty() ? Map.of() : Map.copyOf(metadata);
    }

    public NotificationMessage(
            String title,
            String message,
            NotificationType type,
            String linkUrl,
            boolean mandatory,
            String titleEn,
            String messageEn) {
        this(title, message, type, linkUrl, mandatory, titleEn, messageEn, null, Map.of());
    }

    public NotificationMessage(
            String title, String message, NotificationType type, String linkUrl, boolean mandatory) {
        this(title, message, type, linkUrl, mandatory, null, null, null, Map.of());
    }

    /** Thông báo thường (người dùng có thể tắt email). */
    public static NotificationMessage standard(
            String title, String message, NotificationType type, String linkUrl) {
        return new NotificationMessage(title, message, type, linkUrl, false);
    }

    /** Thông báo bắt buộc (luôn gửi). */
    public static NotificationMessage mandatory(
            String title, String message, NotificationType type, String linkUrl) {
        return new NotificationMessage(title, message, type, linkUrl, true);
    }

    /** Returns a copy carrying the English title and message. */
    public NotificationMessage withEnglish(String englishTitle, String englishMessage) {
        return new NotificationMessage(
                title, message, type, linkUrl, mandatory, englishTitle, englishMessage, eventCode, metadata);
    }

    /** Returns a copy tagged with a stable event code for policy and template routing. */
    public NotificationMessage withEvent(NotificationEventCode code) {
        return new NotificationMessage(
                title, message, type, linkUrl, mandatory, titleEn, messageEn, code, metadata);
    }

    /** Returns a copy carrying structured template metadata. */
    public NotificationMessage withMetadata(Map<String, Object> extraMetadata) {
        return new NotificationMessage(
                title, message, type, linkUrl, mandatory, titleEn, messageEn, eventCode, extraMetadata);
    }

    /** Title in the requested language, falling back to Vietnamese when no English text exists. */
    public String titleFor(boolean english) {
        return english && titleEn != null ? titleEn : title;
    }

    /** Message in the requested language, falling back to Vietnamese when no English text exists. */
    public String messageFor(boolean english) {
        return english && messageEn != null ? messageEn : message;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }

    private static String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
