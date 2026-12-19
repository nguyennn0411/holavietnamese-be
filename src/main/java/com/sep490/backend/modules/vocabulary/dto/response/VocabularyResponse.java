package com.sep490.backend.modules.vocabulary.dto.response;

import com.sep490.backend.modules.vocabulary.entity.enums.VocabularyStatus;

import java.time.Instant;
import java.util.List;

/**
 * Từ trong kho trả về FE.
 */
public record VocabularyResponse(
        Long id,
        String word,
        String pronunciation,
        String partOfSpeech,
        String cefrLevel,
        String topic,
        String audioUrl,
        VocabularyStatus status,
        Instant publishedAt,
        Instant archivedAt,
        List<VocabularyMeaningResponse> meanings,
        Instant createdAt,
        Instant updatedAt,
        DictionaryMetadata.Source source,
        DictionaryMetadata.Lexical lexical,
        String editRequestStatus,
        String editRequestReason,
        Long editRequestedBy,
        Instant editRequestedAt,
        Long editRequestReviewedBy,
        String editRequestReviewNote,
        Instant editRequestReviewedAt) {
    public VocabularyResponse(
            Long id,
            String word,
            String pronunciation,
            String partOfSpeech,
            String cefrLevel,
            String topic,
            String audioUrl,
            VocabularyStatus status,
            Instant publishedAt,
            Instant archivedAt,
            List<VocabularyMeaningResponse> meanings,
            Instant createdAt,
            Instant updatedAt,
            DictionaryMetadata.Source source,
            DictionaryMetadata.Lexical lexical) {
        this(
                id,
                word,
                pronunciation,
                partOfSpeech,
                cefrLevel,
                topic,
                audioUrl,
                status,
                publishedAt,
                archivedAt,
                meanings,
                createdAt,
                updatedAt,
                source,
                lexical,
                null,
                null,
                null,
                null,
                null,
                null,
                null);
    }

    public VocabularyResponse(
            Long id,
            String word,
            String pronunciation,
            String partOfSpeech,
            String audioUrl,
            VocabularyStatus status,
            Instant publishedAt,
            Instant archivedAt,
            List<VocabularyMeaningResponse> meanings,
            Instant createdAt,
            Instant updatedAt) {
        this(
                id,
                word,
                pronunciation,
                partOfSpeech,
                null,
                null,
                audioUrl,
                status,
                publishedAt,
                archivedAt,
                meanings,
                createdAt,
                updatedAt,
                null,
                null);
    }

    public VocabularyResponse(
            Long id,
            String word,
            String pronunciation,
            String partOfSpeech,
            String cefrLevel,
            String topic,
            String audioUrl,
            VocabularyStatus status,
            Instant publishedAt,
            Instant archivedAt,
            List<VocabularyMeaningResponse> meanings,
            Instant createdAt,
            Instant updatedAt) {
        this(
                id,
                word,
                pronunciation,
                partOfSpeech,
                cefrLevel,
                topic,
                audioUrl,
                status,
                publishedAt,
                archivedAt,
                meanings,
                createdAt,
                updatedAt,
                null,
                null);
    }
}
