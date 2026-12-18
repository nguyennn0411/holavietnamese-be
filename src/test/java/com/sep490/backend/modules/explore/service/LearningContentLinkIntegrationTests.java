package com.sep490.backend.modules.explore.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sep490.backend.common.exception.LearningException;
import com.sep490.backend.modules.explore.dto.request.LearningContentLinksRequest;
import com.sep490.backend.modules.explore.dto.response.LearningContentLinksResponse;
import com.sep490.backend.support.ContentApiTestSupport;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

/**
 * Kiểm thử liên kết bài học với từ vựng, văn hóa, điểm đến trên database.
 * Loại kiểm thử: Integration Test. Bao gồm thứ tự liên kết, giữ dữ liệu khi lỗi,
 * quyền API và nội dung/khóa học hiển thị cho học viên.
 */
class LearningContentLinkIntegrationTests extends ContentApiTestSupport {
    @Autowired LearningContentLinkService links;
    @Autowired LearnerLearningContextService learnerContext;

    // Trường hợp: Bài học liên kết hai từ, hai bài văn hóa và hai điểm đến theo thứ tự yêu cầu.
    // Mong đợi: Dữ liệu trả về giữ thứ tự, vai trò học từ và quan hệ MAIN_CONTEXT trong database.
    @Test
    void savesAndReadsAllLessonContextsInRequestOrder() {
        long lesson = lesson(true, "DRAFT");
        long firstWord = vocabulary("PUBLISHED");
        long secondWord = vocabulary("PUBLISHED");
        String firstCulture = culture("PUBLISHED");
        String secondCulture = culture("PUBLISHED");
        long firstDestination = destination("PUBLISHED");
        long secondDestination = destination("PUBLISHED");

        var saved = links.replaceLessonLinks(
                lesson,
                request(
                        List.of(
                                new LearningContentLinksRequest.VocabularyLink(secondWord, 0, "NEW_WORD", true),
                                new LearningContentLinksRequest.VocabularyLink(firstWord, 1, "REVIEW_WORD", false)),
                        List.of(secondCulture, firstCulture),
                        List.of(secondDestination, firstDestination)));

        assertThat(saved.vocabularyIds()).containsExactly(secondWord, firstWord);
        assertThat(saved.cultureArticleIds()).containsExactly(secondCulture, firstCulture);
        assertThat(saved.destinationIds()).containsExactly(secondDestination, firstDestination);
        assertThat(saved.vocabularyLinks())
                .extracting(LearningContentLinksResponse.VocabularyLink::learningRole)
                .containsExactly("NEW_WORD", "REVIEW_WORD");
        assertThat(jdbc.queryForList(
                        "SELECT relation_type FROM destination_lessons WHERE lesson_id=? ORDER BY display_order",
                        String.class,
                        lesson))
                .containsExactly("MAIN_CONTEXT", "MAIN_CONTEXT");
    }

    // Trường hợp: Thay liên kết đã lưu bằng từ vựng có ID không tồn tại.
    // Mong đợi: Báo NOT_FOUND và giữ nguyên liên kết từ cùng điểm đến cũ trong database.
    @Test
    void invalidReferenceLeavesExistingLinksUntouched() {
        long lesson = lesson(true, "DRAFT");
        long word = vocabulary("PUBLISHED");
        long destination = destination("PUBLISHED");
        links.replaceLessonLinks(
                lesson,
                request(
                        List.of(new LearningContentLinksRequest.VocabularyLink(word, 0, "NEW_WORD", true)),
                        List.of(),
                        List.of(destination)));

        assertThatThrownBy(() -> links.replaceLessonLinks(
                        lesson,
                        request(
                                List.of(new LearningContentLinksRequest.VocabularyLink(Long.MAX_VALUE, 0, "NEW_WORD", true)),
                                List.of(),
                                List.of(destination))))
                .isInstanceOfSatisfying(
                        LearningException.class,
                        error -> assertThat(error.kind()).isEqualTo(LearningException.Kind.NOT_FOUND));

        assertThat(jdbc.queryForList(
                        "SELECT vocabulary_id FROM lesson_vocabularies WHERE lesson_id=?",
                        Long.class,
                        lesson))
                .containsExactly(word);
        assertThat(jdbc.queryForList(
                        "SELECT destination_id FROM destination_lessons WHERE lesson_id=?",
                        Long.class,
                        lesson))
                .containsExactly(destination);
    }

