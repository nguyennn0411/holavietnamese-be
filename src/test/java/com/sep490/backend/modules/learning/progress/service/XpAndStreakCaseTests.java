package com.sep490.backend.modules.learning.progress.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.sep490.backend.modules.auth.dto.request.UserSettingsRequest;
import com.sep490.backend.modules.auth.entity.User;
import com.sep490.backend.modules.auth.repository.UserRepository;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.modules.learning.course.repository.EnrollmentRepository;
import com.sep490.backend.modules.learning.progress.model.LearningProgress;
import com.sep490.backend.modules.learning.progress.port.VocabularyProgressReader;
import com.sep490.backend.modules.learning.progress.repository.XpRuleRepository;
import com.sep490.backend.modules.learning.progress.repository.XpTransactionRepository;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.TimeZone;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

/** Database-free Learning Progress cases of Report 5.1; display names start with the case ID. */
class XpAndStreakCaseTests {
  private static final ZoneId LEARNING_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
  private UserRepository users;
  private XpTransactionRepository transactions;
  private UserProgressService service;
  private User learner;

  @BeforeEach
  void setUp() {
    users = mock(UserRepository.class);
    transactions = mock(XpTransactionRepository.class);
    var rules = mock(XpRuleRepository.class);
    when(rules.findByEventType(any())).thenReturn(Optional.empty());
    service = new UserProgressService(users, transactions, rules, mock(EnrollmentRepository.class),
        mock(VocabularyProgressReader.class), mock(NotificationPort.class), mock(AchievementService.class),
        new LearningCalendar(java.time.Clock.systemUTC(), new com.sep490.backend.common.notification.NotificationProperties()));
    learner = new User();
    learner.setId(3L);
    learner.setTotalXp(30);
    learner.setStreakCount(0);
    learner.setStreakFreezeCount(0);
  }

  @Test
  @DisplayName("UTC-LRN-051 progress never exceeds 100 percent")
  void progressNeverExceedsOneHundred() {
    assertThat(new LearningProgress(4, 5).percentage()).isLessThanOrEqualTo(100);
  }

  @Test
  @DisplayName("UTC-LRN-055 zero reward changes nothing")
  void zeroRewardChangesNothing() {
    award(0);
    assertThat(learner.getTotalXp()).isEqualTo(30);
    verify(transactions, never()).save(any());
  }

  @Test
  @DisplayName("UTC-LRN-056 negative reward does not deduct XP")
  void negativeRewardDoesNotDeduct() {
    award(-10);
    assertThat(learner.getTotalXp()).isEqualTo(30);
    verify(transactions, never()).save(any());
  }

  @Test
  @DisplayName("UTC-LRN-059 first study day starts the streak")
  void firstStudyDayStartsStreak() {
    award(10);
    assertStreak(1);
  }

  @Test
  @DisplayName("UTC-LRN-060 consecutive day extends the streak")
  void consecutiveDayExtendsStreak() {
    studied(3, 1);
    award(10);
    assertStreak(4);
  }

  @Test
  @DisplayName("UTC-LRN-061 second event of the day keeps the streak")
  void secondEventKeepsStreak() {
    studied(3, 0);
    award(10);
    assertStreak(3);
  }

  @Test
  @DisplayName("UTC-LRN-062 missed day without a freeze resets the streak")
  void missedDayResetsStreak() {
    studied(3, 2);
    award(10);
    assertStreak(1);
  }

  @Test
  @DisplayName("UTC-LRN-063 study date uses the learner time zone")
  void studyDateUsesLearnerZone() {
    ZoneId learnerZone = ZoneId.of("Asia/Bangkok");
    TimeZone original = TimeZone.getDefault();
    try {
      // At any instant at least one of these server zones is on a different date than Bangkok.
      String serverZone = List.of("Etc/GMT+12", "Pacific/Kiritimati").stream()
          .filter(zone -> !LocalDate.now(ZoneId.of(zone)).equals(LocalDate.now(learnerZone)))
          .findFirst().orElseThrow();
      TimeZone.setDefault(TimeZone.getTimeZone(serverZone));
      award(10);
      assertThat(learner.getLastActivityDate()).isEqualTo(LocalDate.now(learnerZone));
    } finally {
      TimeZone.setDefault(original);
    }
  }

  @Test
  @DisplayName("UTC-LRN-066 changing settings does not advance the streak")
  void settingsDoNotAdvanceStreak() {
    studied(3, 1);
    when(users.findActiveByUsernameWithRoles("learner")).thenReturn(Optional.of(learner));
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken("learner", null, List.of()));
    try {
      service.updateUserSettings(new UserSettingsRequest());
    } finally {
      SecurityContextHolder.clearContext();
    }
    assertThat(learner.getStreakCount()).isEqualTo(3);
    assertThat(learner.getLastActivityDate()).isEqualTo(LocalDate.now(LEARNING_ZONE).minusDays(1));
    verifyNoInteractions(transactions);
  }

  private void award(int amount) {
    service.awardXp(learner, "EVENT", amount, "case");
  }

  private void studied(int streak, int daysAgo) {
    learner.setStreakCount(streak);
    learner.setLastActivityDate(LocalDate.now(LEARNING_ZONE).minusDays(daysAgo));
  }

  private void assertStreak(int expected) {
    assertThat(learner.getStreakCount()).isEqualTo(expected);
    assertThat(learner.getLastActivityDate()).isEqualTo(LocalDate.now(LEARNING_ZONE));
  }
}
