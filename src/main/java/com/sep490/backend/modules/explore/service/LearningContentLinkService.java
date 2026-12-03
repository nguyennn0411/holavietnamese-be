package com.sep490.backend.modules.explore.service;

import com.sep490.backend.common.exception.LearningException;
import com.sep490.backend.modules.explore.dto.request.LearningContentLinksRequest;
import com.sep490.backend.modules.explore.dto.response.LearningContentLinksResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LearningContentLinkService {
    private final JdbcTemplate jdbc;

    public LearningContentLinksResponse findDestinationLinks(long destinationId) {
        requireExists("destinations", destinationId, "Destination");
        return new LearningContentLinksResponse(
                jdbc.queryForList(
                        "SELECT lesson_id FROM destination_lessons WHERE destination_id=? ORDER BY display_order,id",
                        Long.class,
                        destinationId),
                List.of(),
                List.of());
    }

    @Transactional
    public LearningContentLinksResponse replaceDestinationLinks(
            long destinationId, LearningContentLinksRequest request) {
        requireExists("destinations", destinationId, "Destination");
        List<Long> lessonIds = distinctLongs(request.lessonIds());
        requireAllLongIds("lessons", lessonIds, "Bài học");

        jdbc.update("DELETE FROM destination_lessons WHERE destination_id=?", destinationId);
        for (int index = 0; index < lessonIds.size(); index++) {
            jdbc.update(
                    "INSERT INTO destination_lessons(destination_id,lesson_id,display_order,is_required) VALUES (?,?,?,TRUE)",
                    destinationId,
                    lessonIds.get(index),
                    index);
        }
        return findDestinationLinks(destinationId);
    }

    public LearningContentLinksResponse findLessonLinks(long lessonId) {
        requireExists("lessons", lessonId, "Lesson");
        return new LearningContentLinksResponse(
                List.of(),
                jdbc.queryForList(
                        "SELECT vocabulary_id FROM lesson_vocabularies WHERE lesson_id=? ORDER BY display_order,id",
                        Long.class,
                        lessonId),
                jdbc.queryForList(
                        "SELECT culture_article_id FROM lesson_culture_articles WHERE lesson_id=? ORDER BY display_order,id",
                        String.class,
                        lessonId));
    }

    @Transactional
    public LearningContentLinksResponse replaceLessonLinks(
            long lessonId, LearningContentLinksRequest request) {
        requireExists("lessons", lessonId, "Lesson");
        List<Long> vocabularyIds = distinctLongs(request.vocabularyIds());
        List<String> cultureIds = distinctStrings(request.cultureArticleIds());
        requireAllLongIds("vocabularies", vocabularyIds, "Từ vựng");
        requireAllStringIds("culture_articles", cultureIds, "Bài viết văn hóa");

        jdbc.update("DELETE FROM lesson_vocabularies WHERE lesson_id=?", lessonId);
        jdbc.update("DELETE FROM lesson_culture_articles WHERE lesson_id=?", lessonId);
        for (int index = 0; index < vocabularyIds.size(); index++) {
            jdbc.update(
                    "INSERT INTO lesson_vocabularies(lesson_id,vocabulary_id,display_order,learning_role,is_required) VALUES (?,?,?,'SUPPORTING',FALSE)",
                    lessonId,
                    vocabularyIds.get(index),
                    index);
        }
        for (int index = 0; index < cultureIds.size(); index++) {
            jdbc.update(
                    "INSERT INTO lesson_culture_articles(lesson_id,culture_article_id,display_order,is_required) VALUES (?,?,?,FALSE)",
                    lessonId,
                    cultureIds.get(index),
                    index);
        }
        return findLessonLinks(lessonId);
    }

    private void requireExists(String table, long id, String label) {
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM " + table + " WHERE id=?", Long.class, id);
        if (count == null || count == 0) throw LearningException.notFound(label);
    }

    private void requireAllLongIds(String table, List<Long> ids, String label) {
        for (Long id : ids) requireExists(table, id, label);
    }

    private void requireAllStringIds(String table, List<String> ids, String label) {
        for (String id : ids) {
            Long count = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM " + table + " WHERE id=?", Long.class, id);
            if (count == null || count == 0) throw LearningException.notFound(label);
        }
    }

    private static List<Long> distinctLongs(List<Long> values) {
        if (values == null) return List.of();
        LinkedHashSet<Long> result = new LinkedHashSet<>();
        for (Long value : values) if (value != null && value > 0) result.add(value);
        return List.copyOf(result);
    }

    private static List<String> distinctStrings(List<String> values) {
        if (values == null) return List.of();
        LinkedHashSet<String> result = new LinkedHashSet<>();
        for (String value : values) {
            if (value != null && !value.isBlank()) result.add(value.trim());
        }
        return List.copyOf(result);
    }
}
