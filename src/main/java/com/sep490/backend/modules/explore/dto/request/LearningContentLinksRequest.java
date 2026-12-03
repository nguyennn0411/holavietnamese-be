package com.sep490.backend.modules.explore.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record LearningContentLinksRequest(
        @NotNull List<Long> lessonIds,
        @NotNull List<Long> vocabularyIds,
        @NotNull List<String> cultureArticleIds) {}
