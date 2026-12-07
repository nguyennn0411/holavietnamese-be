package com.sep490.backend.modules.vocabulary.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.sep490.backend.support.ContentApiTestSupport;

import org.junit.jupiter.api.Test;

class VocabularyApiTests extends ContentApiTestSupport {
    @Test
    void dictionaryShowsPublishedWordsAndPreservesPagination() throws Exception {
        jdbc.update(
                "INSERT INTO vocabularies (word, search_word, part_of_speech, status, created_at,"
                        + " updated_at) VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)",
                "refactor-public",
                "refactor-public",
                "noun",
                "PUBLISHED");
        jdbc.update(
                "INSERT INTO vocabularies (word, search_word, part_of_speech, status, created_at,"
                        + " updated_at) VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)",
                "refactor-hidden",
                "refactor-hidden",
                "noun",
                "DRAFT");
        mvc.perform(get("/api/vocabulary").param("keyword", "refactor-").with(user(LEARNER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.length()").value(1))
                .andExpect(jsonPath("$.result[0].word").value("refactor-public"));
        mvc.perform(get("/api/vocabulary/search").param("keyword", "refactor-").with(user(LEARNER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.totalElements").value(1));
    }

    @Test
    void learnerCannotReadAnotherNotebookEntryOrAdminCatalog() throws Exception {
        mvc.perform(get("/api/me/vocabulary/999999").with(user(LEARNER)))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/admin/vocabulary").with(user(LEARNER)))
                .andExpect(status().isForbidden());
    }

    @Test
    void dictionarySearchSupportsAccentFoldingEnglishMeaningsAndExactMode() throws Exception {
        jdbc.update(
                "INSERT INTO vocabularies (word, search_word, part_of_speech, status, created_at,"
                        + " updated_at) VALUES ('kiểm-thử-chào', 'kiem-thu-chao', 'phrase',"
                        + " 'PUBLISHED', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)");
        Long id = jdbc.queryForObject(
                "SELECT id FROM vocabularies WHERE word='kiểm-thử-chào'", Long.class);
        jdbc.update(
                "INSERT INTO vocabulary_meanings (vocabulary_id, translation_en, definition_vi,"
                        + " display_order) VALUES (?, 'integration greeting', 'lời chào kiểm thử', 0)",
                id);

        // Non-exact search uses the folded search_word column.
        mvc.perform(get("/api/vocabulary/search")
                        .param("keyword", "kiem-thu-chao")
                        .with(user(LEARNER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.totalElements").value(1))
                .andExpect(jsonPath("$.result.content[0].word").value("kiểm-thử-chào"));

        // The same query can match an English translation through the meaning subquery.
        mvc.perform(get("/api/vocabulary/search")
                        .param("keyword", "integration greeting")
                        .with(user(LEARNER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.totalElements").value(1));

        // Exact mode accepts the normalized no-accent headword used by dictionary learners.
        mvc.perform(get("/api/vocabulary/search")
                        .param("keyword", "kiem-thu-chao")
                        .param("exact", "true")
                        .with(user(LEARNER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.totalElements").value(1));
        mvc.perform(get("/api/vocabulary/search")
                        .param("keyword", "kiểm-thử-chào")
                        .param("exact", "true")
                        .with(user(LEARNER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.totalElements").value(1));

        // Exact mode also supports a direct English translation, but not a partial translation.
        mvc.perform(get("/api/vocabulary/search")
                        .param("keyword", "integration greeting")
                        .param("exact", "true")
                        .with(user(LEARNER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.totalElements").value(1));
        mvc.perform(get("/api/vocabulary/search")
                        .param("keyword", "integration")
                        .param("exact", "true")
                        .with(user(LEARNER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.totalElements").value(0));
    }

    @Test
    void dictionarySearchFiltersIndependentlyAndCombinedByPartOfSpeechBeforePagination()
            throws Exception {
        jdbc.update(
                "INSERT INTO vocabularies (word, search_word, part_of_speech, cefr_level, topic,"
                        + " status, created_at, updated_at) VALUES"
                        + " ('pos-filter-ban', 'pos-filter-ban', 'noun', 'A1', 'FOOD', 'PUBLISHED',"
                        + " CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),"
                        + " ('pos-filter-chay', 'pos-filter-chay', 'verb', 'A1', 'FOOD', 'PUBLISHED',"
                        + " CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),"
                        + " ('pos-filter-cam', 'pos-filter-cam', 'noun', 'A2', 'TRAVEL', 'PUBLISHED',"
                        + " CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)");

        // Loc doc lap theo tu loai khong truyen keyword
        mvc.perform(get("/api/vocabulary/search")
                        .param("partOfSpeech", "noun")
                        .with(user(LEARNER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.totalElements").isNumber());

        // Loc theo tu loai va phan trang tren tap ket qua da loc
        mvc.perform(get("/api/vocabulary/search")
                        .param("keyword", "pos-filter-")
                        .param("partOfSpeech", "noun")
                        .param("page", "0")
                        .param("size", "1")
                        .with(user(LEARNER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.totalElements").value(2))
                .andExpect(jsonPath("$.result.totalPages").value(2))
                .andExpect(jsonPath("$.result.content.length()").value(1));

        // Ket hop AND: level + topic + partOfSpeech
        mvc.perform(get("/api/vocabulary/search")
                        .param("keyword", "pos-filter-")
                        .param("level", "A1")
                        .param("topic", "FOOD")
                        .param("partOfSpeech", "noun")
                        .with(user(LEARNER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.totalElements").value(1))
                .andExpect(jsonPath("$.result.content[0].word").value("pos-filter-ban"));

        // Khi partOfSpeech rong thi bo qua dieu kien tu loai
        mvc.perform(get("/api/vocabulary/search")
                        .param("keyword", "pos-filter-")
                        .param("level", "A1")
                        .param("topic", "FOOD")
                        .param("partOfSpeech", "")
                        .with(user(LEARNER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.totalElements").value(2));
    }
}
