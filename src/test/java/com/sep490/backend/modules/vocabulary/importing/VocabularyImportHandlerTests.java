package com.sep490.backend.modules.vocabulary.importing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sep490.backend.modules.vocabulary.dto.response.VocabularyResponse;
import com.sep490.backend.modules.vocabulary.entity.VocabularyWord;
import com.sep490.backend.modules.vocabulary.entity.enums.VocabularyStatus;
import com.sep490.backend.modules.vocabulary.importing.dto.VocabularyImportResponse.Row;
import com.sep490.backend.modules.vocabulary.importing.service.RegionalVariantImportPort;
import com.sep490.backend.modules.vocabulary.importing.service.VocabularyImportHandler;
import com.sep490.backend.modules.vocabulary.repository.VocabularyRepository;
import com.sep490.backend.modules.vocabulary.service.VocabularyManagementService;
import jakarta.validation.Validator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * Kiểm thử ghép dòng, xác thực và ghi từ vựng từ Excel.
 * Loại kiểm thử: Unit Test với dịch vụ lưu trữ giả lập.
 * Bao gồm cột bắt buộc, lỗi dữ liệu, biến thể vùng miền và nhập lại không trùng.
 */
class VocabularyImportHandlerTests {
    private VocabularyManagementService vocabulary;
    private VocabularyRepository words;
    private RegionalVariantImportPort regional;
    private VocabularyImportHandler handler;

    @BeforeEach
    void setUp() {
        vocabulary = mock(VocabularyManagementService.class);
        words = mock(VocabularyRepository.class);
        regional = mock(RegionalVariantImportPort.class);
        handler = new VocabularyImportHandler(vocabulary, words, regional, mock(Validator.class));
    }

    // Trường hợp: Đọc metadata của handler nhập từ vựng.
    // Mong đợi: Khóa module VOCABULARY, đủ cột bắt buộc và cột nghĩa/ví dụ/vùng miền.
    @Test
    void metadataDeclaresVocabularyLockAndRequiredColumns() {
        assertThat(handler.lockModule()).isEqualTo("VOCABULARY");
        assertThat(handler.type().requiredColumns())
                .containsExactly("word", "part_of_speech", "cefr_level", "topic");
        assertThat(handler.type().columns())
                .contains("meaning_order", "example_vi", "region", "regional_word");
    }

    // Trường hợp: Dòng từ vựng thiếu trình độ CEFR và chủ đề.
    // Mong đợi: Báo lỗi ở cả hai cột cefr_level và topic.
    @Test
    void validateRequiresLevelAndTopicForEveryImportedWord() {
        var errors = handler.validate(List.of(row(
                2,
                "word", "xin chào",
                "part_of_speech", "phrase",
                "translation_en", "hello")));

        assertThat(errors).extracting(error -> error.column())
                .contains("cefr_level", "topic");
    }

    // Trường hợp: Hai dòng giống nhau, thứ tự nghĩa không phải số, trạng thái PUBLISHED,
    // ví dụ thiếu tiếng Việt và thông tin vùng miền sai hoặc thiếu.
    // Mong đợi: Trả lỗi đúng các cột liên quan trước khi ghi dữ liệu.
    @Test
    void validateReportsDuplicateRowsOrderStatusExampleAndRegionalErrors() {
        var invalid =
                row(
                        2,
                        "word", "xin chào",
                        "part_of_speech", "phrase",
                        "cefr_level", "A1",
                        "topic", "DAILY_LIFE",
                        "meaning_order", "not-a-number",
                        "translation_en", "hello",
                        "status", "PUBLISHED",
                        "example_en", "Hello!",
                        "region", "WEST",
                        "regional_word", "",
                        "regional_meaning", "");

        // The same values on another row are also a full-row duplicate.
        var errors = handler.validate(List.of(invalid, new Row(3, invalid.values())));

        assertThat(errors).extracting(error -> error.column())
                .contains(
                        "word",              // completely duplicated row
                        "meaning_order",     // non-numeric order
                        "status",            // imports must remain DRAFT
                        "example_vi",        // translation requires Vietnamese example
                        "region",            // only NORTH/CENTRAL/SOUTH
                        "regional_word",     // required when regional data exists
                        "regional_meaning");
    }

