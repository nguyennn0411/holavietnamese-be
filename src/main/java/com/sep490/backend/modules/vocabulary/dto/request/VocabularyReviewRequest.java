package com.sep490.backend.modules.vocabulary.dto.request;

import com.sep490.backend.modules.vocabulary.entity.enums.VocabularyReviewRating;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * Mức nhớ người học chọn khi ôn.
 */
public record VocabularyReviewRequest(
        @NotNull UUID sessionId, @NotNull VocabularyReviewRating rating) {}
