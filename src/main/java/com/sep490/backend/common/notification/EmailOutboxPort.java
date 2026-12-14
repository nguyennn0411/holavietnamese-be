/**
 * Cổng đưa email vào hàng đợi gửi (outbox).
 */
package com.sep490.backend.common.notification;

/**
 * Enqueues notification and report emails into the durable transactional outbox.
 */
public interface EmailOutboxPort {

    boolean enqueue(
            Long userId,
            String recipientEmail,
            String recipientName,
            NotificationMessage message,
            String idempotencyKey);

    boolean existsByIdempotencyKey(String idempotencyKey);
}
