package com.sep490.backend.modules.learning.progress.service;
import com.sep490.backend.modules.learning.progress.util.UserLevelCalculator;
import com.sep490.backend.modules.learning.course.repository.EnrollmentRepository;
import com.sep490.backend.modules.learning.progress.entity.XpRule;
import com.sep490.backend.modules.learning.progress.entity.XpTransaction;
import com.sep490.backend.modules.learning.progress.repository.XpRuleRepository;
import com.sep490.backend.modules.learning.progress.repository.XpTransactionRepository;
import com.sep490.backend.modules.learning.progress.port.VocabularyProgressReader;


import com.sep490.backend.common.exception.AppException;
import com.sep490.backend.common.exception.ErrorCode;
import com.sep490.backend.common.notification.NotificationEventCode;
import com.sep490.backend.common.notification.NotificationMessage;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.common.notification.NotificationType;
import com.sep490.backend.modules.auth.dto.request.OnboardingRequest;
import com.sep490.backend.modules.auth.dto.request.UserSettingsRequest;
import com.sep490.backend.modules.auth.dto.response.UserProgressResponse;
import com.sep490.backend.modules.auth.dto.response.UserResponse;
import com.sep490.backend.modules.auth.entity.User;
import com.sep490.backend.modules.auth.repository.UserRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Nghiệp vụ tiến độ người dùng: khảo sát ban đầu, cài đặt, XP, cấp độ, chuỗi ngày.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserProgressService {

    private final UserRepository userRepository;
    private final XpTransactionRepository xpTransactionRepository;
    private final XpRuleRepository xpRuleRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final VocabularyProgressReader vocabularyProgressReader;
    private final NotificationPort notifications;
    private final AchievementService achievementService;
    private final LearningCalendar calendar;

    /** Lưu kết quả khảo sát ban đầu. */
    @Transactional
    public UserResponse completeOnboarding(OnboardingRequest request) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findActiveByUsernameWithRoles(username)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        // A retried onboarding request must not downgrade a level subsequently confirmed
        // by placement or learning-path advancement, or award onboarding XP twice.
        if (Boolean.TRUE.equals(user.getOnboardingCompleted())) {
            return mapToUserResponse(user);
        }

        user.setNativeLanguage(request.getNativeLanguage());
        user.setLearningGoal(request.getLearningGoal());
        user.setTargetLevel(request.getTargetLevel());
        if (request.getDailyLearningGoalMinutes() != null) {
            user.setDailyLearningGoalMinutes(request.getDailyLearningGoalMinutes());
        }
        if (request.getCountry() != null) {
            user.setCountry(request.getCountry());
        }
        user.setOnboardingCompleted(true);
        userRepository.save(user);

        // Award initial onboarding XP
        awardXp(user, "DAILY_LOGIN", 50, "Hoàn thành Onboarding khởi đầu", "ONBOARDING");

        notifications.sendOnce(
                user.getId(),
                NotificationMessage.standard(
                        "Hoàn thành thiết lập mục tiêu! 🎯",
                        "Bạn đã hoàn tất bước khởi đầu. Chúc bạn có một hành trình học tiếng Việt thật hiệu quả cùng Hola Vietnamese!",
                        NotificationType.WELCOME,
                        "/learning-path").withEnglish(
                        "Goal setup complete! 🎯",
                        "You finished the getting-started steps. Enjoy your Vietnamese learning journey with Hola Vietnamese!")
                        .withEvent(NotificationEventCode.ONBOARDING_COMPLETED),
                "ONBOARDING_COMPLETED:" + user.getId());

        return mapToUserResponse(user);
    }

    /** Cập nhật cài đặt. */
    @Transactional
    public UserResponse updateUserSettings(UserSettingsRequest request) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findActiveByUsernameWithRoles(username)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        if (request.getAudioSpeed() != null) user.setAudioSpeed(request.getAudioSpeed());
        if (request.getPronunciationHintsEnabled() != null) user.setPronunciationHintsEnabled(request.getPronunciationHintsEnabled());
        if (request.getAutoTranslateEnabled() != null) user.setAutoTranslateEnabled(request.getAutoTranslateEnabled());
        if (request.getNotificationsEnabled() != null) user.setNotificationsEnabled(request.getNotificationsEnabled());
        if (request.getLearningEmailEnabled() != null) user.setLearningEmailEnabled(request.getLearningEmailEnabled());
        if (request.getLearningReminderEmailEnabled() != null) user.setLearningReminderEmailEnabled(request.getLearningReminderEmailEnabled());
        if (request.getVocabularyReminderEmailEnabled() != null) user.setVocabularyReminderEmailEnabled(request.getVocabularyReminderEmailEnabled());
        if (request.getAchievementEmailEnabled() != null) user.setAchievementEmailEnabled(request.getAchievementEmailEnabled());
        if (request.getWeeklyReportEmailEnabled() != null) user.setWeeklyReportEmailEnabled(request.getWeeklyReportEmailEnabled());
        if (request.getSystemEmailEnabled() != null) user.setSystemEmailEnabled(request.getSystemEmailEnabled());
        String role = com.sep490.backend.modules.auth.entity.AccountRole.normalizeStored(user.getRole());
        if (request.getContentReviewEmailEnabled() != null
                && (com.sep490.backend.modules.auth.entity.AccountRole.ADMIN.name().equals(role)
                || com.sep490.backend.modules.auth.entity.AccountRole.CONTENT_CREATOR.name().equals(role))) {
            user.setContentReviewEmailEnabled(request.getContentReviewEmailEnabled());
        }
        if (request.getDailyLearningGoalMinutes() != null) user.setDailyLearningGoalMinutes(request.getDailyLearningGoalMinutes());

        userRepository.save(user);
        return mapToUserResponse(user);
    }

    /** Tiến độ của tôi. */
    @Transactional(readOnly = true)
    public UserProgressResponse getUserProgress() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findActiveByUsernameWithRoles(username)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        return buildUserProgressResponse(user);
    }

    /** Dựng dữ liệu tiến độ. */
    public UserProgressResponse buildUserProgressResponse(User user) {
        List<XpTransaction> transactions = xpTransactionRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        List<UserProgressResponse.XpHistoryItem> recentItems = transactions.stream()
                .limit(10)
                .map(t -> UserProgressResponse.XpHistoryItem.builder()
                        .id(t.getId())
                        .amount(t.getAmount())
                        .eventType(t.getEventType())
                        .description(t.getDescription())
                        .createdAt(t.getCreatedAt() != null ? t.getCreatedAt().toString() : "")
                        .build())
                .collect(Collectors.toList());

        boolean checkedInToday = user.getLastActivityDate() != null && calendar.today().equals(user.getLastActivityDate());
        int totalXp = user.getTotalXp() != null ? user.getTotalXp() : 0;
        UserLevelCalculator.LevelInfo levelInfo = UserLevelCalculator.calculate(totalXp);

        int goalMinutes = user.getDailyLearningGoalMinutes() != null ? user.getDailyLearningGoalMinutes() : 15;
        int dailyGoalXp = goalMinutes <= 5 ? 10 : (goalMinutes <= 15 ? 30 : 50);
        LocalDateTime startOfDay = calendar.startOfToday();
        int earnedToday = xpTransactionRepository.sumAmountByUserIdSince(user.getId(), startOfDay);
        int dailyGoalProgressPercent = dailyGoalXp > 0 ? Math.min(100, (earnedToday * 100) / dailyGoalXp) : 100;
        boolean isDailyGoalCompleted = earnedToday >= dailyGoalXp;

        return UserProgressResponse.builder()
                .streakCount(user.getStreakCount() != null ? user.getStreakCount() : 0)
                .totalXp(totalXp)
                .hearts(user.getHearts() != null ? user.getHearts() : 5)
                .hasCheckedInToday(checkedInToday)
                .dailyGoalMinutes(goalMinutes)
                .lastActivityDate(user.getLastActivityDate())
                .completedLessonsCount(enrollmentRepository.completedLessonsByUser(user.getId()))
                .learnedVocabulariesCount(vocabularyProgressReader.countByUser(user.getId()))
                .recentXpTransactions(recentItems)
                // Level info
                .currentLevel(levelInfo.getCurrentLevel())
                .levelTitle(levelInfo.getLevelTitle())
                .levelTitleEn(levelInfo.getLevelTitleEn())
                .currentLevelMinXp(levelInfo.getCurrentLevelMinXp())
                .nextLevelRequiredXp(levelInfo.getNextLevelRequiredXp())
                .levelProgressPercent(levelInfo.getLevelProgressPercent())
                // Streak Freeze & Daily Goal
                .streakFreezeCount(user.getStreakFreezeCount() != null ? user.getStreakFreezeCount() : 1)
                .streakFreezeUsedDate(user.getStreakFreezeUsedDate())
                .dailyGoalXp(dailyGoalXp)
                .xpEarnedToday(earnedToday)
                .dailyGoalProgressPercent(dailyGoalProgressPercent)
                .isDailyGoalCompleted(isDailyGoalCompleted)
                .build();
    }

    /**
     * Grants XP for an event that must pay out at most once per user, identified by its description
     * (for example one saved word). Repeating the action, such as deleting and re-saving, yields 0.
     */
    @Transactional
    public int awardXpOnce(User user, String eventType, int fallbackAmount, String description) {
        if (xpTransactionRepository.existsByUser_IdAndEventTypeAndDescription(user.getId(), eventType, description)) {
            return 0;
        }
        return awardXp(user, eventType, fallbackAmount, description);
    }

    /** @return the XP actually granted (0 when the rule is disabled or the daily cap is reached). */
    @Transactional
    public int awardXp(User user, String eventType, int fallbackAmount, String description) {
        return awardXp(user, eventType, fallbackAmount, description, null);
    }

    /**
     * Awards XP at most once per event. eventId identifies the event within its type, for example the
     * session that was completed; null means the event has no identity and is always rewarded.
     *
     * @return the XP actually granted (0 when already rewarded, the rule is disabled or the daily cap is reached).
     */
    @Transactional
    public int awardXp(User user, String eventType, int fallbackAmount, String description, String eventId) {
        String eventKey = eventId == null || eventId.isBlank() ? null : eventType + ":" + eventId;
        if (eventKey != null && xpTransactionRepository.existsByUserIdAndEventKey(user.getId(), eventKey)) {
            return 0; // This event was already rewarded
        }
        int rewardAmount = fallbackAmount;
        XpRule rule = xpRuleRepository.findByEventType(eventType).orElse(null);
        if (rule != null) {
            if (!Boolean.TRUE.equals(rule.getIsActive())) {
                return 0; // Rule is disabled by admin
            }
            rewardAmount = rule.getXpReward() != null ? rule.getXpReward() : fallbackAmount;
            if (rule.getDailyCap() != null && rule.getDailyCap() > 0) {
                LocalDateTime startOfDay = calendar.startOfToday();
                int earnedToday = xpTransactionRepository.sumAmountByUserIdAndEventTypeSince(user.getId(), eventType, startOfDay);
                if (earnedToday >= rule.getDailyCap()) {
                    return 0; // Daily cap reached
                }
                rewardAmount = Math.min(rewardAmount, rule.getDailyCap() - earnedToday);
            }
        }

        if (rewardAmount <= 0) return 0;

        XpTransaction transaction = new XpTransaction();
        transaction.setUser(user);
        transaction.setAmount(rewardAmount);
        transaction.setEventType(eventType);
        transaction.setDescription(description);
        transaction.setEventKey(eventKey);
        xpTransactionRepository.save(transaction);

        user.setTotalXp((user.getTotalXp() != null ? user.getTotalXp() : 0) + rewardAmount);

        // Update daily streak with Streak Freeze check
        LocalDate today = calendar.today();
        int oldStreak = user.getStreakCount() != null ? user.getStreakCount() : 0;
        int newStreak = oldStreak;
        if (user.getLastActivityDate() == null) {
            newStreak = 1;
            user.setStreakCount(1);
            user.setLastActivityDate(today);
        } else if (user.getLastActivityDate().equals(today.minusDays(1))) {
            newStreak = oldStreak + 1;
            user.setStreakCount(newStreak);
            user.setLastActivityDate(today);
        } else if (!user.getLastActivityDate().equals(today)) {
            // Check streak freeze rescue if missed exactly 1 day (today.minusDays(2))
            int freezes = user.getStreakFreezeCount() != null ? user.getStreakFreezeCount() : 0;
            if (user.getLastActivityDate().equals(today.minusDays(2)) && freezes > 0) {
                user.setStreakFreezeCount(freezes - 1);
                user.setStreakFreezeUsedDate(today.minusDays(1));
                newStreak = oldStreak + 1;
                user.setStreakCount(newStreak);
                user.setLastActivityDate(today);

                notifications.sendOnce(
                        user.getId(),
                        NotificationMessage.standard(
                                "Đã kích hoạt Đóng Băng Chuỗi! ❄️",
                                "Bảo bối Đóng Băng Chuỗi đã tự động kích hoạt để bảo vệ chuỗi " + newStreak + " ngày của bạn hôm qua!",
                                NotificationType.STREAK,
                                "/profile").withEnglish(
                                "Streak Freeze activated! ❄️",
                                "Your Streak Freeze kicked in automatically to protect your " + newStreak + "-day streak yesterday!")
                                .withEvent(NotificationEventCode.STREAK_FREEZE_USED),
                        "STREAK_FREEZE_USED:" + user.getId() + ":" + today);
            } else {
                newStreak = 1;
                user.setStreakCount(1);
                user.setLastActivityDate(today);
            }
        }

        // oldStreak also counts: it may be a best streak that was never recorded.
        int bestStreak = user.getLongestStreak() != null ? user.getLongestStreak() : 0;
        user.setLongestStreak(Math.max(bestStreak, Math.max(oldStreak, newStreak)));
        userRepository.save(user);

        // Check daily goal notification if completed
        int goalMinutes = user.getDailyLearningGoalMinutes() != null ? user.getDailyLearningGoalMinutes() : 15;
        int dailyGoalXp = goalMinutes <= 5 ? 10 : (goalMinutes <= 15 ? 30 : 50);
        LocalDateTime startOfDay = calendar.startOfToday();
        int earnedToday = xpTransactionRepository.sumAmountByUserIdSince(user.getId(), startOfDay);
        if (earnedToday >= dailyGoalXp) {
            notifications.sendOnce(
                    user.getId(),
                    NotificationMessage.standard(
                            "Hoàn thành mục tiêu học hôm nay! 🎯",
                            "Xuất sắc! Bạn đã đạt " + earnedToday + "/" + dailyGoalXp + " XP mục tiêu hôm nay. Hãy tiếp tục giữ vững phong độ nhé!",
                            NotificationType.ACHIEVEMENT,
                            "/learning-path").withEnglish(
                            "Today's learning goal complete! 🎯",
                            "Excellent! You earned " + earnedToday + "/" + dailyGoalXp + " XP of today's goal. Keep up the great work!")
                            .withEvent(NotificationEventCode.DAILY_XP_GOAL_COMPLETED),
                    "DAILY_GOAL_COMPLETED:" + user.getId() + ":" + today);
        }

        // Trigger notifications and badge checks on streak advancement
        if (newStreak > oldStreak) {
            checkStreakNotifications(user, newStreak);
            achievementService.checkAndAwardBadges(user, "STREAK_DAYS", newStreak);
        }
        achievementService.checkAndAwardBadges(user, "TOTAL_XP", user.getTotalXp());
        return rewardAmount;
    }

    /** Dùng vật phẩm giữ chuỗi ngày. */
    @Transactional
    public UserProgressResponse equipStreakFreeze() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findActiveByUsernameWithRoles(username)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        int currentFreezes = user.getStreakFreezeCount() != null ? user.getStreakFreezeCount() : 0;
        if (currentFreezes >= 2) {
            throw new AppException(ErrorCode.STREAK_FREEZE_MAX_REACHED);
        }

        int currentXp = user.getTotalXp() != null ? user.getTotalXp() : 0;
        int cost = 100;
        if (currentXp < cost) {
            throw new AppException(ErrorCode.INSUFFICIENT_XP);
        }

        user.setTotalXp(currentXp - cost);
        user.setStreakFreezeCount(currentFreezes + 1);
        userRepository.save(user);

        XpTransaction tx = new XpTransaction();
        tx.setUser(user);
        tx.setAmount(-cost);
        tx.setEventType("STREAK_FREEZE_PURCHASE");
        tx.setDescription("Trang bị 1 Đóng Băng Chuỗi (-100 XP)");
        xpTransactionRepository.save(tx);

        notifications.sendOnce(
                user.getId(),
                NotificationMessage.standard(
                        "Đã trang bị Đóng Băng Chuỗi! ❄️",
                        "Bạn đã trang bị thành công 1 Đóng Băng Chuỗi bảo vệ streak. Hãy an tâm học tập!",
                        NotificationType.STREAK,
                        "/profile").withEnglish(
                        "Streak Freeze equipped! ❄️",
                        "You equipped 1 Streak Freeze to protect your streak. Learn with peace of mind!")
                        .withEvent(NotificationEventCode.STREAK_FREEZE_EQUIPPED),
                "STREAK_FREEZE_EQUIPPED:" + user.getId() + ":" + System.currentTimeMillis());

        return buildUserProgressResponse(user);
    }

    private void checkStreakNotifications(User user, int streak) {
        if (streak == 1) {
            String eventKey = "STREAK:" + user.getId() + ":1:" + calendar.today();
            notifications.sendOnce(
                    user.getId(),
                    NotificationMessage.standard(
                            "Khởi động chuỗi học tập! 🔥",
                            "Bạn đã bắt đầu chuỗi ngày học tập hôm nay. Hãy quay lại vào ngày mai để tiếp tục giữ lửa nhé!",
                            NotificationType.STREAK,
                            "/profile").withEnglish(
                            "Learning streak started! 🔥",
                            "You started your learning streak today. Come back tomorrow to keep it going!")
                            .withEvent(NotificationEventCode.STREAK_STARTED),
                    eventKey);
        } else if (streak == 3 || streak == 7 || streak == 14 || streak == 30 || streak == 50 || streak == 100 || (streak > 30 && streak % 30 == 0)) {
            String eventKey = "STREAK:" + user.getId() + ":" + streak;
            notifications.sendOnce(
                    user.getId(),
                    NotificationMessage.standard(
                            "Đạt chuỗi " + streak + " ngày học liên tục! 🔥",
                            "Xuất sắc! Bạn đã duy trì chuỗi học tập " + streak + " ngày liên tiếp. Tiếp tục phát huy nhé!",
                            NotificationType.STREAK,
                            "/profile").withEnglish(
                            streak + "-day learning streak! 🔥",
                            "Excellent! You kept your learning streak for " + streak + " days in a row. Keep it up!")
                            .withEvent(NotificationEventCode.STREAK_MILESTONE),
                    eventKey);
        }
    }

    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .avatarUrl(user.getAvatarUrl())
                .country(user.getCountry())
                .nativeLanguage(user.getNativeLanguage())
                .learningGoal(user.getLearningGoal())
                .targetLevel(user.getTargetLevel())
                .dailyLearningGoalMinutes(user.getDailyLearningGoalMinutes())
                .audioSpeed(user.getAudioSpeed())
                .pronunciationHintsEnabled(user.getPronunciationHintsEnabled())
                .autoTranslateEnabled(user.getAutoTranslateEnabled())
                .notificationsEnabled(user.getNotificationsEnabled())
                .learningEmailEnabled(Boolean.TRUE.equals(user.getLearningEmailEnabled()))
                .learningReminderEmailEnabled(Boolean.TRUE.equals(user.getLearningReminderEmailEnabled()))
                .vocabularyReminderEmailEnabled(Boolean.TRUE.equals(user.getVocabularyReminderEmailEnabled()))
                .achievementEmailEnabled(Boolean.TRUE.equals(user.getAchievementEmailEnabled()))
                .weeklyReportEmailEnabled(Boolean.TRUE.equals(user.getWeeklyReportEmailEnabled()))
                .systemEmailEnabled(Boolean.TRUE.equals(user.getSystemEmailEnabled()))
                .contentReviewEmailEnabled(Boolean.TRUE.equals(user.getContentReviewEmailEnabled()))
                .securityEmailEnabled(Boolean.TRUE)
                .onboardingCompleted(user.getOnboardingCompleted())
                .emailVerified(user.getEmailVerified())
                .streakCount(user.getStreakCount())
                .totalXp(user.getTotalXp())
                .hearts(user.getHearts() != null ? user.getHearts() : 5)
                .status(user.getStatus())
                .role(com.sep490.backend.modules.auth.entity.AccountRole.normalizeStored(user.getRole()))
                .build();
    }
}
