package com.sep490.backend.modules.learning.importing.integration;

import com.sep490.backend.modules.learning.importing.enums.ImportMode;
import com.sep490.backend.modules.learning.importing.service.CourseImportService;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Kiểm thử workbook khóa học được chỉ định ngoài test bằng database kiểm thử riêng.
 * Loại kiểm thử: Integration Test tùy chọn; bao gồm xem trước và nhập với rollback.
 */
@SpringBootTest
@Transactional
@EnabledIfSystemProperty(named = "course.workbook", matches = ".+")
class CourseWorkbookFileTests {
    @Autowired CourseImportService validator;
    @Autowired CourseImportService importer;
    @Autowired JdbcTemplate jdbc;

    // Trường hợp: Workbook VFE được xác thực và nhập thử trên hola_vietnamese_test.
    // Mong đợi: Thống kê đúng, có 25 bài nháp và dữ liệu nhập được rollback sau test.
    @Test void validatesAndImportsVietnameseForEveryoneWorkbook() throws Exception {
        try (var connection = jdbc.getDataSource().getConnection()) {
            assertThat(connection.getCatalog()).isEqualTo("hola_vietnamese_test");
        }
        var path = Path.of(System.getProperty("course.workbook"));
        var bytes = Files.readAllBytes(path);
        var preview = validator.validate(bytes, path.getFileName().toString(), ImportMode.CREATE_ONLY);
        assertThat(preview.errors()).isEmpty();
        assertThat(preview.success()).isTrue();
        assertThat(preview.warnings()).isEmpty();
        assertThat(preview.statistics()).containsAllEntriesOf(Map.of(
            "courses", 1, "units", 25, "lessons", 25, "blocks", 225,
            "vocabulary", 150, "dialogues", 25, "dialogueLines", 150,
            "drills", 75, "exercises", 125, "options", 75));
        assertThat(importer.importCourse(bytes, path.getFileName().toString(), ImportMode.CREATE_ONLY).success()).isTrue();
        assertThat(jdbc.queryForObject("select count(*) from lessons where code like 'VFE-%'", Integer.class)).isEqualTo(25);
        assertThat(jdbc.queryForObject("select title_vi from lessons where code = 'VFE-U00-L01'", String.class))
            .isEqualTo("Chữ viết, âm và thanh điệu");
        assertThat(jdbc.queryForObject("select status from courses where code = 'VFE-EN-FOUNDATIONS'", String.class)).isEqualTo("DRAFT");
        assertThat(jdbc.queryForObject("select count(*) from lessons where code like 'VFE-%' and publication_status = 'DRAFT'", Integer.class)).isEqualTo(25);
    }
}
