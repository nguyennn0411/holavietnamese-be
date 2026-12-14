/**
 * Trạng thái email trong hàng đợi.
 */
package com.sep490.backend.modules.auth.entity;

/** Lifecycle status for transactional email outbox records. */
public enum EmailOutboxStatus {
    PENDING,
    PROCESSING,
    SENT,
    FAILED_PERMANENT,
    CANCELLED
}
