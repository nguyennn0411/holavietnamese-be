package com.sep490.backend.common.notification;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * Kiểm thử chính sách phát email theo loại sự kiện thông báo.
 * Loại kiểm thử: Unit Test; phân biệt thông báo trong ứng dụng, học tập, bảo mật và từ vựng.
 */
class EmailNotificationPolicyTests {

    // Trường hợp: Các sự kiện onboarding, học tập, XP, streak và roleplay chỉ dùng trong ứng dụng.
    // Mong đợi: Không sự kiện nào đủ điều kiện phát email.
    @Test
    void inAppOnlyEventsDoNotEmitEmails() {
        NotificationEventCode[] inAppOnly = {
                NotificationEventCode.ONBOARDING_COMPLETED,
                NotificationEventCode.LEARNING_LESSON_COMPLETED,
                NotificationEventCode.LEARNING_QUIZ_PASSED,
                NotificationEventCode.LEARNING_QUIZ_PERFECT,
                NotificationEventCode.LEARNING_PATH_PREFERENCES_SAVED,
                NotificationEventCode.LEARNING_PATH_APPLIED,
                NotificationEventCode.DAILY_XP_GOAL_COMPLETED,
                NotificationEventCode.STREAK_STARTED,
                NotificationEventCode.STREAK_FREEZE_EQUIPPED,
                NotificationEventCode.STREAK_FREEZE_USED,
                NotificationEventCode.AI_ROLEPLAY_COMPLETED
        };

        for (NotificationEventCode code : inAppOnly) {
            NotificationMessage message = NotificationMessage.standard(
                    "Title", "Body", NotificationType.SYSTEM, "/learn/1").withEvent(code);
            EmailNotificationPolicy.Decision decision = EmailNotificationPolicy.evaluate(message);
            assertThat(decision.emailEligible())
                    .as("Expected %s to stay in-app only", code)
                    .isFalse();
        }
    }

    // Trường hợp: Các sự kiện có cùng loại hiển thị nhưng khác mã sự kiện và phân loại email.
    // Mong đợi: Lộ trình không gửi email; ghi danh, bảo mật và nhắc từ vựng có đúng chính sách.
    @Test
    void policyUsesEventCodeInsteadOfLocalizedTitleAndSeparatesCourseAndAchievementSubtypes() {
        NotificationMessage coursePathSaved = NotificationMessage.standard(
                "Đã lưu", "Nội dung", NotificationType.COURSE, "/learning-path")
                .withEvent(NotificationEventCode.LEARNING_PATH_PREFERENCES_SAVED);
        NotificationMessage courseEnrolled = NotificationMessage.standard(
                "Khóa học", "Nội dung", NotificationType.COURSE, "/learn/1")
                .withEvent(NotificationEventCode.LEARNING_COURSE_ENROLLED);
        NotificationMessage securityAlert = NotificationMessage.mandatory(
                "Security", "Changed", NotificationType.SECURITY, "/settings")
                .withEvent(NotificationEventCode.SECURITY_PASSWORD_CHANGED);
        NotificationMessage vocabReminder = NotificationMessage.standard(
                "Ôn tập", "Từ vựng", NotificationType.LESSON, "/vocabulary/review")
                .withEvent(NotificationEventCode.VOCABULARY_REVIEW_REMINDER);

        assertThat(EmailNotificationPolicy.evaluate(coursePathSaved).emailEligible()).isFalse();
        assertThat(EmailNotificationPolicy.evaluate(courseEnrolled))
                .extracting(
                        EmailNotificationPolicy.Decision::emailEligible,
                        EmailNotificationPolicy.Decision::category)
                .containsExactly(true, EmailCategory.LEARNING);
        assertThat(EmailNotificationPolicy.evaluate(securityAlert))
                .extracting(
                        EmailNotificationPolicy.Decision::emailEligible,
                        EmailNotificationPolicy.Decision::mandatoryEmail,
                        EmailNotificationPolicy.Decision::category)
                .containsExactly(true, true, EmailCategory.SECURITY);
        assertThat(EmailNotificationPolicy.evaluate(vocabReminder))
                .extracting(
                        EmailNotificationPolicy.Decision::emailEligible,
                        EmailNotificationPolicy.Decision::category)
                .containsExactly(true, EmailCategory.VOCABULARY_REMINDER);
    }
}
