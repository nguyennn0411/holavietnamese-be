package com.sep490.backend.modules.explore.dto.response;

import java.util.List;

/**
 * Nội dung liên kết của điểm đến trả về FE.
 */
public record DestinationExploreContentResponse(
        List<Word> vocabulary,
        List<RegionalVocabularyResponse> regionalVariants,
        int regionalPage,
        int regionalSize,
        long regionalTotalElements,
        int regionalTotalPages,
        List<String> cultureIds,
        List<Scenario> scenarios,
        List<Long> lessonIds,
        List<Long> courseIds,
        List<RelatedCourseLinksResponse.CourseLinkSummary> courses,
        List<RelatedCourseLinksResponse.CourseLinkSummary> inferredCourses) {
    public DestinationExploreContentResponse(
            List<Word> vocabulary,
            List<RegionalVocabularyResponse> regionalVariants,
            int regionalPage,
            int regionalSize,
            long regionalTotalElements,
            int regionalTotalPages,
            List<String> cultureIds,
            List<Scenario> scenarios,
            List<Long> lessonIds) {
        this(
                vocabulary,
                regionalVariants,
                regionalPage,
                regionalSize,
                regionalTotalElements,
                regionalTotalPages,
                cultureIds,
                scenarios,
                lessonIds,
                List.of(),
                List.of(),
                List.of());
    }
    /** Một từ vựng. */
    public record Word(
            Long id,
            String word,
            String pronunciation,
            String status,
            List<RegionalVocabularyResponse> regionalVariants,
            String audioUrl,
            String definitionVi,
            String translationEn,
            String usageNote) {
        public Word(Long id, String word, String pronunciation, String status) {
            this(id, word, pronunciation, status, List.of(), null, null, null, null);
        }

        public Word(
                Long id,
                String word,
                String pronunciation,
                String status,
                List<RegionalVocabularyResponse> regionalVariants) {
            this(id, word, pronunciation, status, regionalVariants, null, null, null, null);
        }
    }

    /** Một kịch bản AI. */
    public record Scenario(
            String id,
            String title,
            String titleVi,
            String titleEn,
            String level,
            String overview,
            String overviewVi,
            String overviewEn,
            String thumbnail,
            String status) {}
}
