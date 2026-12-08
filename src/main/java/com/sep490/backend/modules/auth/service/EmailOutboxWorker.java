package com.sep490.backend.modules.auth.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Background scheduler polling the transactional email outbox and pruning aged logs.
 */
@Component
@RequiredArgsConstructor
public class EmailOutboxWorker {

    private final EmailOutboxService outboxService;

    @Scheduled(fixedDelayString = "${app.notification.email-outbox-poll-delay-ms:10000}")
    public void pollAndDispatch() {
        outboxService.processPendingBatch();
    }

    @Scheduled(
            cron = "${app.notification.email-outbox-cleanup-cron:0 30 3 * * *}",
            zone = "${app.notification.learning-reminder-zone:Asia/Ho_Chi_Minh}")
    public void cleanupExpiredLogs() {
        outboxService.cleanupExpiredTerminalRows();
    }
}
