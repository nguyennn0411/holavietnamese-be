CREATE TABLE destination_landmarks (
    id BIGINT NOT NULL AUTO_INCREMENT,
    destination_id BIGINT NOT NULL,
    slug VARCHAR(180) NOT NULL,
    name_vi VARCHAR(255) NOT NULL,
    name_en VARCHAR(255) NOT NULL,
    description_vi TEXT NULL,
    description_en TEXT NULL,
    image_url VARCHAR(2048) NULL,
    image_attribution VARCHAR(500) NULL,
    display_order INT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_destination_landmarks_destination
        FOREIGN KEY (destination_id) REFERENCES destinations (id),
    CONSTRAINT uk_destination_landmarks_dest_slug
        UNIQUE (destination_id, slug),
    INDEX idx_destination_landmarks_dest_order (destination_id, display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
