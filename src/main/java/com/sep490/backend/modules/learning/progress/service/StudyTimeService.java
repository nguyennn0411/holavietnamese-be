/**
 * Ghi nhận thời gian học của người dùng.
 */
package com.sep490.backend.modules.learning.progress.service;

import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.sql.Date;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Real study time. The web app sends the seconds a learner was actively studying (page visible,
 * not idle) every few seconds; rows are kept per learner, day and source in study_time_daily.
 */
@Service
@RequiredArgsConstructor
public class StudyTimeService {

  /** The most one report may add: the app reports about every 30 seconds. */
  static final int MAX_SECONDS_PER_REPORT = 120;
  /** Allowed drift between two reports, on top of the wall-clock time since the last one. */
  static final int CLOCK_SLACK_SECONDS = 10;
  static final Set<String> SOURCES = Set.of(
      "lesson", "quiz", "course", "learning_path", "vocabulary", "pronunciation", "speaking",
      "ai", "roleplay", "culture", "explore", "dictionary", "other");
  private static final String[] DAY_LABELS = {"T2", "T3", "T4", "T5", "T6", "T7", "CN"};

  private final ContentStore db;
  private final LearningCalendar calendar;

  /** Chuẩn hóa nguồn thời gian học. */
  public static String source(String raw) {
    String value = raw == null ? "" : raw.trim().toLowerCase();
    return SOURCES.contains(value) ? value : "other";
  }

  /**
   * Adds study seconds for today. A report can never add more than the time that really passed
   * since the previous report for the same source, so repeated or replayed calls do not inflate it.
   */
  @Transactional
  public Map<String, Object> record(long user, String rawSource, int seconds) {
    int add = Math.max(0, Math.min(seconds, MAX_SECONDS_PER_REPORT));
    if (add > 0) {
      // MySQL evaluates the assignments left to right: `seconds` still sees the old updated_at.
      db.update("INSERT INTO study_time_daily(user_id,activity_date,source,seconds,updated_at)"
          + " VALUES(?,?,?,?,CURRENT_TIMESTAMP) ON DUPLICATE KEY UPDATE"
          + " seconds=LEAST(86400, seconds + LEAST(VALUES(seconds),"
          + " GREATEST(0, TIMESTAMPDIFF(SECOND, updated_at, CURRENT_TIMESTAMP)) + ?)),"
          + " updated_at=CURRENT_TIMESTAMP",
          user, Date.valueOf(calendar.today()), source(rawSource), add, CLOCK_SLACK_SECONDS);
    }
    Map<String, Object> result = new LinkedHashMap<>();
    result.put("todayMinutes", minutes(secondsOn(user, calendar.today())));
    return result;
  }

  /** Total, today and the current week (Monday to Sunday), in whole minutes. */
  @Transactional(readOnly = true)
  public Map<String, Object> summary(long user) {
    LocalDate today = calendar.today();
    LocalDate monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    long total = number(db.one(
        "SELECT COALESCE(SUM(seconds),0) AS total FROM study_time_daily WHERE user_id=?", user).get("total"));

    Map<LocalDate, Long> byDay = new HashMap<>();
    for (var row : db.rows("SELECT activity_date AS day, SUM(seconds) AS seconds FROM study_time_daily"
        + " WHERE user_id=? AND activity_date BETWEEN ? AND ? GROUP BY activity_date",
        user, Date.valueOf(monday), Date.valueOf(monday.plusDays(6)))) {
      byDay.put(date(row.get("day")), number(row.get("seconds")));
    }

    List<Map<String, Object>> week = new ArrayList<>();
    for (int i = 0; i < 7; i++) {
      LocalDate day = monday.plusDays(i);
      Map<String, Object> entry = new LinkedHashMap<>();
      entry.put("day", DAY_LABELS[i]);
      entry.put("date", day.toString());
      entry.put("minutes", minutes(byDay.getOrDefault(day, 0L)));
      week.add(entry);
    }

    Map<String, Object> result = new LinkedHashMap<>();
    result.put("totalTimeMinutes", minutes(total));
    result.put("todayMinutes", minutes(byDay.getOrDefault(today, 0L)));
    result.put("weeklyActivity", week);
    return result;
  }

  private long secondsOn(long user, LocalDate day) {
    return number(db.one("SELECT COALESCE(SUM(seconds),0) AS total FROM study_time_daily"
        + " WHERE user_id=? AND activity_date=?", user, Date.valueOf(day)).get("total"));
  }

  static int minutes(long seconds) {
    return (int) (seconds / 60);
  }

  private static long number(Object value) {
    return value instanceof Number n ? n.longValue() : 0L;
  }

  private static LocalDate date(Object value) {
    if (value instanceof Date d) return d.toLocalDate();
    if (value instanceof LocalDate d) return d;
    return LocalDate.parse(String.valueOf(value).substring(0, 10));
  }
}
