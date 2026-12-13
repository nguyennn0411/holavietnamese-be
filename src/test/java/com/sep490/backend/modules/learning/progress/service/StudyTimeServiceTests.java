package com.sep490.backend.modules.learning.progress.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class StudyTimeServiceTests {

  private final ContentStore db = mock(ContentStore.class);
  private final StudyTimeService service = new StudyTimeService(db,
      new LearningCalendar(java.time.Clock.systemUTC(), new com.sep490.backend.common.notification.NotificationProperties()));

  @Test
  void unknownSourcesAreStoredAsOther() {
    assertThat(StudyTimeService.source(" Lesson ")).isEqualTo("lesson");
    assertThat(StudyTimeService.source("hack'; DROP")).isEqualTo("other");
    assertThat(StudyTimeService.source(null)).isEqualTo("other");
  }

  @Test
  void oneReportAddsAtMostTwoMinutesAndNeverMoreThanTheTimeThatPassed() {
    when(db.one(anyString(), any(), any())).thenReturn(Map.of("total", new BigDecimal("150")));

    var result = service.record(7L, "quiz", 5000);

    verify(db).update(contains("TIMESTAMPDIFF(SECOND, updated_at, CURRENT_TIMESTAMP)"),
        eq(7L), any(Date.class), eq("quiz"), eq(StudyTimeService.MAX_SECONDS_PER_REPORT),
        eq(StudyTimeService.CLOCK_SLACK_SECONDS));
    assertThat(result).containsEntry("todayMinutes", 2);
  }

  @Test
  void zeroOrNegativeReportsWriteNothing() {
    when(db.one(anyString(), any(), any())).thenReturn(Map.of("total", 0L));

    service.record(7L, "lesson", -30);

    verify(db, never()).update(anyString(), any(Object[].class));
  }

  @Test
  void summaryReturnsRealMinutesForTheWholeWeekAndToday() {
    LocalDate today = LocalDate.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh"));
    LocalDate monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    when(db.one(contains("SUM(seconds),0) AS total"), eq(7L)))
        .thenReturn(Map.of("total", new BigDecimal("3725")));
    when(db.rows(contains("GROUP BY activity_date"), eq(7L), any(), any())).thenReturn(List.of(
        Map.of("day", Date.valueOf(today), "seconds", new BigDecimal("610"))));

    var result = service.summary(7L);

    assertThat(result).containsEntry("totalTimeMinutes", 62).containsEntry("todayMinutes", 10);
    @SuppressWarnings("unchecked")
    var week = (List<Map<String, Object>>) result.get("weeklyActivity");
    assertThat(week).hasSize(7);
    assertThat(week.getFirst()).containsEntry("day", "T2").containsEntry("date", monday.toString());
    int todayIndex = today.getDayOfWeek().getValue() - 1;
    assertThat(week.get(todayIndex)).containsEntry("minutes", 10);
    assertThat(week.stream().mapToInt(d -> (int) d.get("minutes")).sum()).isEqualTo(10);
  }
}
