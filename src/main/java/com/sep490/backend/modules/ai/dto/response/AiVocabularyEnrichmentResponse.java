package com.sep490.backend.modules.ai.dto.response;

/**
 * Thông tin từ vựng do AI bổ sung.
 */
public record AiVocabularyEnrichmentResponse(
        String word,
        String meaning,
        String pronunciation,
        String exampleSentence,
        String note
) {}
