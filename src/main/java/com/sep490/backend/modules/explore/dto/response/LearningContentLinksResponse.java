package com.sep490.backend.modules.explore.dto.response;

import java.util.List;

/**
 * Liên kết nội dung học trả về FE.
 */
public record LearningContentLinksResponse(
        List<Long> lessonIds,
        List<Long> vocabularyIds,
        List<String> cultureArticleIds,
        List<VocabularyLink> vocabularyLinks,
        List<Long> destinationIds) {

    public LearningContentLinksResponse(
            List<Long> lessonIds, List<Long> vocabularyIds, List<String> cultureArticleIds) {
        this(lessonIds, vocabularyIds, cultureArticleIds, List.of(), List.of());
    }

    public LearningContentLinksResponse(
            List<Long> lessonIds,
            List<Long> vocabularyIds,
            List<String> cultureArticleIds,
            List<VocabularyLink> vocabularyLinks) {
        this(lessonIds, vocabularyIds, cultureArticleIds, vocabularyLinks, List.of());
    }

    /** Liên kết một từ vựng. */
    public record VocabularyLink(
            Long vocabularyId,
            String word,
            String cefrLevel,
            String topic,
            Integer displayOrder,
            String learningRole,
            Boolean required) {}
}
