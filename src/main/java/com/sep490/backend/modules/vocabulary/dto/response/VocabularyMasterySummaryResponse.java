package com.sep490.backend.modules.vocabulary.dto.response;

import java.util.List;

public record VocabularyMasterySummaryResponse(
        long totalWords,
        long newWords,
        long learningWords,
        long reviewingWords,
        long masteredWords,
        long weakWords,
        long dueWords,
        int masteryRate,
        List<String> weakTopics) {
    public VocabularyMasterySummaryResponse(
            long newWords,
            long learningWords,
            long reviewingWords,
            long masteredWords,
            long weakWords,
            long dueWords,
            int masteryRate,
            List<String> weakTopics) {
        this(
                newWords + learningWords + reviewingWords + masteredWords,
                newWords,
                learningWords,
                reviewingWords,
                masteredWords,
                weakWords,
                dueWords,
                masteryRate,
                weakTopics);
    }
}
