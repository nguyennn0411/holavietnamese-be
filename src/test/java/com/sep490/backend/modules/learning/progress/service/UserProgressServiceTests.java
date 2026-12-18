package com.sep490.backend.modules.learning.progress.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.modules.auth.dto.request.UserSettingsRequest;
import com.sep490.backend.modules.auth.entity.User;
import com.sep490.backend.modules.auth.repository.UserRepository;
import com.sep490.backend.modules.learning.course.repository.EnrollmentRepository;
import com.sep490.backend.modules.learning.progress.repository.XpRuleRepository;
import com.sep490.backend.modules.learning.progress.repository.XpTransactionRepository;
import com.sep490.backend.modules.learning.progress.entity.XpRule;
import com.sep490.backend.modules.learning.progress.entity.XpTransaction;
import com.sep490.backend.modules.learning.progress.port.VocabularyProgressReader;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Kiểm thử XP, chuỗi học và cài đặt tiến độ học viên.
 * Loại kiểm thử: Unit Test với repository/dịch vụ huy hiệu giả lập.
 * Bao gồm quy tắc thưởng, giới hạn ngày, mục tiêu học và tùy chọn email theo vai trò.
 */
class UserProgressServiceTests {
  private UserRepository users;
  private XpTransactionRepository transactions;
  private XpRuleRepository rules;
  private EnrollmentRepository enrollments;
  private VocabularyProgressReader vocabulary;
  private NotificationPort notifications;
  private AchievementService achievements;
  private UserProgressService service;

  @BeforeEach
  void setUp() {
    users = mock(UserRepository.class);
    transactions = mock(XpTransactionRepository.class);
    rules = mock(XpRuleRepository.class);
    enrollments = mock(EnrollmentRepository.class);
    vocabulary = mock(VocabularyProgressReader.class);
    notifications = mock(NotificationPort.class);
    achievements = mock(AchievementService.class);
    service = new UserProgressService(
        users, transactions, rules, enrollments, vocabulary, notifications, achievements,
        new LearningCalendar(java.time.Clock.systemUTC(), new com.sep490.backend.common.notification.NotificationProperties()));
  }

  @AfterEach
  void tearDown() {
    SecurityContextHolder.clearContext();
  }

  // Trường hợp: Quy tắc thưởng LESSON_COMPLETED bị tắt.
  // Mong đợi: Không cộng XP, không ghi giao dịch hoặc kiểm tra huy hiệu.
  @Test
  void disabledXpRuleAwardsNothing() {
    XpRule rule = rule(false, 20, 100);
    when(rules.findByEventType("LESSON_COMPLETED")).thenReturn(Optional.of(rule));
    User user = user();

    service.awardXp(user, "LESSON_COMPLETED", 10, "Lesson");

    assertThat(user.getTotalXp()).isEqualTo(0);
    verifyNoInteractions(transactions, users, achievements);
  }

  // Trường hợp: Thưởng một lần cho sự kiện VOCAB_LEARNED đã có giao dịch cùng mô tả.
  // Mong đợi: Trả 0 XP, không cộng hoặc lưu lại.
  @Test
  void onceOnlyAwardSkipsAnAlreadyRewardedEvent() {
    when(transactions.existsByUser_IdAndEventTypeAndDescription(3L, "VOCAB_LEARNED", "Lưu từ vựng: xin chào"))
        .thenReturn(true);
    User user = user();

    int awarded = service.awardXpOnce(user, "VOCAB_LEARNED", 5, "Lưu từ vựng: xin chào");

    assertThat(awarded).isZero();
    assertThat(user.getTotalXp()).isEqualTo(0);
    verify(transactions, never()).save(any());
  }

