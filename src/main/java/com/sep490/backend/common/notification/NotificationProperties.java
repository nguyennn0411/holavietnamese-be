package com.sep490.backend.common.notification;

import java.time.Duration;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Cấu hình thông báo (thời gian giữ, nhịp heartbeat SSE…).
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.notification")
public class NotificationProperties {

    private boolean enabled = true;
    private boolean realtimeEnabled = true;
    private boolean testEndpointEnabled = false;
    private int maxPageSize = 100;
    private int maxConnectionsPerUser = 5;
    private Duration streamTimeout = Duration.ofMinutes(30);
    private int retentionDays = 90;
    private int cleanupBatchSize = 500;
    private int learningEventBatchSize = 50;
    private boolean emailEnabled = true;
    private boolean learningReminderEnabled = true;
    private String learningReminderCron = "0 0 19 * * *";
    private String learningReminderZone = "Asia/Ho_Chi_Minh";
    private int learningReminderInactiveHours = 24;
    private int learningReminderBatchSize = 200;
    private boolean vocabularyReminderEnabled = true;
    private String vocabularyReminderCron = "0 0 18 * * *";
    private String vocabularyReminderZone = "Asia/Ho_Chi_Minh";
    private int vocabularyReminderMinDueWords = 1;
    private int vocabularyReminderBatchSize = 200;
    private boolean emailOutboxEnabled = true;
    private long emailOutboxPollDelayMs = 10_000L;
    private int emailOutboxBatchSize = 20;
    private int emailOutboxMaxAttempts = 4;
    private int emailOutboxLockSeconds = 120;
    private int emailOutboxRetentionDays = 30;
    private String emailOutboxCleanupCron = "0 30 3 * * *";
    private boolean weeklyReportEnabled = false;
    private String weeklyReportCron = "0 0 8 * * MON";
    private String weeklyReportZone = "Asia/Ho_Chi_Minh";
    private int weeklyReportBatchSize = 200;
}
