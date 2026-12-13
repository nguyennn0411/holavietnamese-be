-- The same learning event must not award XP twice. NULL = event without identity, never deduplicated.
ALTER TABLE xp_transactions
  ADD COLUMN event_key VARCHAR(150) NULL,
  ADD CONSTRAINT uk_xp_user_event UNIQUE (user_id, event_key);
