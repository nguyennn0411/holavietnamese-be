-- Culture articles get the same governance as AI scenarios:
-- owner, reviewer note when Admin requests revisions (status REJECTED),
-- and the published-article edit-request workflow
-- (PUBLISHED -> request edit -> Admin approves -> DRAFT -> IN_REVIEW -> PUBLISHED).

ALTER TABLE culture_articles ADD COLUMN created_by BIGINT NULL;
ALTER TABLE culture_articles ADD COLUMN submitted_by BIGINT NULL;
ALTER TABLE culture_articles ADD COLUMN submitted_at DATETIME NULL;
ALTER TABLE culture_articles ADD COLUMN reviewed_by BIGINT NULL;
ALTER TABLE culture_articles ADD COLUMN reviewed_at DATETIME NULL;
ALTER TABLE culture_articles ADD COLUMN review_note VARCHAR(2000) NULL;
ALTER TABLE culture_articles ADD COLUMN edit_request_status VARCHAR(20) NULL;
ALTER TABLE culture_articles ADD COLUMN edit_request_reason VARCHAR(2000) NULL;
ALTER TABLE culture_articles ADD COLUMN edit_requested_by BIGINT NULL;
ALTER TABLE culture_articles ADD COLUMN edit_requested_at DATETIME NULL;
ALTER TABLE culture_articles ADD COLUMN edit_request_reviewed_by BIGINT NULL;
ALTER TABLE culture_articles ADD COLUMN edit_request_review_note VARCHAR(2000) NULL;
ALTER TABLE culture_articles ADD COLUMN edit_request_reviewed_at DATETIME NULL;
