package com.sep490.backend.modules.explore.service;

import com.sep490.backend.common.exception.ContentException;
import com.sep490.backend.common.exception.LearningException;
import com.sep490.backend.common.security.LearnerPrincipal;
import com.sep490.backend.modules.explore.dto.request.CourseContentLinksRequest;
import com.sep490.backend.modules.explore.dto.request.LearningContentLinksRequest;
import com.sep490.backend.modules.explore.dto.request.RelatedCourseLinksRequest;
import com.sep490.backend.modules.explore.dto.response.CourseContentLinksResponse;
import com.sep490.backend.modules.explore.dto.response.LearningContentLinksResponse;
import com.sep490.backend.modules.explore.dto.response.RelatedCourseLinksResponse;
import com.sep490.backend.modules.learning.authoring.service.CourseReviewService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Nghiệp vụ liên kết nội dung học (xem và thay liên kết).
 */
@Service
@Transactional(readOnly = true)
public class LearningContentLinkService {
    private static final Set<String> LEARNING_ROLES =
            Set.of("NEW_WORD", "REVIEW_WORD", "CULTURE_TERM", "OPTIONAL");
    private final JdbcTemplate jdbc;
    private final CourseReviewService courseReview;

    @Autowired
    public LearningContentLinkService(JdbcTemplate jdbc, CourseReviewService courseReview) {
        this.jdbc = jdbc;
        this.courseReview = courseReview;
    }

    LearningContentLinkService(JdbcTemplate jdbc) {
        this(jdbc, null);
    }

    /** Liên kết của điểm đến. */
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

    /** Thay liên kết của điểm đến. */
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

    /** Liên kết của bài học. */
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

    /** Thay liên kết của bài học. */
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

    /** Doc cac lien ket noi dung cap khoa hoc (truc tiep + suy ra tu bai hoc). */
    public CourseContentLinksResponse findCourseLinks(long courseId, LearnerPrincipal principal) {
        requireExists("courses", courseId, "Khóa học");
        if (courseReview != null && principal != null) {
            courseReview.assertCanView(courseId, principal);
        }
        boolean editable = isCourseEditable(courseId, principal);

        var vocabularies = queryLinkedItems(
                "SELECT CAST(v.id AS CHAR) id,v.word title,v.word titleVi,v.cefr_level level,v.topic topic,v.status status,cv.display_order displayOrder "
                        + "FROM course_vocabularies cv JOIN vocabularies v ON v.id=cv.vocabulary_id "
                        + "WHERE cv.course_id=? ORDER BY cv.display_order,cv.id",
                courseId);
        var destinations = queryLinkedItems(
                "SELECT CAST(d.id AS CHAR) id,d.name_en title,d.name_vi titleVi,NULL level,NULL topic,d.status status,cd.display_order displayOrder "
                        + "FROM course_destinations cd JOIN destinations d ON d.id=cd.destination_id "
                        + "WHERE cd.course_id=? ORDER BY cd.display_order,cd.id",
                courseId);
        var cultureArticles = queryLinkedItems(
                "SELECT ca.id id,ca.title title,ca.title_vi titleVi,ca.recommended_level level,ca.topic topic,ca.status status,cc.display_order displayOrder "
                        + "FROM course_culture_articles cc JOIN culture_articles ca ON ca.id=cc.culture_article_id "
                        + "WHERE cc.course_id=? ORDER BY cc.display_order,cc.id",
                courseId);

        var inferredVocab = queryInferredItems(
                "SELECT CAST(v.id AS CHAR) id,v.word title,v.word titleVi,v.cefr_level level,v.topic topic,v.status status,"
                        + "COUNT(DISTINCT l.id) lessonCount,GROUP_CONCAT(DISTINCT l.title ORDER BY l.title SEPARATOR ', ') lessonTitles "
                        + "FROM lesson_vocabularies lv JOIN lessons l ON l.id=lv.lesson_id JOIN vocabularies v ON v.id=lv.vocabulary_id "
                        + "WHERE l.course_id=? GROUP BY v.id,v.word,v.cefr_level,v.topic,v.status ORDER BY v.word",
                courseId);
        var inferredDestinations = queryInferredItems(
                "SELECT CAST(d.id AS CHAR) id,d.name_en title,d.name_vi titleVi,NULL level,NULL topic,d.status status,"
                        + "COUNT(DISTINCT l.id) lessonCount,GROUP_CONCAT(DISTINCT l.title ORDER BY l.title SEPARATOR ', ') lessonTitles "
                        + "FROM destination_lessons dl JOIN lessons l ON l.id=dl.lesson_id JOIN destinations d ON d.id=dl.destination_id "
                        + "WHERE l.course_id=? GROUP BY d.id,d.name_en,d.name_vi,d.status ORDER BY d.id",
                courseId);
        var inferredCulture = queryInferredItems(
                "SELECT ca.id id,ca.title title,ca.title_vi titleVi,ca.recommended_level level,ca.topic topic,ca.status status,"
                        + "COUNT(DISTINCT l.id) lessonCount,GROUP_CONCAT(DISTINCT l.title ORDER BY l.title SEPARATOR ', ') lessonTitles "
                        + "FROM lesson_culture_articles lca JOIN lessons l ON l.id=lca.lesson_id JOIN culture_articles ca ON ca.id=lca.culture_article_id "
                        + "WHERE l.course_id=? GROUP BY ca.id,ca.title,ca.title_vi,ca.recommended_level,ca.topic,ca.status ORDER BY ca.title",
                courseId);

        return new CourseContentLinksResponse(
                courseId,
                editable,
                vocabularies.stream().map(item -> Long.valueOf(item.id())).toList(),
                destinations.stream().map(item -> Long.valueOf(item.id())).toList(),
                cultureArticles.stream().map(CourseContentLinksResponse.LinkedContentItem::id).toList(),
                vocabularies,
                destinations,
                cultureArticles,
                inferredVocab,
                inferredDestinations,
                inferredCulture);
    }

