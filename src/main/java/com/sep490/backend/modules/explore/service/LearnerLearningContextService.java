package com.sep490.backend.modules.explore.service;

import lombok.RequiredArgsConstructor;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LearnerLearningContextService {
    private final JdbcTemplate jdbc;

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
                        "SELECT d.id,d.slug,d.name_vi nameVi,d.name_en nameEn,d.short_description_vi shortDescriptionVi,d.short_description_en shortDescriptionEn,d.image_url imageUrl,d.recommended_level recommendedLevel,d.topic FROM destination_lessons l JOIN destinations d ON d.id=l.destination_id WHERE l.lesson_id=? AND d.status='PUBLISHED' ORDER BY l.display_order,l.id",
                        lessonId));
        result.put(
                "culture",
                jdbc.queryForList(
                        "SELECT c.id,c.title,c.title_vi titleVi,c.title_en titleEn,c.summary,c.summary_vi summaryVi,c.summary_en summaryEn,c.cover_image coverImage,c.recommended_level recommendedLevel,c.topic FROM lesson_culture_articles l JOIN culture_articles c ON c.id=l.culture_article_id WHERE l.lesson_id=? AND c.status='PUBLISHED' ORDER BY l.display_order,l.id",
                        lessonId));
        return result;
    }

    public List<Map<String, Object>> lessonsForDestination(long destinationId) {
        return jdbc.queryForList(
                "SELECT l.id lessonId,l.title lessonTitle,c.id courseId,c.title courseTitle,c.level FROM destination_lessons x JOIN lessons l ON l.id=x.lesson_id JOIN courses c ON c.id=l.course_id WHERE x.destination_id=? AND l.published=TRUE AND c.status='PUBLISHED' ORDER BY x.display_order,x.id",
                destinationId);
    }

    public List<Map<String, Object>> lessonsForCulture(String cultureId) {
        return jdbc.queryForList(
                "SELECT l.id lessonId,l.title lessonTitle,c.id courseId,c.title courseTitle,c.level FROM lesson_culture_articles x JOIN lessons l ON l.id=x.lesson_id JOIN courses c ON c.id=l.course_id WHERE x.culture_article_id=? AND l.published=TRUE AND c.status='PUBLISHED' ORDER BY x.display_order,x.id",
                cultureId);
    }

    public List<Map<String, Object>> vocabularyForCulture(String cultureId) {
        return jdbc.queryForList(
                "SELECT DISTINCT v.id,v.word,v.pronunciation,v.part_of_speech partOfSpeech,v.cefr_level cefrLevel,v.topic,(SELECT COALESCE(m.definition_vi,m.translation_en,m.definition_en) FROM vocabulary_meanings m WHERE m.vocabulary_id=v.id ORDER BY m.display_order,m.id LIMIT 1) meaning FROM lesson_culture_articles lc JOIN lessons l ON l.id=lc.lesson_id JOIN courses c ON c.id=l.course_id JOIN lesson_vocabularies lv ON lv.lesson_id=l.id JOIN vocabularies v ON v.id=lv.vocabulary_id WHERE lc.culture_article_id=? AND l.published=TRUE AND c.status='PUBLISHED' AND v.status='PUBLISHED' ORDER BY v.word",
                cultureId);
    }

    public List<Map<String, Object>> lessonsForVocabulary(long vocabularyId) {
        return jdbc.queryForList(
                "SELECT l.id lessonId,l.title lessonTitle,c.id courseId,c.title courseTitle,c.level FROM lesson_vocabularies x JOIN lessons l ON l.id=x.lesson_id JOIN courses c ON c.id=l.course_id WHERE x.vocabulary_id=? AND l.published=TRUE AND c.status='PUBLISHED' ORDER BY x.display_order,x.id",
                vocabularyId);
    }
}
