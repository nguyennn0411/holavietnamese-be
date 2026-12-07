-- Tao cac bang lien ket truc tiep cap khoa hoc (Course) cho Tu vung, Dia diem va Van hoa.
-- Giu nguyen cac bang lien ket cap bai hoc (lesson_vocabularies, destination_lessons, lesson_culture_articles).

CREATE TABLE course_vocabularies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id BIGINT NOT NULL,
    vocabulary_id BIGINT NOT NULL,
    display_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_course_vocabulary UNIQUE (course_id, vocabulary_id),
    CONSTRAINT fk_course_vocabulary_course
        FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    CONSTRAINT fk_course_vocabulary_word
        FOREIGN KEY (vocabulary_id) REFERENCES vocabularies(id) ON DELETE CASCADE
);

CREATE INDEX idx_course_vocabularies_vocab
    ON course_vocabularies (vocabulary_id, course_id);

CREATE TABLE course_destinations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id BIGINT NOT NULL,
    destination_id BIGINT NOT NULL,
    display_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_course_destination UNIQUE (course_id, destination_id),
    CONSTRAINT fk_course_destination_course
        FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    CONSTRAINT fk_course_destination_destination
        FOREIGN KEY (destination_id) REFERENCES destinations(id) ON DELETE CASCADE
);

CREATE INDEX idx_course_destinations_destination
    ON course_destinations (destination_id, course_id);

CREATE TABLE course_culture_articles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id BIGINT NOT NULL,
    culture_article_id VARCHAR(100) NOT NULL,
    display_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_course_culture_article UNIQUE (course_id, culture_article_id),
    CONSTRAINT fk_course_culture_article_course
        FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    CONSTRAINT fk_course_culture_article_article
        FOREIGN KEY (culture_article_id) REFERENCES culture_articles(id) ON DELETE CASCADE
);

CREATE INDEX idx_course_culture_articles_culture
    ON course_culture_articles (culture_article_id, course_id);

-- Khong tu dong chep destination_lessons sang course_destinations de tranh gan sai khoa hoc;
-- su dung scripts/dev/audit_destination_course_links.sql de ra soat va chon loc Course phu hop.

INSERT IGNORE INTO course_vocabularies (course_id, vocabulary_id, display_order)
SELECT l.course_id, lv.vocabulary_id, MIN(lv.display_order)
FROM lesson_vocabularies lv
JOIN lessons l ON l.id = lv.lesson_id
GROUP BY l.course_id, lv.vocabulary_id;

INSERT IGNORE INTO course_culture_articles (course_id, culture_article_id, display_order)
SELECT l.course_id, lca.culture_article_id, MIN(lca.display_order)
FROM lesson_culture_articles lca
JOIN lessons l ON l.id = lca.lesson_id
GROUP BY l.course_id, lca.culture_article_id;