    /** Cap nhat toan bo lien ket cap khoa hoc (tu vung, dia diem, van hoa) trong mot transaction. */
    @Transactional
    public CourseContentLinksResponse replaceCourseLinks(
            long courseId, CourseContentLinksRequest request, LearnerPrincipal principal) {
        requireExists("courses", courseId, "Khóa học");
        requireCourseEditable(courseId, principal);
        requireNotArchived("courses", "status", courseId, "Khóa học");

        List<Long> vocabularyIds = requireUniqueLongs(request.vocabularyIds(), "Từ vựng bị liên kết trùng trong cùng khóa học.");
        List<Long> destinationIds = requireUniqueLongs(request.destinationIds(), "Địa điểm bị liên kết trùng trong cùng khóa học.");
        List<String> cultureIds = requireUniqueStrings(request.cultureArticleIds(), "Bài văn hóa bị liên kết trùng trong cùng khóa học.");

        requireAllLongIds("vocabularies", vocabularyIds, "Từ vựng");
        requireAllLongIds("destinations", destinationIds, "Địa điểm");
        requireAllStringIds("culture_articles", cultureIds, "Bài viết văn hóa");
        requireNotArchivedLongs("vocabularies", vocabularyIds, "Từ vựng");
        requireNotArchivedLongs("destinations", destinationIds, "Địa điểm");
        requireNotArchivedStrings("culture_articles", cultureIds, "Bài viết văn hóa");

        jdbc.update("DELETE FROM course_vocabularies WHERE course_id=?", courseId);
        jdbc.update("DELETE FROM course_destinations WHERE course_id=?", courseId);
        jdbc.update("DELETE FROM course_culture_articles WHERE course_id=?", courseId);

        for (int i = 0; i < vocabularyIds.size(); i++) {
            jdbc.update(
                    "INSERT INTO course_vocabularies(course_id,vocabulary_id,display_order) VALUES (?,?,?)",
                    courseId,
                    vocabularyIds.get(i),
                    i);
        }
        for (int i = 0; i < destinationIds.size(); i++) {
            jdbc.update(
                    "INSERT INTO course_destinations(course_id,destination_id,display_order) VALUES (?,?,?)",
                    courseId,
                    destinationIds.get(i),
                    i);
        }
        for (int i = 0; i < cultureIds.size(); i++) {
            jdbc.update(
                    "INSERT INTO course_culture_articles(course_id,culture_article_id,display_order) VALUES (?,?,?)",
                    courseId,
                    cultureIds.get(i),
                    i);
        }
        return findCourseLinks(courseId, principal);
    }

