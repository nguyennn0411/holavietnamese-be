CREATE TABLE demo_learning_seed_state (
  user_id BIGINT PRIMARY KEY,
  status VARCHAR(30) NOT NULL,
  completed_at TIMESTAMP(6),
  CONSTRAINT fk_demo_learning_seed_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
