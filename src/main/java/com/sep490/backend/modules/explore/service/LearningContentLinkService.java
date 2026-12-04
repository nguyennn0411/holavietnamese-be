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
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LearningContentLinkService {
    private static final Set<String> LEARNING_ROLES =
            Set.of("NEW_WORD", "REVIEW_WORD", "CULTURE_TERM", "OPTIONAL");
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
        requireNotArchived("destinations", "status", destinationId, "Địa điểm");
        List<Long> lessonIds = distinctLongs(request.lessonIds());
        requireAllLongIds("lessons", lessonIds, "Bài học");
        for (Long lessonId : lessonIds) {
            requireNotArchived("lessons", "publication_status", lessonId, "Bài học");
        }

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
        var vocabularyLinks =
                jdbc.query(
                        "SELECT lv.vocabulary_id,v.word,v.cefr_level,v.topic,lv.display_order,lv.learning_role,lv.is_required FROM lesson_vocabularies lv JOIN vocabularies v ON v.id=lv.vocabulary_id WHERE lv.lesson_id=? ORDER BY lv.display_order,lv.id",
                        (rs, row) ->
                                new LearningContentLinksResponse.VocabularyLink(
                                        rs.getLong("vocabulary_id"),
                                        rs.getString("word"),
                                        rs.getString("cefr_level"),
                                        rs.getString("topic"),
                                        rs.getInt("display_order"),
                                        rs.getString("learning_role"),
                                        rs.getBoolean("is_required")),
                        lessonId);
        return new LearningContentLinksResponse(
                List.of(),
                vocabularyLinks.stream().map(LearningContentLinksResponse.VocabularyLink::vocabularyId).toList(),
                jdbc.queryForList(
                        "SELECT culture_article_id FROM lesson_culture_articles WHERE lesson_id=? ORDER BY display_order,id",
                        String.class,
                        lessonId),
                vocabularyLinks,
                jdbc.queryForList(
                        "SELECT destination_id FROM destination_lessons WHERE lesson_id=? ORDER BY display_order,id",
                        Long.class,
                        lessonId));
    }

    @Transactional
    public LearningContentLinksResponse replaceLessonLinks(
            long lessonId, LearningContentLinksRequest request) {
        requireExists("lessons", lessonId, "Lesson");
        requireNotArchived("lessons", "publication_status", lessonId, "Bài học");
        var requestedLinks = normalizeVocabularyLinks(request);
        List<Long> vocabularyIds = requestedLinks.stream().map(LearningContentLinksRequest.VocabularyLink::vocabularyId).toList();
        List<String> cultureIds = distinctStrings(request.cultureArticleIds());
        List<Long> destinationIds = distinctLongs(request.destinationIds());
        requireAllLongIds("vocabularies", vocabularyIds, "Từ vựng");
        requireAllStringIds("culture_articles", cultureIds, "Bài viết văn hóa");
        requireAllLongIds("destinations", destinationIds, "Địa điểm");
        requireNotArchivedLongs("vocabularies", vocabularyIds, "Từ vựng");
        requireNotArchivedStrings("culture_articles", cultureIds, "Bài viết văn hóa");
        for (Long destinationId : destinationIds) {
            requireNotArchived("destinations", "status", destinationId, "Địa điểm");
        }

        jdbc.update("DELETE FROM lesson_vocabularies WHERE lesson_id=?", lessonId);
        jdbc.update("DELETE FROM lesson_culture_articles WHERE lesson_id=?", lessonId);
        jdbc.update("DELETE FROM destination_lessons WHERE lesson_id=?", lessonId);
        for (int index = 0; index < requestedLinks.size(); index++) {
            var link = requestedLinks.get(index);
            jdbc.update(
                    "INSERT INTO lesson_vocabularies(lesson_id,vocabulary_id,display_order,learning_role,is_required) VALUES (?,?,?,?,?)",
                    lessonId,
                    link.vocabularyId(),
                    link.displayOrder() == null ? index : link.displayOrder(),
                    link.learningRole(),
                    Boolean.TRUE.equals(link.required()));
        }
        for (int index = 0; index < cultureIds.size(); index++) {
            jdbc.update(
                    "INSERT INTO lesson_culture_articles(lesson_id,culture_article_id,display_order,is_required) VALUES (?,?,?,FALSE)",
                    lessonId,
                    cultureIds.get(index),
                    index);
        }
        for (int index = 0; index < destinationIds.size(); index++) {
            jdbc.update(
                    "INSERT INTO destination_lessons(destination_id,lesson_id,display_order,is_required,relation_type) VALUES (?,?,?,TRUE,'MAIN_CONTEXT')",
                    destinationIds.get(index),
                    lessonId,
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

    private void requireNotArchived(String table, String statusColumn, long id, String label) {
        String status = jdbc.queryForObject(
                "SELECT " + statusColumn + " FROM " + table + " WHERE id=?", String.class, id);
        if ("ARCHIVED".equalsIgnoreCase(status)) {
            throw new LearningException(LearningException.Kind.CONFLICT, label + " đã lưu trữ nên không thể cập nhật liên kết.");
        }
    }

    private void requireNotArchivedLongs(String table, List<Long> ids, String label) {
        for (Long id : ids) requireNotArchived(table, "status", id, label);
    }

    private void requireNotArchivedStrings(String table, List<String> ids, String label) {
        for (String id : ids) {
            String status = jdbc.queryForObject(
                    "SELECT status FROM " + table + " WHERE id=?", String.class, id);
            if ("ARCHIVED".equalsIgnoreCase(status)) {
                throw new LearningException(LearningException.Kind.CONFLICT, label + " đã lưu trữ nên không thể liên kết.");
            }
        }
    }

    private static List<LearningContentLinksRequest.VocabularyLink> normalizeVocabularyLinks(
            LearningContentLinksRequest request) {
        List<LearningContentLinksRequest.VocabularyLink> raw = request.vocabularyLinks();
        if (raw == null || raw.isEmpty()) {
            raw = distinctLongs(request.vocabularyIds()).stream()
                    .map(id -> new LearningContentLinksRequest.VocabularyLink(id, null, "OPTIONAL", false))
                    .toList();
        }
        LinkedHashSet<Long> ids = new LinkedHashSet<>();
        java.util.ArrayList<LearningContentLinksRequest.VocabularyLink> result = new java.util.ArrayList<>();
        for (var link : raw) {
            if (link == null || link.vocabularyId() == null || link.vocabularyId() <= 0) {
                throw new LearningException(LearningException.Kind.INVALID, "Vocabulary link ID không hợp lệ.");
            }
            if (!ids.add(link.vocabularyId())) {
                throw new LearningException(LearningException.Kind.CONFLICT, "Vocabulary bị liên kết trùng trong cùng bài học.");
            }
            String role = link.learningRole() == null ? "OPTIONAL" : link.learningRole().trim().toUpperCase(java.util.Locale.ROOT);
            if (!LEARNING_ROLES.contains(role)) {
                throw new LearningException(LearningException.Kind.INVALID, "Vai trò từ vựng không hợp lệ: " + role);
            }
            result.add(new LearningContentLinksRequest.VocabularyLink(
                    link.vocabularyId(), link.displayOrder(), role, Boolean.TRUE.equals(link.required())));
        }
        return List.copyOf(result);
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