    /** Doc khoa hoc lien ket truc tiep cua mot dia diem (chi doc tu course_destinations). */
    public RelatedCourseLinksResponse findDestinationCourseLinks(
            long destinationId, LearnerPrincipal principal) {
        requireExists("destinations", destinationId, "Địa điểm");
        String status = queryStatus("destinations", destinationId);
        boolean editable = "DRAFT".equalsIgnoreCase(status);
        return buildTargetCourseResponse(
                "DESTINATION",
                String.valueOf(destinationId),
                editable,
                "course_destinations",
                "destination_id",
                null,
                null,
                destinationId);
    }

    /** Cap nhat danh sach khoa hoc lien ket truc tiep cho dia diem. */
    @Transactional
    public RelatedCourseLinksResponse replaceDestinationCourseLinks(
            long destinationId, RelatedCourseLinksRequest request, LearnerPrincipal principal) {
        requireExists("destinations", destinationId, "Địa điểm");
        requireNotArchived("destinations", "status", destinationId, "Địa điểm");
        String status = queryStatus("destinations", destinationId);
        if (!"DRAFT".equalsIgnoreCase(status)) {
            throw new LearningException(
                    LearningException.Kind.CONFLICT,
                    "Chỉ địa điểm ở trạng thái Bản nháp (DRAFT) mới được cập nhật khóa học liên kết.");
        }
        List<Long> courseIds = validateCourseIds(request.courseIds());
        jdbc.update("DELETE FROM course_destinations WHERE destination_id=?", destinationId);
        for (int i = 0; i < courseIds.size(); i++) {
            jdbc.update(
                    "INSERT INTO course_destinations(course_id,destination_id,display_order) VALUES (?,?,?)",
                    courseIds.get(i),
                    destinationId,
                    i);
        }
        return findDestinationCourseLinks(destinationId, principal);
    }

    /** Doc khoa hoc lien quan cua mot bai van hoa (truc tiep cap Course va suy ra tu Lesson). */
    public RelatedCourseLinksResponse findCultureCourseLinks(
            String cultureId, LearnerPrincipal principal) {
        requireStringExists("culture_articles", cultureId, "Bài viết văn hóa");
        boolean editable = isCultureEditable(cultureId, principal);
        return buildTargetCourseResponse(
                "CULTURE",
                cultureId,
                editable,
                "course_culture_articles",
                "culture_article_id",
                "lesson_culture_articles",
                "culture_article_id",
                cultureId);
    }

    /** Cap nhat danh sach khoa hoc lien ket truc tiep cho bai van hoa (giu nguyen quy tac duyet va quyen tac gia). */
    @Transactional
    public RelatedCourseLinksResponse replaceCultureCourseLinks(
            String cultureId, RelatedCourseLinksRequest request, LearnerPrincipal principal) {
        requireStringExists("culture_articles", cultureId, "Bài viết văn hóa");
        requireCultureEditable(cultureId, principal);
        List<Long> courseIds = validateCourseIds(request.courseIds());
        jdbc.update("DELETE FROM course_culture_articles WHERE culture_article_id=?", cultureId);
        for (int i = 0; i < courseIds.size(); i++) {
            jdbc.update(
                    "INSERT INTO course_culture_articles(course_id,culture_article_id,display_order) VALUES (?,?,?)",
                    courseIds.get(i),
                    cultureId,
                    i);
        }
        return findCultureCourseLinks(cultureId, principal);
    }

