/**
 * Các loại email (để người dùng bật/tắt nhận theo loại).
 */
package com.sep490.backend.common.notification;

/** Functional category used by email routing, user preference checks, and templates. */
public enum EmailCategory {
    AUTHENTICATION,
    SECURITY,
    WELCOME,
    LEARNING,
    ACHIEVEMENT,
    LEARNING_REMINDER,
    VOCABULARY_REMINDER,
    CONTENT_REVIEW,
    WEEKLY_REPORT,
    SYSTEM
}
