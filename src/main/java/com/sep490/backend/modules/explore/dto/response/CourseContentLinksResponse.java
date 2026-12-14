/**
 * Nội dung liên kết của khóa học (gắn tay và suy ra tự động).
 */
package com.sep490.backend.modules.explore.dto.response;

import java.util.List;

/** Du lieu lien ket cap khoa hoc phuc vu Course Studio (tach biet lien ket truc tiep va suy ra tu bai hoc). */
public record CourseContentLinksResponse(
        long courseId,
        boolean editable,
        List<Long> vocabularyIds,
        List<Long> destinationIds,
        List<String> cultureArticleIds,
        List<LinkedContentItem> vocabularies,
        List<LinkedContentItem> destinations,
        List<LinkedContentItem> cultureArticles,
        List<InferredContentItem> inferredVocabularies,
        List<InferredContentItem> inferredDestinations,
        List<InferredContentItem> inferredCultureArticles) {

    /** Mục gắn tay. */
    public record LinkedContentItem(
            String id,
            String title,
            String titleVi,
            String level,
            String topic,
            String status,
            int displayOrder) {}

    /** Mục suy ra tự động. */
    public record InferredContentItem(
            String id,
            String title,
            String titleVi,
            String level,
            String topic,
            String status,
            int lessonCount,
            String lessonTitles) {}
}
