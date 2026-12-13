-- The same learning event must not award XP twice. NULL = event without identity, never deduplicated.
-- Two statements: TiDB rejects adding a column and a constraint on that column in one ALTER TABLE
-- ("column does not exist: event_key"), which MySQL accepts.
ALTER TABLE xp_transactions ADD COLUMN event_key VARCHAR(150) NULL;

CREATE UNIQUE INDEX uk_xp_user_event ON xp_transactions (user_id, event_key);
