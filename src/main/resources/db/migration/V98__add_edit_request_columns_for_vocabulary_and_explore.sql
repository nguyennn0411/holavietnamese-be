-- Unify published-content edit request workflow across standard vocabulary,
-- regional vocabulary, and explore destinations (matching culture_articles).
-- Uses TEXT for reason/review_note to stay safely below MySQL's 65,535-byte row-size limit
-- (regional_vocabularies already has >50KB of utf8mb4 VARCHAR columns).

ALTER TABLE vocabularies
    ADD COLUMN edit_request_status VARCHAR(20) NULL,
    ADD COLUMN edit_request_reason TEXT NULL,
    ADD COLUMN edit_requested_by BIGINT NULL,
    ADD COLUMN edit_requested_at TIMESTAMP(6) NULL,
    ADD COLUMN edit_request_reviewed_by BIGINT NULL,
    ADD COLUMN edit_request_review_note TEXT NULL,
    ADD COLUMN edit_request_reviewed_at TIMESTAMP(6) NULL;

CREATE INDEX idx_vocabularies_edit_request_status ON vocabularies (edit_request_status);

ALTER TABLE regional_vocabularies
    ADD COLUMN published_at TIMESTAMP(6) NULL,
    ADD COLUMN edit_request_status VARCHAR(20) NULL,
    ADD COLUMN edit_request_reason TEXT NULL,
    ADD COLUMN edit_requested_by BIGINT NULL,
    ADD COLUMN edit_requested_at TIMESTAMP(6) NULL,
    ADD COLUMN edit_request_reviewed_by BIGINT NULL,
    ADD COLUMN edit_request_review_note TEXT NULL,
    ADD COLUMN edit_request_reviewed_at TIMESTAMP(6) NULL;

UPDATE regional_vocabularies
   SET published_at = COALESCE(updated_at, created_at)
 WHERE status = 'PUBLISHED' AND published_at IS NULL;

CREATE INDEX idx_regional_vocabularies_edit_request_status ON regional_vocabularies (edit_request_status);

ALTER TABLE destinations
    ADD COLUMN edit_request_status VARCHAR(20) NULL,
    ADD COLUMN edit_request_reason TEXT NULL,
    ADD COLUMN edit_requested_by BIGINT NULL,
    ADD COLUMN edit_requested_at TIMESTAMP(6) NULL,
    ADD COLUMN edit_request_reviewed_by BIGINT NULL,
    ADD COLUMN edit_request_review_note TEXT NULL,
    ADD COLUMN edit_request_reviewed_at TIMESTAMP(6) NULL;

CREATE INDEX idx_destinations_edit_request_status ON destinations (edit_request_status);
