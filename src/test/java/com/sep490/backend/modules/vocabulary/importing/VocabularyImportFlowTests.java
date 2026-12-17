package com.sep490.backend.modules.vocabulary.importing;

import static org.assertj.core.api.Assertions.assertThat;

import com.sep490.backend.modules.vocabulary.importing.dto.VocabularyImportResponse.Row;
import com.sep490.backend.modules.vocabulary.importing.service.VocabularyImportHandler;
import com.sep490.backend.support.ContentApiTestSupport;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

/**
 * Kiểm thử nhập từ vựng và biến thể vùng miền trên database kiểm thử.
 * Loại kiểm thử: Integration Test. Bao gồm tạo bản nháp và nhập lại không trùng.
 */
class VocabularyImportFlowTests extends ContentApiTestSupport {
    @Autowired VocabularyImportHandler handler;

    // Trường hợp: Nhập một từ cùng biến thể miền Nam hai lần.
    // Mong đợi: Lần đầu báo 2 mục, lần sau 0; database chỉ có một bản nháp mỗi loại.
    @Test
    void importsDraftWordAndRegionalVariantAndSkipsDuplicatesOnRetry() {
        var rows =
                List.of(
                        new Row(
                                2,
                                Map.of(
                                        "word",
                                        "refactor-import-dua",
                                        "part_of_speech",
                                        "noun",
                                        "cefr_level",
                                        "A1",
                                        "topic",
                                        "FOOD",
                                        "definition_vi",
                                        "Qua dua",
                                        "region",
                                        "SOUTH",
                                        "regional_word",
                                        "refactor-import-thom",
                                        "regional_meaning",
                                        "Qua dua")));
        assertThat(handler.validate(rows)).isEmpty();
        // Ket qua dem ca tu chuan va bien the vung mien duoc tao.
        assertThat(handler.write(rows).importedRows()).isEqualTo(2);
        assertThat(handler.write(rows).importedRows()).isZero();
        assertThat(
                        jdbc.queryForObject(
                                "SELECT COUNT(*) FROM vocabularies WHERE word='refactor-import-dua'"
                                        + " AND status='DRAFT'",
                                Integer.class))
                .isEqualTo(1);
        assertThat(
                        jdbc.queryForObject(
                                "SELECT COUNT(*) FROM regional_vocabularies WHERE"
                                        + " word='refactor-import-thom' AND status='DRAFT'",
                                Integer.class))
                .isEqualTo(1);
    }
}