    /** Doc khoa hoc lien quan cua mot tu vung (truc tiep cap Course va suy ra tu Lesson). */
    public RelatedCourseLinksResponse findVocabularyCourseLinks(
            long vocabularyId, LearnerPrincipal principal) {
        requireExists("vocabularies", vocabularyId, "Từ vựng");
        String status = queryStatus("vocabularies", vocabularyId);
        boolean editable = "DRAFT".equalsIgnoreCase(status);
        return buildTargetCourseResponse(
                "VOCABULARY",
                String.valueOf(vocabularyId),
                editable,
                "course_vocabularies",
                "vocabulary_id",
                "lesson_vocabularies",
                "vocabulary_id",
                vocabularyId);
    }

    /** Cap nhat danh sach khoa hoc lien ket truc tiep cho tu vung o trang thai DRAFT. */
    @Transactional
    public RelatedCourseLinksResponse replaceVocabularyCourseLinks(
            long vocabularyId, RelatedCourseLinksRequest request, LearnerPrincipal principal) {
        requireExists("vocabularies", vocabularyId, "Từ vựng");
        requireNotArchived("vocabularies", "status", vocabularyId, "Từ vựng");
        String status = queryStatus("vocabularies", vocabularyId);
        if (!"DRAFT".equalsIgnoreCase(status)) {
            throw new LearningException(
                    LearningException.Kind.CONFLICT,
                    "Chỉ từ vựng ở trạng thái Bản nháp (DRAFT) mới được cập nhật khóa học liên kết.");
        }
        List<Long> courseIds = validateCourseIds(request.courseIds());
        jdbc.update("DELETE FROM course_vocabularies WHERE vocabulary_id=?", vocabularyId);
        for (int i = 0; i < courseIds.size(); i++) {
            jdbc.update(
                    "INSERT INTO course_vocabularies(course_id,vocabulary_id,display_order) VALUES (?,?,?)",
                    courseIds.get(i),
                    vocabularyId,
                    i);
        }
        return findVocabularyCourseLinks(vocabularyId, principal);
    }

    private RelatedCourseLinksResponse buildTargetCourseResponse(
            String targetType,
            String targetId,
            boolean editable,
            String directTable,
            String targetColumn,
            String lessonTable,
            String lessonTargetColumn,
            Object key) {
        String directSql = "SELECT c.id courseId,c.code,c.slug,c.title,c.title_vi titleVi,c.level,c.status,"
                + "c.thumbnail_url thumbnailUrl,c.estimated_duration estimatedDuration "
                + "FROM " + directTable + " x JOIN courses c ON c.id=x.course_id "
                + "WHERE x." + targetColumn + "=? ORDER BY x.display_order,x.id";
        List<RelatedCourseLinksResponse.CourseLinkSummary> directCourses =
                jdbc.query(
                        directSql,
                        (rs, row) ->
                                new RelatedCourseLinksResponse.CourseLinkSummary(
                                        rs.getLong("courseId"),
                                        rs.getString("code"),
                                        rs.getString("slug"),
                                        rs.getString("title"),
                                        rs.getString("titleVi"),
                                        rs.getString("level"),
                                        rs.getString("status"),
                                        rs.getString("thumbnailUrl"),
                                        (Integer) rs.getObject("estimatedDuration"),
                                        "DIRECT",
                                        0,
                                        null),
                        key);

        List<RelatedCourseLinksResponse.CourseLinkSummary> inferredCourses =
                (lessonTable == null || lessonTargetColumn == null)
                        ? List.of()
                        : jdbc.query(
                                "SELECT c.id courseId,c.code,c.slug,c.title,c.title_vi titleVi,c.level,c.status,"
                                        + "c.thumbnail_url thumbnailUrl,c.estimated_duration estimatedDuration,"
                                        + "COUNT(DISTINCT l.id) lessonCount,"
                                        + "GROUP_CONCAT(DISTINCT l.title ORDER BY l.title SEPARATOR ', ') lessonTitles "
                                        + "FROM " + lessonTable + " ll "
                                        + "JOIN lessons l ON l.id=ll.lesson_id "
                                        + "JOIN courses c ON c.id=l.course_id "
                                        + "WHERE ll." + lessonTargetColumn + "=? "
                                        + "GROUP BY c.id,c.code,c.slug,c.title,c.title_vi,c.level,c.status,c.thumbnail_url,c.estimated_duration "
                                        + "ORDER BY c.id",
                                (rs, row) ->
                                        new RelatedCourseLinksResponse.CourseLinkSummary(
                                                rs.getLong("courseId"),
                                                rs.getString("code"),
                                                rs.getString("slug"),
                                                rs.getString("title"),
                                                rs.getString("titleVi"),
                                                rs.getString("level"),
                                                rs.getString("status"),
                                                rs.getString("thumbnailUrl"),
                                                (Integer) rs.getObject("estimatedDuration"),
                                                "LESSON_INFERRED",
                                                rs.getInt("lessonCount"),
                                                rs.getString("lessonTitles")),
                                key);

        List<Long> courseIds =
                directCourses.stream()
                        .map(RelatedCourseLinksResponse.CourseLinkSummary::courseId)
                        .toList();
        return new RelatedCourseLinksResponse(
                targetType, targetId, editable, courseIds, directCourses, inferredCourses);
    }

