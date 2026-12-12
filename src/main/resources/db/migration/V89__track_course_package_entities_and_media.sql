ALTER TABLE course_package_imports
 ADD COLUMN status VARCHAR(32) NOT NULL DEFAULT 'COMPLETE';

CREATE TABLE course_package_entities (
 package_name VARCHAR(255) NOT NULL,
 entity_type VARCHAR(32) NOT NULL,
 entity_key VARCHAR(255) NOT NULL,
 entity_id BIGINT NOT NULL,
 fingerprint CHAR(64) NULL,
 PRIMARY KEY (package_name, entity_type, entity_key),
 UNIQUE (package_name, entity_type, entity_id)
);

CREATE TABLE course_package_media (
 package_name VARCHAR(255) NOT NULL,
 source_url VARCHAR(2048) NOT NULL,
 source_hash CHAR(64) NOT NULL,
 status VARCHAR(32) NOT NULL,
 resolved_url VARCHAR(2048) NULL,
 source_page VARCHAR(2048) NULL,
 author TEXT NULL,
 license_name VARCHAR(255) NULL,
 license_url VARCHAR(2048) NULL,
 error_message VARCHAR(2048) NULL,
 attempts INT NOT NULL DEFAULT 0,
 last_attempt_at TIMESTAMP(6) NULL,
 PRIMARY KEY (package_name, source_hash)
);
