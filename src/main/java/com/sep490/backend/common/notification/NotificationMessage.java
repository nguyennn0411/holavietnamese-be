package com.sep490.backend.common.notification;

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
        String messageEn) {

    public NotificationMessage {
        title = requireText(title, "title");
        message = requireText(message, "message");
        type = Objects.requireNonNullElse(type, NotificationType.SYSTEM);
        linkUrl = normalize(linkUrl);
        titleEn = normalize(titleEn);
        messageEn = normalize(messageEn);
    }

    public NotificationMessage(
            String title, String message, NotificationType type, String linkUrl, boolean mandatory) {
        this(title, message, type, linkUrl, mandatory, null, null);
    }

    public static NotificationMessage standard(
            String title, String message, NotificationType type, String linkUrl) {
        return new NotificationMessage(title, message, type, linkUrl, false);
    }

    public static NotificationMessage mandatory(
            String title, String message, NotificationType type, String linkUrl) {
        return new NotificationMessage(title, message, type, linkUrl, true);
    }

    /** Returns a copy carrying the English title and message. */
    public NotificationMessage withEnglish(String englishTitle, String englishMessage) {
        return new NotificationMessage(
                title, message, type, linkUrl, mandatory, englishTitle, englishMessage);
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
