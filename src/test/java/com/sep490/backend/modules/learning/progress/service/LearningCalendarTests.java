package com.sep490.backend.modules.learning.progress.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.sep490.backend.common.notification.NotificationProperties;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

/**
 * Kiểm thử ngày học theo múi giờ Việt Nam.
 * Loại kiểm thử: Unit Test với Clock cố định.
 * Bao gồm chuyển ngày từ UTC và thời điểm bắt đầu ngày học.
 */
class LearningCalendarTests {
  private final LearningCalendar calendar = new LearningCalendar(
      Clock.fixed(Instant.parse("2026-11-23T18:30:00Z"), ZoneOffset.UTC), new NotificationProperties());

  // Trường hợp: UTC đang 18:30 ngày 23/11/2026.
  // Mong đợi: Ngày học tại Việt Nam đã là 24/11/2026.
  @Test
  void eveningInUtcIsAlreadyTheNextLearningDay() {
    assertThat(calendar.today()).isEqualTo(LocalDate.of(2026, 11, 24));
  }

  // Trường hợp: Xác định đầu ngày học 24/11 theo múi giờ Việt Nam.
  // Mong đợi: Mốc UTC tương ứng là 17:00 ngày 23/11.
  @Test
  void learningDayStartsAtMidnightOfTheLearningZone() {
    assertThat(calendar.startOfToday().atZone(ZoneId.systemDefault()).toInstant())
        .isEqualTo(Instant.parse("2026-11-23T17:00:00Z"));
  }
}
