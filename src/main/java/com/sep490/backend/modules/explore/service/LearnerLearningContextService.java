package com.sep490.backend.modules.explore.service;

import lombok.RequiredArgsConstructor;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Tìm nội dung liên quan giữa bài học, điểm đến, văn hóa và từ vựng.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LearnerLearningContextService {
    private final JdbcTemplate jdbc;

    /** Ngữ cảnh của bài học. */
    public Map<String, Object> forLesson(long lessonId) {
        var result = new LinkedHashMap<String, Object>();
        result.put(
                "vocabulary",
                jdbc.queryForList(
                        "SELECT v.id,v.word,v.pronunciation,v.part_of_speech partOfSpeech,v.cefr_level cefrLevel,v.topic,v.audio_url audioUrl,(SELECT COALESCE(m.definition_vi,m.translation_en,m.definition_en) FROM vocabulary_meanings m WHERE m.vocabulary_id=v.id ORDER BY m.display_order,m.id LIMIT 1) meaning FROM lesson_vocabularies l JOIN vocabularies v ON v.id=l.vocabulary_id WHERE l.lesson_id=? AND v.status='PUBLISHED' ORDER BY l.display_order,l.id",
                        lessonId));
        result.put(
                "destinations",
                jdbc.queryForList(
                        "SELECT d.id,d.slug,d.name_vi nameVi,d.name_en nameEn,d.short_description_vi shortDescriptionVi,d.short_description_en shortDescriptionEn,d.image_url imageUrl,d.region FROM destination_lessons l JOIN destinations d ON d.id=l.destination_id WHERE l.lesson_id=? AND d.status='PUBLISHED' ORDER BY l.display_order,l.id",
                        lessonId));
        result.put(
                "culture",
                jdbc.queryForList(
                        "SELECT c.id,c.title,c.title_vi titleVi,c.title_en titleEn,c.summary,c.summary_vi summaryVi,c.summary_en summaryEn,c.cover_image coverImage,c.recommended_level recommendedLevel,c.topic FROM lesson_culture_articles l JOIN culture_articles c ON c.id=l.culture_article_id WHERE l.lesson_id=? AND c.status='PUBLISHED' ORDER BY l.display_order,l.id",
                        lessonId));
        return result;
    }

    /** Bài học liên quan tới điểm đến. */
    public List<Map<String, Object>> lessonsForDestination(long destinationId) {
        return jdbc.queryForList(
                "SELECT l.id lessonId,l.title lessonTitle,c.id courseId,c.title courseTitle,c.level FROM destination_lessons x JOIN lessons l ON l.id=x.lesson_id JOIN courses c ON c.id=l.course_id WHERE x.destination_id=? AND l.published=TRUE AND c.status='PUBLISHED' ORDER BY x.display_order,x.id",
                destinationId);
    }

    /**
     * Tra ve danh sach khoa hoc da xuat ban duoc lien ket truc tiep voi dia diem.
     * Chi doc tu course_destinations de bao dam mot nguon du lieu chinh thuc duy nhat,
     * khong hien thi lai khoa hoc tu destination_lessons khi da bo lien ket o cap Course.
     */
    public List<Map<String, Object>> coursesForDestination(long destinationId) {
        String sql = "SELECT c.id courseId,c.code,c.slug,c.title,c.title_vi titleVi,"
                + "c.description,c.description_vi descriptionVi,"
                + "c.level,c.thumbnail_url thumbnailUrl,c.estimated_duration estimatedDuration,"
                + "(SELECT COUNT(*) FROM course_units cu WHERE cu.course_id=c.id AND cu.status='PUBLISHED') moduleCount,"
                + "(SELECT COUNT(*) FROM lessons l2 WHERE l2.course_id=c.id AND l2.published=TRUE) lessonCount "
                + "FROM course_destinations cd "
                + "JOIN destinations p ON p.id=cd.destination_id "
                + "JOIN courses c ON c.id=cd.course_id "
                + "WHERE cd.destination_id=? AND p.status='PUBLISHED' AND c.status='PUBLISHED' "
                + "ORDER BY cd.display_order ASC,c.id ASC";
        return jdbc.queryForList(sql, destinationId);
    }

    /** Bài học liên quan tới bài văn hóa. */
    public List<Map<String, Object>> lessonsForCulture(String cultureId) {
        return jdbc.queryForList(
                "SELECT l.id lessonId,l.title lessonTitle,c.id courseId,c.title courseTitle,c.level FROM lesson_culture_articles x JOIN lessons l ON l.id=x.lesson_id JOIN courses c ON c.id=l.course_id WHERE x.culture_article_id=? AND l.published=TRUE AND c.status='PUBLISHED' ORDER BY x.display_order,x.id",
                cultureId);
    }

    /** Tra ve danh sach khoa hoc da xuat ban cho bai van hoa (gop truc tiep va suy ra tu bai hoc, khong trung lap). */
    public List<Map<String, Object>> coursesForCulture(String cultureId) {
        return queryRelatedCourses(
                "course_culture_articles", "culture_article_id",
                "lesson_culture_articles", "culture_article_id",
                "culture_articles", cultureId);
    }

    /** Từ vựng của bài văn hóa. */
    public List<Map<String, Object>> vocabularyForCulture(String cultureId) {
        return jdbc.queryForList(
                "SELECT DISTINCT v.id,v.word,v.pronunciation,v.part_of_speech partOfSpeech,v.cefr_level cefrLevel,v.topic,(SELECT COALESCE(m.definition_vi,m.translation_en,m.definition_en) FROM vocabulary_meanings m WHERE m.vocabulary_id=v.id ORDER BY m.display_order,m.id LIMIT 1) meaning FROM lesson_culture_articles lc JOIN lessons l ON l.id=lc.lesson_id JOIN courses c ON c.id=l.course_id JOIN lesson_vocabularies lv ON lv.lesson_id=l.id JOIN vocabularies v ON v.id=lv.vocabulary_id WHERE lc.culture_article_id=? AND l.published=TRUE AND c.status='PUBLISHED' AND v.status='PUBLISHED' ORDER BY v.word",
                cultureId);
    }

    /** Bài học chứa từ vựng. */
    public List<Map<String, Object>> lessonsForVocabulary(long vocabularyId) {
        return jdbc.queryForList(
                "SELECT l.id lessonId,l.title lessonTitle,c.id courseId,c.title courseTitle,c.level FROM lesson_vocabularies x JOIN lessons l ON l.id=x.lesson_id JOIN courses c ON c.id=l.course_id WHERE x.vocabulary_id=? AND l.published=TRUE AND c.status='PUBLISHED' ORDER BY x.display_order,x.id",
                vocabularyId);
    }

    /** Tra ve danh sach khoa hoc da xuat ban cho tu vung (gop truc tiep va suy ra tu bai hoc, khong trung lap). */
    public List<Map<String, Object>> coursesForVocabulary(long vocabularyId) {
        return queryRelatedCourses(
                "course_vocabularies", "vocabulary_id",
                "lesson_vocabularies", "vocabulary_id",
                "vocabularies", vocabularyId);
    }

    private List<Map<String, Object>> queryRelatedCourses(
            String directTable,
            String targetColumn,
            String lessonTable,
            String lessonTargetColumn,
            String parentTable,
            Object targetId) {
        String sql = "SELECT c.id courseId,c.code,c.slug,c.title,c.title_vi titleVi,"
                + "c.description,c.description_vi descriptionVi,"
                + "c.level,c.thumbnail_url thumbnailUrl,c.estimated_duration estimatedDuration,"
                + "(SELECT COUNT(*) FROM course_units cu WHERE cu.course_id=c.id AND cu.status='PUBLISHED') moduleCount,"
                + "(SELECT COUNT(*) FROM lessons l2 WHERE l2.course_id=c.id AND l2.published=TRUE) lessonCount "
                + "FROM courses c "
                + "JOIN ("
                + "SELECT src.course_id,MIN(src.link_priority) link_priority,MIN(src.sort_order) sort_order FROM ("
                + "SELECT dc.course_id,0 AS link_priority,dc.display_order AS sort_order "
                + "FROM " + directTable + " dc "
                + "JOIN " + parentTable + " p ON p.id=dc." + targetColumn + " "
                + "WHERE dc." + targetColumn + "=? AND p.status='PUBLISHED' "
                + "UNION ALL "
                + "SELECT l.course_id,1 AS link_priority,ll.display_order AS sort_order "
                + "FROM " + lessonTable + " ll "
                + "JOIN " + parentTable + " p ON p.id=ll." + lessonTargetColumn + " "
                + "JOIN lessons l ON l.id=ll.lesson_id "
                + "WHERE ll." + lessonTargetColumn + "=? AND p.status='PUBLISHED' AND l.published=TRUE"
                + ") src GROUP BY src.course_id"
                + ") links ON links.course_id=c.id "
                + "WHERE c.status='PUBLISHED' "
                + "ORDER BY links.link_priority ASC,links.sort_order ASC,c.id ASC";
        return jdbc.queryForList(sql, targetId, targetId);
    }
}
