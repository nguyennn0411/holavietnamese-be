package com.sep490.backend.modules.explore.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record LearningContentLinksRequest(
        @NotNull List<Long> lessonIds,
        @NotNull List<Long> vocabularyIds,
        @NotNull List<String> cultureArticleIds,
        List<VocabularyLink> vocabularyLinks,
        List<Long> destinationIds) {

    public LearningContentLinksRequest(
            List<Long> lessonIds, List<Long> vocabularyIds, List<String> cultureArticleIds) {
        this(lessonIds, vocabularyIds, cultureArticleIds, List.of(), List.of());
    }

    public LearningContentLinksRequest(
            List<Long> lessonIds,
            List<Long> vocabularyIds,
            List<String> cultureArticleIds,
            List<VocabularyLink> vocabularyLinks) {
        this(lessonIds, vocabularyIds, cultureArticleIds, vocabularyLinks, List.of());
    }

    public record VocabularyLink(
            Long vocabularyId, Integer displayOrder, String learningRole, Boolean required) {}
}
