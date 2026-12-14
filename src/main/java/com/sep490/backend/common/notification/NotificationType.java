/**
 * Loại thông báo (hệ thống, học tập, thành tích…).
 */
package com.sep490.backend.common.notification;

/** Stable notification categories shared by business modules and API clients. */
public enum NotificationType {
    SYSTEM,
    WELCOME,
    COURSE,
    LESSON,
    QUIZ,
    ACHIEVEMENT,
    STREAK,
    CONTENT_REVIEW,
    SECURITY
}
