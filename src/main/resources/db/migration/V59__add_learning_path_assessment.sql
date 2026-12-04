ALTER TABLE learning_path_preferences ADD path_revision BIGINT NOT NULL DEFAULT 0;

CREATE TABLE learning_path_assessments (
  user_id BIGINT NOT NULL,
  path_revision BIGINT NOT NULL,
  attempt_number INT NOT NULL,
  status VARCHAR(20) NOT NULL,
  questions_json MEDIUMTEXT NOT NULL,
  assessed_level VARCHAR(10) NOT NULL,
  score_percent INT,
  review_json TEXT,
  completed_at TIMESTAMP(6),
  PRIMARY KEY (user_id, path_revision),
  CONSTRAINT fk_learning_path_assessment_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE learner_trial_results (
  user_id BIGINT PRIMARY KEY,
  correct_answers INT NOT NULL,
  total_questions INT NOT NULL,
  submitted_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  CONSTRAINT fk_learner_trial_result_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