    private List<CourseContentLinksResponse.LinkedContentItem> queryLinkedItems(
            String sql, long courseId) {
        return jdbc.query(
                sql,
                (rs, row) ->
                        new CourseContentLinksResponse.LinkedContentItem(
                                rs.getString("id"),
                                rs.getString("title"),
                                rs.getString("titleVi"),
                                rs.getString("level"),
                                rs.getString("topic"),
                                rs.getString("status"),
                                rs.getInt("displayOrder")),
                courseId);
    }

    private List<CourseContentLinksResponse.InferredContentItem> queryInferredItems(
            String sql, long courseId) {
        return jdbc.query(
                sql,
                (rs, row) ->
                        new CourseContentLinksResponse.InferredContentItem(
                                rs.getString("id"),
                                rs.getString("title"),
                                rs.getString("titleVi"),
                                rs.getString("level"),
                                rs.getString("topic"),
                                rs.getString("status"),
                                rs.getInt("lessonCount"),
                                rs.getString("lessonTitles")),
                courseId);
    }

    private List<Long> validateCourseIds(List<Long> rawCourseIds) {
        List<Long> courseIds =
                requireUniqueLongs(rawCourseIds, "Khóa học bị liên kết trùng.");
        requireAllLongIds("courses", courseIds, "Khóa học");
        requireNotArchivedLongs("courses", courseIds, "Khóa học");
        return courseIds;
    }

    private boolean isCourseEditable(long courseId, LearnerPrincipal principal) {
        if (principal != null && "ADMIN".equals(principal.role())) {
            return false;
        }
        var rows = jdbc.queryForList("SELECT status,created_by FROM courses WHERE id=?", courseId);
        if (rows.isEmpty()) return false;
        Object statusObj = rows.getFirst().get("status");
        String status = statusObj == null ? "" : statusObj.toString();
        if (!"DRAFT".equalsIgnoreCase(status) && !"REJECTED".equalsIgnoreCase(status)) {
            return false;
        }
        if (principal == null) return true;
        Object createdByObj = rows.getFirst().get("created_by");
        return createdByObj instanceof Number n && n.longValue() == principal.id();
    }

    private void requireCourseEditable(long courseId, LearnerPrincipal principal) {
        if (courseReview != null && principal != null) {
            courseReview.assertCanEdit(courseId, principal);
            return;
        }
        if (!isCourseEditable(courseId, principal)) {
            throw new LearningException(
                    LearningException.Kind.CONFLICT,
                    "Chỉ khóa học ở trạng thái Bản nháp (DRAFT) hoặc Cần chỉnh sửa (REJECTED) mới được cập nhật liên kết.");
        }
    }

