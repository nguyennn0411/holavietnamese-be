package com.sep490.backend.modules.explore.dto.request;

import com.sep490.backend.modules.explore.entity.enums.VietnamRegion;
import com.sep490.backend.modules.vocabulary.entity.enums.VocabularyStatus;

import jakarta.validation.constraints.*;

/**
 * Dữ liệu từ vựng vùng miền.
 */
public record RegionalVocabularyRequest(
        @NotNull @Positive Long vocabularyId,
        @NotNull VietnamRegion region,
        @NotBlank @Size(max = 200) String word,
        @NotBlank @Size(max = 1000) String meaning,
        @Size(max = 1000) String meaningEn,
        @Size(max = 200) String pronunciation,
        @Size(max = 2048) String audioUrl,
        @Size(max = 2000) String exampleSentence,
        @Size(max = 2000) String exampleSentenceEn,
        @Size(max = 2000) String usageNote,
        @Size(max = 2000) String usageNoteEn,
        VocabularyStatus status) {
    /** Câu ví dụ có bản dịch hợp lệ không. */
    @AssertTrue(message = "Bản dịch ví dụ cần có câu ví dụ tiếng Việt.")
    public boolean isExampleTranslationValid() {
        return (exampleSentenceEn == null || exampleSentenceEn.isBlank())
                || (exampleSentence != null && !exampleSentence.isBlank());
    }
}
