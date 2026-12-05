-- Restore the learning-content links required by the revised product scope.
-- All new metadata is optional so existing published content remains valid.
ALTER TABLE vocabularies
    ADD COLUMN topic VARCHAR(100) NULL AFTER cefr_level;

ALTER TABLE destinations
    ADD COLUMN recommended_level VARCHAR(10) NULL AFTER image_url;

ALTER TABLE destinations
    ADD COLUMN topic VARCHAR(100) NULL AFTER recommended_level;

ALTER TABLE culture_articles
    ADD COLUMN recommended_level VARCHAR(10) NULL AFTER cover_image;

ALTER TABLE culture_articles
    ADD COLUMN topic VARCHAR(100) NULL AFTER recommended_level;

CREATE INDEX idx_vocabularies_level_topic
    ON vocabularies (cefr_level, topic);
CREATE INDEX idx_destinations_level_topic
    ON destinations (recommended_level, topic);
CREATE INDEX idx_culture_articles_level_topic
    ON culture_articles (recommended_level, topic);

CREATE TABLE destination_lessons (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    destination_id BIGINT NOT NULL,
    lesson_id BIGINT NOT NULL,
    display_order INT NOT NULL DEFAULT 0,
    is_required BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_destination_lesson UNIQUE (destination_id, lesson_id),
    CONSTRAINT fk_destination_lesson_destination
        FOREIGN KEY (destination_id) REFERENCES destinations(id) ON DELETE CASCADE,
    CONSTRAINT fk_destination_lesson_lesson
        FOREIGN KEY (lesson_id) REFERENCES lessons(id) ON DELETE CASCADE
);

CREATE TABLE lesson_vocabularies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    lesson_id BIGINT NOT NULL,
    vocabulary_id BIGINT NOT NULL,
    display_order INT NOT NULL DEFAULT 0,
    learning_role VARCHAR(30) NOT NULL DEFAULT 'SUPPORTING',
    is_required BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT uk_lesson_vocabulary UNIQUE (lesson_id, vocabulary_id),
    CONSTRAINT fk_lesson_vocabulary_lesson
        FOREIGN KEY (lesson_id) REFERENCES lessons(id) ON DELETE CASCADE,
    CONSTRAINT fk_lesson_vocabulary_word
        FOREIGN KEY (vocabulary_id) REFERENCES vocabularies(id) ON DELETE CASCADE
);

CREATE TABLE lesson_culture_articles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    lesson_id BIGINT NOT NULL,
    culture_article_id VARCHAR(100) NOT NULL,
    display_order INT NOT NULL DEFAULT 0,
    is_required BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT uk_lesson_culture_article UNIQUE (lesson_id, culture_article_id),
    CONSTRAINT fk_lesson_culture_article_lesson
        FOREIGN KEY (lesson_id) REFERENCES lessons(id) ON DELETE CASCADE,
    CONSTRAINT fk_lesson_culture_article_article
        FOREIGN KEY (culture_article_id) REFERENCES culture_articles(id) ON DELETE CASCADE
);
