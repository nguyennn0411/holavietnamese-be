/**
 * Tác vụ định kỳ: gửi email trong hàng đợi và dọn bản ghi cũ.
 */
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

    /** Định kỳ lấy và gửi email. */
    @Scheduled(fixedDelayString = "${app.notification.email-outbox-poll-delay-ms:10000}")
    public void pollAndDispatch() {
        outboxService.processPendingBatch();
    }

    /** Định kỳ dọn bản ghi. */
    @Scheduled(
            cron = "${app.notification.email-outbox-cleanup-cron:0 30 3 * * *}",
            zone = "${app.notification.learning-reminder-zone:Asia/Ho_Chi_Minh}")
    public void cleanupExpiredLogs() {
        outboxService.cleanupExpiredTerminalRows();
    }
}
