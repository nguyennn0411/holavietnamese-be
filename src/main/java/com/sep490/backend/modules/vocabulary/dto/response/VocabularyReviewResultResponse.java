package com.sep490.backend.modules.vocabulary.dto.response;

import com.sep490.backend.modules.vocabulary.entity.enums.VocabularyReviewRating;

import java.time.Instant;

/**
 * Kết quả sau khi chấm một từ.
 */
public record VocabularyReviewResultResponse(
        Long entryId,
        String word,
        VocabularyReviewRating rating,
        Instant reviewedAt,
        Instant nextReviewAt,
        long intervalMinutes) {}
