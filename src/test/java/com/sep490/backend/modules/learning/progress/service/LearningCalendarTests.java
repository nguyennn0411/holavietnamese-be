package com.sep490.backend.modules.learning.progress.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.sep490.backend.common.notification.NotificationProperties;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class LearningCalendarTests {
  private final LearningCalendar calendar = new LearningCalendar(
      Clock.fixed(Instant.parse("2026-11-23T18:30:00Z"), ZoneOffset.UTC), new NotificationProperties());

  @Test
  void eveningInUtcIsAlreadyTheNextLearningDay() {
    assertThat(calendar.today()).isEqualTo(LocalDate.of(2026, 11, 24));
  }

  @Test
  void learningDayStartsAtMidnightOfTheLearningZone() {
    assertThat(calendar.startOfToday().atZone(ZoneId.systemDefault()).toInstant())
        .isEqualTo(Instant.parse("2026-11-23T17:00:00Z"));
  }
}
