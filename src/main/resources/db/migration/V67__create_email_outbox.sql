-- Transactional outbox for asynchronous notification email dispatch, bounded retries, and delivery logs.
CREATE TABLE IF NOT EXISTS email_outbox (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NULL,
    recipient_email VARCHAR(255) NOT NULL,
    recipient_name VARCHAR(255) NULL,
    event_code VARCHAR(80) NOT NULL,
    email_category VARCHAR(50) NOT NULL,
    notification_type VARCHAR(50) NOT NULL,
    mandatory BOOLEAN NOT NULL DEFAULT FALSE,
    title VARCHAR(255) NULL,
    message TEXT NULL,
    title_en VARCHAR(255) NULL,
    message_en TEXT NULL,
    link_url VARCHAR(500) NULL,
    metadata_json TEXT NULL,
    idempotency_key VARCHAR(200) NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    attempt_count INT NOT NULL DEFAULT 0,
    max_attempts INT NOT NULL DEFAULT 4,
    next_attempt_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    locked_until TIMESTAMP(6) NULL,
    lock_owner VARCHAR(120) NULL,
    last_error VARCHAR(1000) NULL,
    sent_at TIMESTAMP(6) NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_email_outbox_idempotency UNIQUE (idempotency_key),
    CONSTRAINT fk_email_outbox_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_email_outbox_poll ON email_outbox (status, next_attempt_at, id);
CREATE INDEX idx_email_outbox_stale_lock ON email_outbox (status, locked_until);
CREATE INDEX idx_email_outbox_cleanup ON email_outbox (status, updated_at);
CREATE INDEX idx_email_outbox_user ON email_outbox (user_id, created_at);