    // Trường hợp: Bài học liên kết cả mục PUBLISHED và DRAFT của ba loại nội dung.
    // Mong đợi: Ngữ cảnh học viên chỉ trả từ, bài văn hóa và điểm đến đã xuất bản.
    @Test
    void learnerContextHidesEveryUnpublishedLinkedResource() {
        long lesson = lesson(true, "DRAFT");
        long publishedWord = vocabulary("PUBLISHED");
        long draftWord = vocabulary("DRAFT");
        String publishedCulture = culture("PUBLISHED");
        String draftCulture = culture("DRAFT");
        long publishedDestination = destination("PUBLISHED");
        long draftDestination = destination("DRAFT");
        links.replaceLessonLinks(
                lesson,
                request(
                        List.of(
                                new LearningContentLinksRequest.VocabularyLink(publishedWord, 0, "NEW_WORD", true),
                                new LearningContentLinksRequest.VocabularyLink(draftWord, 1, "OPTIONAL", false)),
                        List.of(publishedCulture, draftCulture),
                        List.of(publishedDestination, draftDestination)));

        Map<String, Object> result = learnerContext.forLesson(lesson);

        assertThat(rows(result, "vocabulary")).extracting(row -> ((Number) row.get("id")).longValue())
                .containsExactly(publishedWord);
        assertThat(rows(result, "culture")).extracting(row -> row.get("id"))
                .containsExactly(publishedCulture);
        assertThat(rows(result, "destinations")).extracting(row -> ((Number) row.get("id")).longValue())
                .containsExactly(publishedDestination);
    }

