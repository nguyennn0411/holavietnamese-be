-- Add published AI scenario edit-request workflow metadata,
-- matching the Course edit approval workflow (ACTIVE -> request edit -> Admin approves -> DRAFT -> REVIEW -> ACTIVE).

ALTER TABLE ai_scenarios ADD COLUMN edit_request_status VARCHAR(20) NULL;
ALTER TABLE ai_scenarios ADD COLUMN edit_request_reason VARCHAR(2000) NULL;
ALTER TABLE ai_scenarios ADD COLUMN edit_requested_by BIGINT NULL;
ALTER TABLE ai_scenarios ADD COLUMN edit_requested_at DATETIME NULL;
ALTER TABLE ai_scenarios ADD COLUMN edit_request_reviewed_by BIGINT NULL;
ALTER TABLE ai_scenarios ADD COLUMN edit_request_review_note VARCHAR(2000) NULL;
ALTER TABLE ai_scenarios ADD COLUMN edit_request_reviewed_at DATETIME NULL;