  // Trường hợp: Thưởng 10 XP nhưng quy tắc chỉ còn 5 XP trong hạn mức 25/ngày.
  // Mong đợi: Chỉ cộng/lưu 5 XP, bắt đầu chuỗi 1 ngày và kiểm tra huy hiệu.
  @Test
  void dailyCapClampsRewardAndStartsStreak() {
    XpRule rule = rule(true, 20, 25);
    when(rules.findByEventType("LESSON_COMPLETED")).thenReturn(Optional.of(rule));
    when(transactions.sumAmountByUserIdAndEventTypeSince(eq(3L), eq("LESSON_COMPLETED"), any()))
        .thenReturn(20);
    when(transactions.sumAmountByUserIdSince(eq(3L), any())).thenReturn(5);
    User user = user();

    service.awardXp(user, "LESSON_COMPLETED", 10, "Lesson");

    assertThat(user.getTotalXp()).isEqualTo(5);
    assertThat(user.getStreakCount()).isEqualTo(1);
    assertThat(user.getLastActivityDate()).isEqualTo(LocalDate.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh")));
    verify(transactions).save(argThat(tx -> tx.getAmount() == 5));
    verify(achievements).checkAndAwardBadges(user, "STREAK_DAYS", 1);
  }

  // Trường hợp: Học viên có 175 XP, xong 4 bài, học 12 từ và vượt mục tiêu 5 phút.
  // Mong đợi: Cấp 2, số bài/từ đúng và tiến độ mục tiêu chặn ở 100%.
  @Test
  void progressResponseUsesDefaultsAndCapsDailyGoalAtOneHundredPercent() {
    User user = user();
    user.setTotalXp(175);
    user.setDailyLearningGoalMinutes(5);
    user.setLastActivityDate(LocalDate.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh")));
    when(transactions.findByUserIdOrderByCreatedAtDesc(3L)).thenReturn(List.of());
    when(transactions.sumAmountByUserIdSince(eq(3L), any(LocalDateTime.class))).thenReturn(50);
    when(enrollments.completedLessonsByUser(3L)).thenReturn(4);
    when(vocabulary.countByUser(3L)).thenReturn(12);

    var result = service.buildUserProgressResponse(user);

    assertThat(result.getCurrentLevel()).isEqualTo(2);
    assertThat(result.getCompletedLessonsCount()).isEqualTo(4);
    assertThat(result.getLearnedVocabulariesCount()).isEqualTo(12);
    assertThat(result.getDailyGoalProgressPercent()).isEqualTo(100);
    assertThat(result.getIsDailyGoalCompleted()).isTrue();
  }

  // Trường hợp: LEARNER đổi nhiều tùy chọn email và cố bật email duyệt nội dung.
  // Mong đợi: Lưu tùy chọn học tập, nhưng quyền email biên tập vẫn false;
  // email bảo mật luôn bật.
  @Test
  void updateUserSettingsPersistsEmailPreferencesAndProtectsEditorialForLearners() {
    User learner = user();
    learner.setUsername("learner1");
    learner.setRole("LEARNER");
    learner.setContentReviewEmailEnabled(false);
    SecurityContextHolder.getContext()
        .setAuthentication(new UsernamePasswordAuthenticationToken("learner1", "n/a", List.of()));
    when(users.findActiveByUsernameWithRoles("learner1")).thenReturn(Optional.of(learner));
    when(users.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

    UserSettingsRequest req = new UserSettingsRequest();
    req.setNotificationsEnabled(false);
    req.setLearningEmailEnabled(false);
    req.setLearningReminderEmailEnabled(false);
    req.setVocabularyReminderEmailEnabled(true);
    req.setAchievementEmailEnabled(false);
    req.setWeeklyReportEmailEnabled(true);
    req.setSystemEmailEnabled(true);
    req.setContentReviewEmailEnabled(true);

    var response = service.updateUserSettings(req);

    assertThat(response.getNotificationsEnabled()).isFalse();
    assertThat(response.getLearningEmailEnabled()).isFalse();
    assertThat(response.getLearningReminderEmailEnabled()).isFalse();
    assertThat(response.getVocabularyReminderEmailEnabled()).isTrue();
    assertThat(response.getAchievementEmailEnabled()).isFalse();
    assertThat(response.getWeeklyReportEmailEnabled()).isTrue();
    assertThat(response.getSystemEmailEnabled()).isTrue();
    assertThat(response.getContentReviewEmailEnabled()).isFalse();
    assertThat(response.getSecurityEmailEnabled()).isTrue();
  }

  // Trường hợp: ADMIN chỉ đổi mục tiêu ngày và bật email duyệt nội dung.
  // Mong đợi: Giữ các tùy chọn email khác, cho bật email biên tập
  // và giữ email bảo mật hoạt động.
  @Test
  void updateUserSettingsPreservesExistingEmailPreferencesOnPartialGoalUpdateAndAllowsAdminEditorial() {
    User admin = user();
    admin.setUsername("admin1");
    admin.setRole("ADMIN");
    admin.setVocabularyReminderEmailEnabled(true);
    admin.setWeeklyReportEmailEnabled(true);
    admin.setContentReviewEmailEnabled(false);
    SecurityContextHolder.getContext()
        .setAuthentication(new UsernamePasswordAuthenticationToken("admin1", "n/a", List.of()));
    when(users.findActiveByUsernameWithRoles("admin1")).thenReturn(Optional.of(admin));
    when(users.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

    UserSettingsRequest partialReq = new UserSettingsRequest();
    partialReq.setDailyLearningGoalMinutes(30);
    partialReq.setContentReviewEmailEnabled(true);

    var response = service.updateUserSettings(partialReq);

    assertThat(response.getDailyLearningGoalMinutes()).isEqualTo(30);
    assertThat(response.getVocabularyReminderEmailEnabled()).isTrue();
    assertThat(response.getWeeklyReportEmailEnabled()).isTrue();
    assertThat(response.getContentReviewEmailEnabled()).isTrue();
    assertThat(response.getSecurityEmailEnabled()).isTrue();
  }

  private static XpRule rule(boolean active, int reward, int cap) {
    XpRule rule = new XpRule();
    rule.setIsActive(active);
    rule.setXpReward(reward);
    rule.setDailyCap(cap);
    return rule;
  }

  private static User user() {
    User user = new User();
    user.setId(3L);
    user.setTotalXp(0);
    user.setStreakCount(0);
    user.setStreakFreezeCount(1);
    user.setDailyLearningGoalMinutes(15);
    return user;
  }
}
