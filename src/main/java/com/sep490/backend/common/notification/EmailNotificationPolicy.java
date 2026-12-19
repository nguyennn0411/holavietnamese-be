/**
 * Quy tắc quyết định một thông báo có gửi kèm email không (theo loại và mức bắt buộc).
 */
package com.sep490.backend.common.notification;

/**
 * Central policy deciding whether a notification stays In-App only or is eligible for Email delivery,
 * based strictly on stable event codes and structural notification types rather than localized copy.
 */
public final class EmailNotificationPolicy {

    private EmailNotificationPolicy() {}

    public record Decision(
            boolean emailEligible,
            boolean mandatoryEmail,
            EmailCategory category) {}

    /** Đánh giá một thông báo. */
    public static Decision evaluate(NotificationMessage message) {
        if (message == null) {
            return new Decision(false, false, EmailCategory.SYSTEM);
        }

        NotificationEventCode eventCode = message.eventCode();
        if (eventCode != null) {
            return switch (eventCode) {
                case SECURITY_PASSWORD_CHANGED,
                        SECURITY_PASSWORD_RESET,
                        SECURITY_ACCOUNT_STATUS_CHANGED,
                        SECURITY_ROLE_CHANGED -> new Decision(true, true, EmailCategory.SECURITY);
                case WELCOME_ACCOUNT -> new Decision(true, false, EmailCategory.WELCOME);
                case ONBOARDING_COMPLETED -> new Decision(false, false, EmailCategory.WELCOME);
                case LEARNING_COURSE_ENROLLED,
                        LEARNING_COURSE_COMPLETED,
                        LEARNING_PATH_COURSES_COMPLETED,
                        LEARNING_PATH_COMPLETED,
                        LEARNING_PATH_LEVEL_ADVANCED -> new Decision(true, false, EmailCategory.LEARNING);
                case LEARNING_LESSON_COMPLETED,
                        LEARNING_QUIZ_PASSED,
                        LEARNING_QUIZ_PERFECT,
                        LEARNING_PATH_PREFERENCES_SAVED,
                        LEARNING_PATH_APPLIED -> new Decision(false, false, EmailCategory.LEARNING);
                case LEARNING_REMINDER -> new Decision(true, false, EmailCategory.LEARNING_REMINDER);
                case VOCABULARY_REVIEW_REMINDER -> new Decision(true, false, EmailCategory.VOCABULARY_REMINDER);
                case ACHIEVEMENT_BADGE_UNLOCKED,
                        STREAK_MILESTONE -> new Decision(true, false, EmailCategory.ACHIEVEMENT);
                case DAILY_XP_GOAL_COMPLETED,
                        STREAK_STARTED,
                        STREAK_FREEZE_EQUIPPED,
                        STREAK_FREEZE_USED -> new Decision(false, false, EmailCategory.ACHIEVEMENT);
                case AI_ROLEPLAY_COMPLETED -> new Decision(false, false, EmailCategory.SYSTEM);
                case CONTENT_REVIEW_SUBMITTED,
                        CONTENT_REVIEW_DECISION,
                        CONTENT_REVIEW_EDIT_REQUEST,
                        CONTENT_REVIEW_EDIT_DECISION -> new Decision(true, true, EmailCategory.CONTENT_REVIEW);
                case WEEKLY_LEARNING_REPORT -> new Decision(true, false, EmailCategory.WEEKLY_REPORT);
                case SYSTEM_BROADCAST,
                        SYSTEM_TEST -> new Decision(true, false, EmailCategory.SYSTEM);
            };
        }

        // Conservative fallback for callers without explicit event codes
        NotificationType type = message.type();
        return switch (type) {
            case SECURITY -> new Decision(true, true, EmailCategory.SECURITY);
            case CONTENT_REVIEW -> new Decision(true, true, EmailCategory.CONTENT_REVIEW);
            case WELCOME -> new Decision(true, false, EmailCategory.WELCOME);
            case COURSE -> new Decision(true, false, EmailCategory.LEARNING);
            case ACHIEVEMENT, STREAK -> new Decision(true, false, EmailCategory.ACHIEVEMENT);
            case LESSON, QUIZ -> new Decision(false, false, EmailCategory.LEARNING);
            case SYSTEM -> new Decision(true, false, EmailCategory.SYSTEM);
        };
    }
}