    // Trường hợp: LEARNER và CONTENT_CREATOR gọi API thay liên kết bài học.
    // Mong đợi: LEARNER nhận 403; CONTENT_CREATOR nhận 200.
    @Test
    void onlyContentCreatorCanReplaceLinksThroughContentApi() throws Exception {
        long lesson = lesson(true, "DRAFT");
        String emptyPayload = """
                {"lessonIds":[],"vocabularyIds":[],"cultureArticleIds":[],"vocabularyLinks":[],"destinationIds":[]}
                """;

        mvc.perform(put("/api/content/learning-content-links/lessons/{id}", lesson)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(emptyPayload)
                        .with(csrf())
                        .with(user("learner").roles("LEARNER")))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/content/learning-content-links/lessons/{id}", lesson)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(emptyPayload)
                        .with(csrf())
                        .with(user("creator").roles("CONTENT_CREATOR")))
                .andExpect(status().isOk());
    }

    // Trường hợp: Một nội dung liên kết cùng khóa học qua hai bài học và bảng liên kết trực tiếp.
    // Mong đợi: Mỗi nội dung chỉ trả một khóa học đã xuất bản; khóa DRAFT bị ẩn,
    // xóa liên kết điểm đến trực tiếp thì khóa không còn trong kết quả điểm đến dù bài học vẫn liên kết.
    @Test
    void coursesForContentDeduplicateDirectAndMultipleLessonLinksAndFilterUnpublished() {
        String key = UUID.randomUUID().toString();
        jdbc.update(
                "INSERT INTO courses(code,slug,title,description,level,estimated_duration,status) VALUES(?,?,?,?,'C2',90,'PUBLISHED')",
                "COURSE-" + key,
                "course-" + key,
                "Rhetoric Course " + key,
                "Published course");
        long courseId = jdbc.queryForObject("SELECT id FROM courses WHERE code=?", Long.class, "COURSE-" + key);
        jdbc.update(
                "INSERT INTO lessons(course_id,title,description,lesson_order,content,estimated_duration,published,publication_status) VALUES(?,?,?,1,'{}',10,TRUE,'PUBLISHED')",
                courseId, "Write a speech " + key, "Lesson 1");
        long lessonOne = jdbc.queryForObject("SELECT id FROM lessons WHERE course_id=? AND lesson_order=1", Long.class, courseId);
        jdbc.update(
                "INSERT INTO lessons(course_id,title,description,lesson_order,content,estimated_duration,published,publication_status) VALUES(?,?,?,2,'{}',10,TRUE,'PUBLISHED')",
                courseId, "Negotiate a partnership " + key, "Lesson 2");
        long lessonTwo = jdbc.queryForObject("SELECT id FROM lessons WHERE course_id=? AND lesson_order=2", Long.class, courseId);

        long wordId = vocabulary("PUBLISHED");
        String cultureId = culture("PUBLISHED");
        long destinationId = destination("PUBLISHED");

        links.replaceLessonLinks(lessonOne, request(
                List.of(new LearningContentLinksRequest.VocabularyLink(wordId, 0, "NEW_WORD", true)),
                List.of(cultureId),
                List.of(destinationId)));
        links.replaceLessonLinks(lessonTwo, request(
                List.of(new LearningContentLinksRequest.VocabularyLink(wordId, 0, "REVIEW_WORD", false)),
                List.of(cultureId),
                List.of(destinationId)));
        jdbc.update("INSERT INTO course_vocabularies(course_id,vocabulary_id,display_order) VALUES(?,?,0)", courseId, wordId);
        jdbc.update("INSERT INTO course_destinations(course_id,destination_id,display_order) VALUES(?,?,0)", courseId, destinationId);
        jdbc.update("INSERT INTO course_culture_articles(course_id,culture_article_id,display_order) VALUES(?,?,0)", courseId, cultureId);

        assertThat(learnerContext.coursesForVocabulary(wordId)).hasSize(1)
                .extracting(row -> ((Number) row.get("courseId")).longValue()).containsExactly(courseId);
        assertThat(learnerContext.coursesForDestination(destinationId)).hasSize(1)
                .extracting(row -> ((Number) row.get("courseId")).longValue()).containsExactly(courseId);
        assertThat(learnerContext.coursesForCulture(cultureId)).hasSize(1)
                .extracting(row -> ((Number) row.get("courseId")).longValue()).containsExactly(courseId);

        jdbc.update("UPDATE courses SET status='DRAFT' WHERE id=?", courseId);
        assertThat(learnerContext.coursesForVocabulary(wordId)).isEmpty();
        assertThat(learnerContext.coursesForDestination(destinationId)).isEmpty();
        assertThat(learnerContext.coursesForCulture(cultureId)).isEmpty();

        // Bo lien ket course_destinations nhung van giu nguyen destination_lessons: Learner khong con thay Course nua.
        jdbc.update("UPDATE courses SET status='PUBLISHED' WHERE id=?", courseId);
        jdbc.update("DELETE FROM course_destinations WHERE destination_id=? AND course_id=?", destinationId, courseId);
        assertThat(learnerContext.coursesForDestination(destinationId)).isEmpty();
        assertThat(learnerContext.lessonsForDestination(destinationId)).hasSize(2);
    }

    private LearningContentLinksRequest request(
            List<LearningContentLinksRequest.VocabularyLink> vocabulary,
            List<String> culture,
            List<Long> destinations) {
        return new LearningContentLinksRequest(
                List.of(),
                vocabulary.stream().map(LearningContentLinksRequest.VocabularyLink::vocabularyId).toList(),
                culture,
                vocabulary,
                destinations);
    }

    private long lesson(boolean published, String publicationStatus) {
        String key = UUID.randomUUID().toString();
        jdbc.update(
                "INSERT INTO courses(code,slug,title,description,level,estimated_duration,status) VALUES(?,?,?,?, 'A2',30,'PUBLISHED')",
                "CTX-" + key,
                "ctx-" + key,
                "Context course " + key,
                "Integration test course");
        long course = jdbc.queryForObject("SELECT id FROM courses WHERE code=?", Long.class, "CTX-" + key);
        jdbc.update(
                "INSERT INTO lessons(course_id,title,description,lesson_order,content,estimated_duration,published,publication_status) VALUES(?,?,?,1,'{}',10,?,?)",
                course,
                "Context lesson " + key,
                "Integration test lesson",
                published,
                publicationStatus);
        return jdbc.queryForObject(
                "SELECT id FROM lessons WHERE course_id=? AND lesson_order=1", Long.class, course);
    }

    private long vocabulary(String status) {
        String word = "context-" + UUID.randomUUID();
        jdbc.update(
                "INSERT INTO vocabularies(word,search_word,part_of_speech,cefr_level,topic,status) VALUES(?,?,'noun','A2','CULTURE',?)",
                word,
                word,
                status);
        return jdbc.queryForObject("SELECT id FROM vocabularies WHERE word=?", Long.class, word);
    }

    private String culture(String status) {
        String id = "context-" + UUID.randomUUID();
        jdbc.update(
                "INSERT INTO culture_articles(id,title,status,is_featured,views,recommended_level,topic) VALUES(?,'Context culture',?,FALSE,0,'A2','CULTURE')",
                id,
                status);
        return id;
    }

    private long destination(String status) {
        String slug = "context-" + UUID.randomUUID();
        jdbc.update(
                "INSERT INTO destinations(name_vi,name_en,slug,region,status,recommended_level,topic) VALUES('Địa điểm','Destination',?,'NORTH',?,'A2','CULTURE')",
                slug,
                status);
        return jdbc.queryForObject("SELECT id FROM destinations WHERE slug=?", Long.class, slug);
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> rows(Map<String, Object> result, String key) {
        return (List<Map<String, Object>>) result.get(key);
    }
}
