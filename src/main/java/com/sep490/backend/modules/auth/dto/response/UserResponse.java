package com.sep490.backend.modules.auth.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * Thông tin người dùng trả về FE.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserResponse {
    Long id;
    String username;
    String email;
    String fullName;
    String phoneNumber;
    String avatarUrl;
    String country;
    String nativeLanguage;
    String learningGoal;
    String targetLevel;
    Integer dailyLearningGoalMinutes;
    Double audioSpeed;
    Boolean pronunciationHintsEnabled;
    Boolean autoTranslateEnabled;
    Boolean notificationsEnabled;
    Boolean learningEmailEnabled;
    Boolean learningReminderEmailEnabled;
    Boolean vocabularyReminderEmailEnabled;
    Boolean achievementEmailEnabled;
    Boolean weeklyReportEmailEnabled;
    Boolean systemEmailEnabled;
    Boolean contentReviewEmailEnabled;
    Boolean securityEmailEnabled;
    Boolean onboardingCompleted;
    Boolean emailVerified;
    Integer streakCount;
    Integer totalXp;
    Integer hearts;
    String status;
    String role;
    Set<String> permissions;
    String token;
    String verificationOtp;
    LocalDateTime createdAt;
}