    private boolean isCultureEditable(String cultureId, LearnerPrincipal principal) {
        var rows = jdbc.queryForList("SELECT status,created_by FROM culture_articles WHERE id=?", cultureId);
        if (rows.isEmpty()) return false;
        Object statusObj = rows.getFirst().get("status");
        String status = statusObj == null ? "" : statusObj.toString();
        if (!"DRAFT".equalsIgnoreCase(status) && !"REJECTED".equalsIgnoreCase(status)) {
            return false;
        }
        if (principal == null) return true;
        if ("ADMIN".equals(principal.role())) return false;
        Object createdByObj = rows.getFirst().get("created_by");
        return createdByObj == null
                || (createdByObj instanceof Number n && Objects.equals(n.longValue(), principal.id()));
    }

    private void requireCultureEditable(String cultureId, LearnerPrincipal principal) {
        var rows = jdbc.queryForList("SELECT status,created_by FROM culture_articles WHERE id=?", cultureId);
        if (rows.isEmpty()) throw LearningException.notFound("Bài viết văn hóa");
        Object statusObj = rows.getFirst().get("status");
        String status = statusObj == null ? "" : statusObj.toString();
        if ("ARCHIVED".equalsIgnoreCase(status)
                || (!"DRAFT".equalsIgnoreCase(status) && !"REJECTED".equalsIgnoreCase(status))) {
            throw ContentException.conflict(
                    "CULTURE_NOT_EDITABLE",
                    "Chỉ bài viết Bản nháp (DRAFT) hoặc Cần chỉnh sửa (REJECTED) mới được cập nhật khóa học liên kết.");
        }
        if (principal != null) {
            if ("ADMIN".equals(principal.role())) {
                throw ContentException.forbidden(
                        "CULTURE_REVIEW_ONLY",
                        "Admin chỉ kiểm duyệt nội dung văn hóa, không chỉnh sửa trực tiếp.");
            }
            Object createdByObj = rows.getFirst().get("created_by");
            if (createdByObj instanceof Number n && !Objects.equals(n.longValue(), principal.id())) {
                throw ContentException.forbidden(
                        "CULTURE_NOT_OWNED",
                        "Bạn chỉ có thể cập nhật liên kết cho bài viết văn hóa do mình tạo.");
            }
        }
    }

    private String queryStatus(String table, long id) {
        return jdbc.queryForObject("SELECT status FROM " + table + " WHERE id=?", String.class, id);
    }

    private void requireStringExists(String table, String id, String label) {
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM " + table + " WHERE id=?", Long.class, id);
        if (count == null || count == 0) throw LearningException.notFound(label);
    }

    private static List<Long> requireUniqueLongs(List<Long> values, String duplicateMessage) {
        if (values == null) return List.of();
        Set<Long> seen = new HashSet<>();
        for (Long v : values) {
            if (v == null || v <= 0) {
                throw new LearningException(LearningException.Kind.INVALID, "ID liên kết không hợp lệ.");
            }
            if (!seen.add(v)) {
                throw new LearningException(LearningException.Kind.CONFLICT, duplicateMessage);
            }
        }
        return List.copyOf(values);
    }

    private static List<String> requireUniqueStrings(List<String> values, String duplicateMessage) {
        if (values == null) return List.of();
        Set<String> seen = new HashSet<>();
        for (String v : values) {
            if (v == null || v.isBlank()) {
                throw new LearningException(LearningException.Kind.INVALID, "ID liên kết không hợp lệ.");
            }
            String normalized = v.trim();
            if (!seen.add(normalized)) {
                throw new LearningException(LearningException.Kind.CONFLICT, duplicateMessage);
            }
        }
        return values.stream().map(String::trim).toList();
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
