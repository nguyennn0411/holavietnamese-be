package com.sep490.backend.modules.vocabulary.dto.response;

import java.time.Instant;

/**
 * Mục sổ tay trả về FE.
 */
public record VocabularyNotebookResponse(
        Long id,
        Long lessonId,
        Long courseId,
        String lessonTitle,
        String courseTitle,
        String word,
        String meaning,
        String pronunciation,
        String exampleSentence,
        String note,
        Instant createdAt,
        Long masterVocabularyId,
        String audioUrl,
        VocabularyReviewStateResponse review,
        /** XP actually granted by this request; null on reads, 0 when a cap or disabled rule applied. */
        Integer xpAwarded) {
    public VocabularyNotebookResponse(
            Long id,
            Long lessonId,
            Long courseId,
            String lessonTitle,
            String courseTitle,
            String word,
            String meaning,
            String pronunciation,
            String exampleSentence,
            String note,
            Instant createdAt,
            Long masterVocabularyId,
            String audioUrl,
            VocabularyReviewStateResponse review) {
        this(id, lessonId, courseId, lessonTitle, courseTitle, word, meaning, pronunciation,
                exampleSentence, note, createdAt, masterVocabularyId, audioUrl, review, null);
    }

    /** Bản sao kèm số XP được cộng. */
    public VocabularyNotebookResponse withXpAwarded(int amount) {
        return new VocabularyNotebookResponse(id, lessonId, courseId, lessonTitle, courseTitle, word, meaning,
                pronunciation, exampleSentence, note, createdAt, masterVocabularyId, audioUrl, review, amount);
    }

    public VocabularyNotebookResponse(
            Long id,
            Long lessonId,
            Long courseId,
            String lessonTitle,
            String courseTitle,
            String word,
            String meaning,
            String pronunciation,
            String exampleSentence,
            String note,
            Instant createdAt) {
        this(
                id,
                lessonId,
                courseId,
                lessonTitle,
                courseTitle,
                word,
                meaning,
                pronunciation,
                exampleSentence,
                note,
                createdAt,
                null,
                null,
                null);
    }

    public VocabularyNotebookResponse(
            Long id,
            Long lessonId,
            Long courseId,
            String lessonTitle,
            String courseTitle,
            String word,
            String meaning,
            String pronunciation,
            String exampleSentence,
            String note,
            Instant createdAt,
            Long masterVocabularyId) {
        this(
                id,
                lessonId,
                courseId,
                lessonTitle,
                courseTitle,
                word,
                meaning,
                pronunciation,
                exampleSentence,
                note,
                createdAt,
                masterVocabularyId,
                null,
                null);
    }
}
