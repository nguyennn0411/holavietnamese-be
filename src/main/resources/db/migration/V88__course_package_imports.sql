CREATE TABLE course_package_imports (
 package_name VARCHAR(255) PRIMARY KEY,
 checksum CHAR(64) NOT NULL,
 course_id BIGINT NOT NULL,
 imported_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT fk_course_package_course FOREIGN KEY (course_id) REFERENCES courses(id)
);
