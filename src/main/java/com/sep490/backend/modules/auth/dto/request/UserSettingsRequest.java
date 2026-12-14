package com.sep490.backend.modules.auth.dto.request;

import lombok.Getter;
import lombok.Setter;

/**
 * Dữ liệu cập nhật cài đặt người dùng.
 */
@Getter
@Setter
public class UserSettingsRequest extends RoleMutationProtectedRequest {
    /** Null means that the corresponding setting is not part of this partial update. */
    private Double audioSpeed;
    private Boolean pronunciationHintsEnabled;
    private Boolean autoTranslateEnabled;
    private Boolean notificationsEnabled;
    private Boolean learningEmailEnabled;
    private Boolean learningReminderEmailEnabled;
    private Boolean vocabularyReminderEmailEnabled;
    private Boolean achievementEmailEnabled;
    private Boolean weeklyReportEmailEnabled;
    private Boolean systemEmailEnabled;
    private Boolean contentReviewEmailEnabled;
    private Integer dailyLearningGoalMinutes;
}
