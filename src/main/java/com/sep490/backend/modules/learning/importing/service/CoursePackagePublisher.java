package com.sep490.backend.modules.learning.importing.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.modules.learning.authoring.dto.ContentRequests;
import com.sep490.backend.modules.learning.authoring.service.CourseContentService;
import com.sep490.backend.modules.learning.quiz.service.QuestionBankService;
import com.sep490.backend.modules.learning.quiz.service.QuizService;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Publishes trusted server-side course packages in dependency order using existing domain services:
 * Questions -> Quizzes & Final Assessment -> Activities -> Lessons -> Modules -> Course.
 */
@Service
@RequiredArgsConstructor
public class CoursePackagePublisher {
  private static final Logger log = LoggerFactory.getLogger(CoursePackagePublisher.class);
  private final ContentStore db;
  private final CourseContentService courses;
  private final QuizService quizzes;
  private final QuestionBankService questions;
  private final ObjectMapper json;

  public record Result(boolean published, List<String> blockers) {}

  public Result publishIfEligible(String packageName, long courseId, byte[] preparedWorkbook) throws Exception {
    List<String> blockers = findPublicationBlockers(courseId, preparedWorkbook);
    if (!blockers.isEmpty()) {
      log.warn("Course package {} (courseId={}) not published due to {} blocker(s): {}",
          packageName, courseId, blockers.size(), String.join("; ", blockers));
      return new Result(false, blockers);
    }

    // 1. Publish all non-archived questions attached to quizzes of this course
    for (var q : db.rows(
        "SELECT DISTINCT q.*, v.correct_answer_json, v.options_snapshot_json"
            + " FROM questions q"
            + " JOIN question_versions v ON v.question_id=q.id AND v.version_number=q.current_version"
            + " JOIN quiz_questions qq ON qq.question_id=q.id"
            + " JOIN quizzes z ON z.id=qq.quiz_id"
            + " WHERE z.course_id=? AND z.status<>'ARCHIVED' AND q.status='DRAFT'",
        courseId)) {
      long qid = id(q);
      questions.edit(qid, new ContentRequests.Question(
          str(q.get("questionType")),
          str(q.get("prompt")),
          nullable(q.get("explanation")),
          str(q.get("difficulty")),
          nullable(q.get("topic")),
          nullable(q.get("imageUrl")),
          nullable(q.get("audioUrl")),
          "PUBLISHED",
          db.json(q.get("correctAnswerJson")),
          db.json(q.get("optionsSnapshotJson")),
          nullable(q.get("promptVi")),
          nullable(q.get("explanationVi"))));
    }

    // 2. Publish all non-archived lesson quizzes & course Final Assessment, and ensure final_assessment_quiz_id is linked
    Long finalQuizId = null;
    for (var quiz : db.rows(
        "SELECT id, quiz_type, status FROM quizzes WHERE course_id=? AND status<>'ARCHIVED' ORDER BY id",
        courseId)) {
      long quizId = id(quiz);
      if (!"PUBLISHED".equals(quiz.get("status"))) {
        quizzes.status(quizId, "PUBLISHED");
      }
      if ("COURSE".equals(quiz.get("quizType")) && finalQuizId == null) {
        finalQuizId = quizId;
      }
    }
    var courseRow = db.one("SELECT status, final_assessment_quiz_id FROM courses WHERE id=?", courseId);
    if (finalQuizId != null && courseRow.get("finalAssessmentQuizId") == null) {
      courses.setFinalAssessment(courseId, finalQuizId);
    }

    // 3. Publish eligible non-archived DRAFT activities (optional illustration pendingMedia does not block TEXT/context activities)
    for (var act : db.rows(
        "SELECT a.id, a.activity_type, a.is_required, a.content_json"
            + " FROM lesson_activities a"
            + " JOIN lessons l ON l.id=a.lesson_id"
            + " WHERE l.course_id=? AND l.publication_status<>'ARCHIVED' AND a.status='DRAFT'",
        courseId)) {
      if (!isBrokenRequiredImageActivity(act)) {
        db.update("UPDATE lesson_activities SET status='PUBLISHED', updated_at=CURRENT_TIMESTAMP WHERE id=?", id(act));
      }
    }

    // 4. Publish all non-archived lessons via CourseContentService (validates required activities & quizzes)
    for (var lesson : db.rows(
        "SELECT id, publication_status, published FROM lessons WHERE course_id=? AND publication_status<>'ARCHIVED' ORDER BY lesson_order, id",
        courseId)) {
      if (!"PUBLISHED".equals(lesson.get("publicationStatus")) || !Boolean.TRUE.equals(lesson.get("published"))) {
        courses.lessonStatus(id(lesson), "PUBLISHED");
      }
    }

    // 5. Ensure all non-archived modules are PUBLISHED
    db.update(
        "UPDATE course_units SET status='PUBLISHED', updated_at=CURRENT_TIMESTAMP"
            + " WHERE course_id=? AND status='DRAFT'",
        courseId);

    // 6. Publish course via CourseContentService (validates at least one published lesson)
    if (!"PUBLISHED".equals(courseRow.get("status"))) {
      courses.status(courseId, "PUBLISHED");
    }

    log.info("Course package {} (courseId={}) automatically published.", packageName, courseId);
    return new Result(true, List.of());
  }

