/**
 * Tự xuất bản khóa học từ gói khi đủ điều kiện.
 */
package com.sep490.backend.modules.learning.importing.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.modules.learning.authoring.dto.ContentRequests;
import com.sep490.backend.modules.learning.authoring.service.CourseContentService;
import com.sep490.backend.modules.learning.authoring.service.CourseReviewService;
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
  private final CourseReviewService review;
  private final CoursePackageEntityMap identities;
  private final QuizService quizzes;
  private final QuestionBankService questions;
  private final ObjectMapper json;

  /** Kết quả (đã xuất bản, lý do chặn). */
  public record Result(boolean published, List<String> blockers) {}

  /** Xuất bản nếu đủ điều kiện. */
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
    Long finalQuizId = finalQuizId(packageName, courseId, preparedWorkbook);
    if (finalQuizId != null) repairFinalLesson(packageName, finalQuizId, preparedWorkbook);
    for (var quiz : db.rows(
        "SELECT id, quiz_type, status FROM quizzes WHERE course_id=? AND status<>'ARCHIVED' ORDER BY id",
        courseId)) {
      long quizId = id(quiz);
      if (!"PUBLISHED".equals(quiz.get("status"))) {
        quizzes.status(quizId, "PUBLISHED");
      }
    }
    var courseRow = db.one("SELECT status, final_assessment_quiz_id FROM courses WHERE id=?", courseId);
    if (finalQuizId != null && !Objects.equals(courseRow.get("finalAssessmentQuizId"), finalQuizId)) {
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

    List<String> readiness = new ArrayList<>(review.readiness(courseId));
    if (finalQuizId != null) readiness.addAll(finalAssessmentBlockers(packageName, courseId, finalQuizId, preparedWorkbook));
    if (!readiness.isEmpty()) {
      log.warn("Course package {} (courseId={}) publication readiness failed: {}", packageName, courseId, String.join("; ", readiness));
      return new Result(false, readiness);
    }
    // Publish only after Course Studio readiness and package-specific Final Assessment checks pass.
    if (!"PUBLISHED".equals(courseRow.get("status"))) {
      courses.status(courseId, "PUBLISHED");
    }
    log.info("Course package {} (courseId={}) automatically published.", packageName, courseId);
    return new Result(true, List.of());
  }

  Long finalQuizId(String packageName, long courseId, byte[] workbook) throws Exception {
    if (workbook == null) return null;
    var book = CoursePackageWorkbookRows.read(workbook, json);
    var finals = book.rows("QUIZZES").stream().filter(r -> "true".equalsIgnoreCase(r.get("isFinal"))).toList();
    if (finals.size() != 1) throw new IllegalStateException("Expected exactly one Final Assessment in package " + packageName);
    String key = finals.getFirst().get("quizKey");
    var mapped = identities.entities(packageName, "QUIZ").get(key);
    if (mapped == null) throw new IllegalStateException("Final Assessment identity missing: " + key);
    var quiz = db.one("SELECT course_id,quiz_type FROM quizzes WHERE id=?", mapped.id());
    if (!"COURSE".equals(quiz.get("quizType")) || ((Number) quiz.get("courseId")).longValue() != courseId)
      throw new IllegalStateException("Final Assessment belongs to another course: " + key);
    return mapped.id();
  }

  void repairFinalLesson(String packageName, long finalQuizId, byte[] workbook) throws Exception {
    var book = CoursePackageWorkbookRows.read(workbook, json);
    var finalRow = book.rows("QUIZZES").stream()
        .filter(r -> "true".equalsIgnoreCase(r.get("isFinal"))).findFirst().orElseThrow();
    var lesson = identities.entities(packageName, "LESSON").get(finalRow.get("lessonKey"));
    if (lesson == null) throw new IllegalStateException("Final Assessment lesson identity missing: " + finalRow.get("lessonKey"));
    var current = db.one("SELECT * FROM quizzes WHERE id=?", finalQuizId);
    Long currentLesson = current.get("lessonId") == null ? null : ((Number) current.get("lessonId")).longValue();
    if (Objects.equals(currentLesson, lesson.id())) return;
    if (currentLesson != null) throw new IllegalStateException("Final Assessment attached to unexpected lesson: " + finalQuizId);
    if (db.count("SELECT count(*) FROM quiz_attempts WHERE quiz_id=?", finalQuizId) > 0) {
      log.info("Final Assessment {} retains legacy null lesson because attempts exist; published activity supplies lesson association", finalQuizId);
      return;
    }
    quizzes.edit(finalQuizId, new ContentRequests.Quiz(str(current.get("title")), nullable(current.get("description")),
        "COURSE", ((Number) current.get("courseId")).longValue(), lesson.id(),
        new java.math.BigDecimal(current.get("passingScore").toString()),
        current.get("timeLimitMinutes") == null ? null : ((Number) current.get("timeLimitMinutes")).intValue(),
        null,
        Boolean.TRUE.equals(current.get("randomizeQuestions")), nullable(current.get("titleVi")), nullable(current.get("descriptionVi"))));
  }

  private List<String> finalAssessmentBlockers(String packageName, long courseId, long quizId, byte[] workbook) throws Exception {
    var book = CoursePackageWorkbookRows.read(workbook, json);
    var finalRow = book.rows("QUIZZES").stream()
        .filter(r -> "true".equalsIgnoreCase(r.get("isFinal"))).findFirst().orElseThrow();
    var lesson = identities.entities(packageName, "LESSON").get(finalRow.get("lessonKey"));
    List<String> blockers = new ArrayList<>();
    long expected = book.rows("QUESTIONS").stream().filter(r -> finalRow.get("quizKey").equals(r.get("quizKey"))).count();
    long actual = db.count("SELECT count(*) FROM quiz_questions WHERE quiz_id=?", quizId);
    if (expected != actual) blockers.add("Final Assessment question count mismatch: expected=" + expected + ", actual=" + actual);
    if (lesson == null || db.count("SELECT count(*) FROM lesson_activities a JOIN lessons l ON l.id=a.lesson_id"
        + " WHERE a.quiz_id=? AND a.activity_type='QUIZ' AND a.status='PUBLISHED'"
        + " AND a.lesson_id=? AND l.course_id=? AND l.published=true AND l.publication_status='PUBLISHED'"
        + " AND a.order_index=(SELECT MAX(x.order_index) FROM lesson_activities x WHERE x.lesson_id=l.id AND x.status<>'ARCHIVED')",
        quizId, lesson == null ? -1L : lesson.id(), courseId) != 1) {
      blockers.add("Final Assessment must be a published QUIZ activity at the end of its published lesson");
    }
    return blockers;
  }

  /** Tìm lý do chưa thể xuất bản. */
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
