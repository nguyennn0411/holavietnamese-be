-- Separate in-app notification preference from email category preferences.
-- Legacy users with notifications disabled stay opted out of optional email groups.
-- Newly introduced email options default to FALSE so existing users are never auto-subscribed.

ALTER TABLE users
    ADD COLUMN learning_email_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN learning_reminder_email_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN vocabulary_reminder_email_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN achievement_email_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN weekly_report_email_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN system_email_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN content_review_email_enabled BOOLEAN NOT NULL DEFAULT TRUE;

UPDATE users
SET learning_email_enabled = FALSE,
    learning_reminder_email_enabled = FALSE,
    achievement_email_enabled = FALSE,
    content_review_email_enabled = FALSE
WHERE COALESCE(notifications_enabled, TRUE) = FALSE;