  public List<String> findPublicationBlockers(long courseId, byte[] preparedWorkbook) throws Exception {
    List<String> blockers = new ArrayList<>();

    // Check required IMAGE activities with missing imageUrl
    for (var act : db.rows(
        "SELECT a.id, l.code AS lesson_code, a.activity_type, a.is_required, a.content_json"
            + " FROM lesson_activities a"
            + " JOIN lessons l ON l.id=a.lesson_id"
            + " WHERE l.course_id=? AND l.publication_status<>'ARCHIVED' AND a.status<>'ARCHIVED'",
        courseId)) {
      if (isBrokenRequiredImageActivity(act)) {
        blockers.add("Required IMAGE activity missing resolved image: lesson=" + act.get("lessonCode") + ", activityId=" + id(act));
      }
    }

    // Check IMAGE_SELECTION questions that cannot be answered without images
    for (var q : db.rows(
        "SELECT DISTINCT q.id, q.question_type, q.image_url, v.options_snapshot_json"
            + " FROM questions q"
            + " JOIN question_versions v ON v.question_id=q.id AND v.version_number=q.current_version"
            + " JOIN quiz_questions qq ON qq.question_id=q.id"
            + " JOIN quizzes z ON z.id=qq.quiz_id"
            + " WHERE z.course_id=? AND z.status<>'ARCHIVED' AND q.status<>'ARCHIVED'"
            + " AND q.question_type='IMAGE_SELECTION'",
        courseId)) {
      String qImg = nullable(q.get("imageUrl"));
      boolean hasImage = qImg != null && !qImg.isBlank();
      if (!hasImage && q.get("optionsSnapshotJson") != null) {
        JsonNode opts = db.json(q.get("optionsSnapshotJson"));
        if (opts.isArray()) {
          for (JsonNode opt : opts) {
            if (!opt.path("imageUrl").asText("").isBlank()) {
              hasImage = true;
              break;
            }
          }
        }
      }
      if (!hasImage) {
        blockers.add("IMAGE_SELECTION question missing required image: questionId=" + id(q));
      }
    }

    // Verify workbook quizzes with isFinal=true exist in DB
    if (preparedWorkbook != null && preparedWorkbook.length > 0) {
      var book = CoursePackageWorkbookRows.read(preparedWorkbook, json);
      boolean expectsFinal = book.rows("QUIZZES").stream().anyMatch(r -> "true".equalsIgnoreCase(r.get("isFinal")));
      if (expectsFinal && db.count("SELECT count(*) FROM quizzes WHERE course_id=? AND quiz_type='COURSE' AND status<>'ARCHIVED'", courseId) == 0) {
        blockers.add("Course Final Assessment quiz missing for courseId=" + courseId);
      }
    }

    if (db.count("SELECT count(*) FROM lessons WHERE course_id=? AND publication_status<>'ARCHIVED'", courseId) == 0) {
      blockers.add("Course has no active lessons to publish: courseId=" + courseId);
    }

    return blockers;
  }

  private boolean isBrokenRequiredImageActivity(Map<String, Object> act) {
    if (!"IMAGE".equals(act.get("activityType")) || !Boolean.TRUE.equals(act.get("isRequired"))) {
      return false;
    }
    try {
      JsonNode content = json.readTree(Objects.toString(act.get("contentJson"), "{}"));
      return content.path("imageUrl").asText("").isBlank() || content.path("pendingMedia").asBoolean(false);
    } catch (Exception ex) {
      return true;
    }
  }

  private static long id(Map<String, Object> row) {
    return ((Number) row.get("id")).longValue();
  }

  private static String str(Object value) {
    return value == null ? "" : value.toString();
  }

  private static String nullable(Object value) {
    return value == null ? null : value.toString();
  }
}
