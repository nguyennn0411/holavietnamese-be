package com.sep490.backend.modules.explore.dto.response;

import com.sep490.backend.modules.explore.entity.enums.VietnamRegion;
import com.sep490.backend.modules.vocabulary.entity.enums.VocabularyStatus;

import java.time.Instant;
import java.util.List;

/**
 * Từ vựng vùng miền trả về FE.
 */
public record RegionalVocabularyResponse(
        Long id,
        Long vocabularyId,
        String masterWord,
        VietnamRegion region,
        String word,
        String meaning,
        String meaningEn,
        String pronunciation,
        String audioUrl,
        String exampleSentence,
        String exampleSentenceEn,
        String usageNote,
        String usageNoteEn,
        VocabularyStatus status,
        Instant createdAt,
        Instant updatedAt,
        String editRequestStatus,
        String editRequestReason,
        Long editRequestedBy,
        Instant editRequestedAt,
        Long editRequestReviewedBy,
        String editRequestReviewNote,
        Instant editRequestReviewedAt) {
    public RegionalVocabularyResponse(
            Long id,
            Long vocabularyId,
            String masterWord,
            VietnamRegion region,
            String word,
            String meaning,
            String meaningEn,
            String pronunciation,
            String audioUrl,
            String exampleSentence,
            String exampleSentenceEn,
            String usageNote,
            String usageNoteEn,
            VocabularyStatus status,
            Instant createdAt,
            Instant updatedAt) {
        this(
                id,
                vocabularyId,
                masterWord,
                region,
                word,
                meaning,
                meaningEn,
                pronunciation,
                audioUrl,
                exampleSentence,
                exampleSentenceEn,
                usageNote,
                usageNoteEn,
                status,
                createdAt,
                updatedAt,
                null,
                null,
                null,
                null,
                null,
                null,
                null);
    }

    /** So sánh từ chuẩn với các biến thể. */
    public record Comparison(
            Long vocabularyId, String word, List<RegionalVocabularyResponse> variants) {}
}
