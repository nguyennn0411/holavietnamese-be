package com.sep490.backend.modules.vocabulary.dto.request;

import com.sep490.backend.modules.vocabulary.entity.enums.VocabularyStatus;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Dữ liệu tạo/sửa từ trong kho.
 */
public record VocabularyRequest(
        @NotBlank @Size(max = 200) String word,
        @Size(max = 200) String pronunciation,
        @NotBlank @Size(max = 40) String partOfSpeech,
        @jakarta.validation.constraints.Pattern(
                        regexp = "^(A1|A2|B1|B2|C1|C2)?$",
                        message = "Trình độ phải là A1, A2, B1, B2, C1 hoặc C2")
                String cefrLevel,
        @jakarta.validation.constraints.Pattern(
                        regexp = "^(FOOD|TRAVEL|DAILY_LIFE|WORK|FAMILY|CULTURE|HISTORY|EDUCATION|TRANSPORTATION|SHOPPING)?$",
                        message = "Chủ đề không hợp lệ")
                String topic,
        @Size(max = 2048) String audioUrl,
        VocabularyStatus status,
        @Valid @NotEmpty
                List<@jakarta.validation.constraints.NotNull VocabularyMeaningRequest> meanings) {
    public VocabularyRequest(
            String word,
            String pronunciation,
            String partOfSpeech,
            String audioUrl,
            VocabularyStatus status,
            List<VocabularyMeaningRequest> meanings) {
        this(word, pronunciation, partOfSpeech, null, null, audioUrl, status, meanings);
    }
}
