/**
 * Lịch học: xác định "hôm nay" theo múi giờ Việt Nam.
 */
package com.sep490.backend.modules.learning.progress.service;

import com.sep490.backend.common.notification.NotificationProperties;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * The learning day (streak, check-in, daily goal, study time) follows the configured learning time
 * zone, the same one as the daily reminder, and not the zone of the server.
 */
@Component
@RequiredArgsConstructor
public class LearningCalendar {
    private final Clock clock;
    private final NotificationProperties properties;

    /** Ngày hôm nay. */
    public LocalDate today() {
        return LocalDate.ofInstant(clock.instant(), zone());
    }

    /** Start of the learning day as server-local time, to compare with created_at columns. */
    public LocalDateTime startOfToday() {
        return LocalDateTime.ofInstant(today().atStartOfDay(zone()).toInstant(), ZoneId.systemDefault());
    }

    private ZoneId zone() {
        return ZoneId.of(properties.getLearningReminderZone());
    }
}