    // Trường hợp: Hai dòng cùng từ/nghĩa nhưng phát âm khác nhau và trùng thứ tự ví dụ.
    // Mong đợi: Báo xung đột pronunciation và example_order.
    @Test
    void validateDetectsConflictingMergedFieldsAndDuplicateExampleOrder() {
        var first =
                row(
                        2,
                        "word", "xin chào",
                        "part_of_speech", "phrase",
                        "cefr_level", "A1",
                        "topic", "DAILY_LIFE",
                        "pronunciation", "a",
                        "translation_en", "hello",
                        "meaning_order", "0",
                        "example_vi", "Xin chào",
                        "example_order", "0");
        var second =
                row(
                        3,
                        "word", "xin chào",
                        "part_of_speech", "phrase",
                        "cefr_level", "A1",
                        "topic", "DAILY_LIFE",
                        "pronunciation", "b",
                        "translation_en", "hello",
                        "meaning_order", "0",
                        "example_vi", "Chào bạn",
                        "example_order", "0");

        assertThat(handler.validate(List.of(first, second)))
                .extracting(error -> error.column())
                .contains("pronunciation", "example_order");
    }

    // Trường hợp: Ghi workbook có trạng thái ARCHIVED không hợp lệ.
    // Mong đợi: Ném IllegalArgumentException và không gọi tạo từ hay biến thể.
    @Test
    void writeRejectsInvalidWorkbookBeforeAnyDatabaseWrite() {
        var invalid = row(2, "word", "xin", "part_of_speech", "noun", "cefr_level", "A1", "topic", "DAILY_LIFE", "status", "ARCHIVED");

        assertThatThrownBy(() -> handler.write(List.of(invalid)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid vocabulary workbook");
        verify(vocabulary, never()).create(any());
        verify(regional, never()).createDraft(any(Long.class), any());
    }

    // Trường hợp: Nhập từ cùng biến thể miền Nam, rồi nhập lại khi cả hai đã tồn tại.
    // Mong đợi: Lần đầu tạo 2 mục nháp và chuẩn hóa A1/FOOD; lần sau không nhập thêm.
    @Test
    void writeCreatesDraftWordAndMapsRegionalVariantThenSkipsDuplicates() {
        var input =
                row(
                        2,
                        "word", "quả dứa",
                        "part_of_speech", "noun",
                        "cefr_level", "a1",
                        "topic", "food",
                        "translation_en", "pineapple",
                        "region", "SOUTH",
                        "regional_word", "Thơm",
                        "regional_meaning", "Quả dứa",
                        "regional_meaning_en", "pineapple");
        when(vocabulary.create(any()))
                .thenReturn(
                        new VocabularyResponse(
                                10L, "quả dứa", null, "noun", null, VocabularyStatus.DRAFT,
                                null, null, List.of(), null, null));

        var result = handler.write(List.of(input));

        assertThat(result.importedRows()).isEqualTo(2);
        var variant = ArgumentCaptor.forClass(RegionalVariantImportPort.Variant.class);
        verify(regional).createDraft(org.mockito.ArgumentMatchers.eq(10L), variant.capture());
        assertThat(variant.getValue().region()).isEqualTo("SOUTH");
        assertThat(variant.getValue().word()).isEqualTo("Thơm");
        var request = ArgumentCaptor.forClass(com.sep490.backend.modules.vocabulary.dto.request.VocabularyRequest.class);
        verify(vocabulary).create(request.capture());
        assertThat(request.getValue().cefrLevel()).isEqualTo("A1");
        assertThat(request.getValue().topic()).isEqualTo("FOOD");

        // On a retry, an existing master and variant are reported but not written again.
        var existing = new VocabularyWord();
        existing.setId(10L);
        existing.setWord("quả dứa");
        existing.setPartOfSpeech("noun");
        when(words.findByWordIgnoreCaseAndPartOfSpeechIgnoreCase("quả dứa", "noun"))
                .thenReturn(List.of(existing));
        when(regional.exists(org.mockito.ArgumentMatchers.eq(10L), any())).thenReturn(true);
        assertThat(handler.write(List.of(input)).importedRows()).isZero();
    }

    private static Row row(int number, String... keyValues) {
        Map<String, String> values = new LinkedHashMap<>();
        for (int index = 0; index < keyValues.length; index += 2) {
            values.put(keyValues[index], keyValues[index + 1]);
        }
        return new Row(number, values);
    }
}
