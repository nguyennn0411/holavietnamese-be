-- Notifications keep an English copy so the app and notification emails follow the
-- learner's interface language; users remember that language for emails.

ALTER TABLE notifications ADD COLUMN title_en VARCHAR(200) NULL;
ALTER TABLE notifications ADD COLUMN message_en TEXT NULL;
ALTER TABLE users ADD COLUMN ui_language VARCHAR(5) NULL;
