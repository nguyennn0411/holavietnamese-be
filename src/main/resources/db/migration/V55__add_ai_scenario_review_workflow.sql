-- Add Content Creator authoring and Admin review workflow metadata to AI Roleplay scenarios,
-- matching the Course creation and approval workflow (DRAFT -> REVIEW -> ACTIVE / REJECTED -> ARCHIVED).

ALTER TABLE ai_scenarios ADD COLUMN created_by BIGINT NULL;
ALTER TABLE ai_scenarios ADD COLUMN submitted_by BIGINT NULL;
ALTER TABLE ai_scenarios ADD COLUMN submitted_at DATETIME NULL;
ALTER TABLE ai_scenarios ADD COLUMN reviewed_by BIGINT NULL;
ALTER TABLE ai_scenarios ADD COLUMN reviewed_at DATETIME NULL;
ALTER TABLE ai_scenarios ADD COLUMN review_note TEXT NULL;
