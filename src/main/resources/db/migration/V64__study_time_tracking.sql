-- Real study time: the web app reports active seconds (page visible, learner not idle) while the
-- learner is in a lesson, quiz, AI practice, vocabulary, pronunciation, etc.
-- One row per learner, day and source; the profile, dashboard and progress pages sum these rows.
CREATE TABLE study_time_daily (
  user_id BIGINT NOT NULL,
  activity_date DATE NOT NULL,
  source VARCHAR(20) NOT NULL,
  seconds INT NOT NULL DEFAULT 0,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id, activity_date, source)
);

-- Longest streak was a made-up number (at least 7). Keep the real best streak from now on,
-- starting from the current streak.
ALTER TABLE users ADD COLUMN longest_streak INT NULL;
UPDATE users SET longest_streak = COALESCE(streak_count, 0);
