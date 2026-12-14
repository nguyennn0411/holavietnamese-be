package com.sep490.backend.modules.vocabulary.dto.response;

import java.time.Instant;

/**
 * Trạng thái ôn của một từ.
 */
public record VocabularyReviewStateResponse(
        String memoryStatus,
        int repetitionCount,
        long intervalMinutes,
        Instant lastReviewedAt,
        Instant nextReviewAt,
        boolean due) {}
