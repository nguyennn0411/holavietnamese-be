package com.sep490.backend.modules.learning.path.service;

import static com.sep490.backend.modules.learning.shared.repository.ContentStore.id;

import com.fasterxml.jackson.databind.JsonNode;
import com.sep490.backend.common.exception.ContentException;
import com.sep490.backend.common.notification.NotificationMessage;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.common.notification.NotificationType;
import com.sep490.backend.modules.learning.path.dto.LearningPathRequests;
import com.sep490.backend.modules.learning.quiz.service.QuestionScoring;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LearningPathAssessmentService {
  private static final int PASS_PERCENT = 70;
  public static final int MAX_QUESTIONS = 24;

  private final ContentStore db;
  private final LearningPathService paths;
  private final QuestionScoring scoring;
  private final NotificationPort notifications;

  public Map<String, Object> me(long user) {
    return withAssessment(user, paths.me(user));
  }

  public Map<String, Object> withAssessment(long user, Map<String, Object> path) {
    var context = context(path);
    var assessment = currentAssessment(user, context);
    String status = status(user, context, assessment);
    var summary = new LinkedHashMap<String, Object>();
    summary.put("status", status);
    summary.put("revision", context.revision());
    summary.put("passingScore", PASS_PERCENT);
    if (assessment.get("scorePercent") != null) {
      summary.put("score", assessment.get("scorePercent"));
      summary.put("review", db.json(assessment.get("reviewJson")));
    }
    if ("COMPLETED".equals(status)) {
      summary.put("completedAt", assessment.get("completedAt"));
      var next = paths.nextLevelRecommendation(user, (String) assessment.get("assessedLevel"), context.courseIds());
      summary.put("nextLevel", next.get("level"));
      summary.put("nextCourses", next.get("recommendedPath"));
    }
    var trial = db.rows("SELECT correct_answers,total_questions FROM learner_trial_results WHERE user_id=?", user);
    if (!trial.isEmpty()) path.put("trialResult", trial.getFirst());
    path.put("pathStatus", "COMPLETED".equals(status) ? "COMPLETED"
        : context.courseIds().isEmpty() ? "NOT_STARTED" : "IN_PROGRESS");
    path.put("finalAssessment", summary);
    return path;
  }

  @Transactional
  public Map<String, Object> start(long user, long revision) {
    var context = lockedContext(user, revision);
    var assessment = currentAssessment(user, context);
    if ("COMPLETED".equals(assessment.get("status"))) throw assessmentClosed();
    requireCompletedLessons(user, context);
    if ("IN_PROGRESS".equals(assessment.get("status"))) return attempt(assessment);

    var questions = questionSet(context.courseIds());
    if (questions.isEmpty()) {
      throw ContentException.conflict("PATH_ASSESSMENT_UNAVAILABLE", "Every course on this path needs published assessment questions.");
    }
    var assessedLevel = paths.assessedLevel(context.courses());
    String snapshot = db.encode(questions.stream().map(this::snapshot).toList());
    db.update("""
        INSERT INTO learning_path_assessments(user_id,path_revision,attempt_number,status,questions_json,assessed_level)
        VALUES(?,?,1,'IN_PROGRESS',?,?) ON DUPLICATE KEY UPDATE
        attempt_number=attempt_number+1,status='IN_PROGRESS',questions_json=?,assessed_level=?
        """, user, revision, snapshot, assessedLevel, snapshot, assessedLevel);
    return attempt(currentAssessment(user, context));
  }

  @Transactional
  public Map<String, Object> submit(long user, LearningPathRequests.AssessmentSubmission request) {
    var context = lockedContext(user, request.revision());
    var assessment = currentAssessment(user, context);
    if (assessment.isEmpty() || id(assessment, "attemptNumber") != request.attemptNumber()) {
      throw assessmentClosed();
    }
    if (!"IN_PROGRESS".equals(assessment.get("status"))) return me(user);
    requireCompletedLessons(user, context);

    var questions = db.json(assessment.get("questionsJson"));
    var review = new ArrayList<Map<String, Object>>();
    int correct = 0;
    for (var question : questions) {
      boolean matched = scoring.correct(question.path("questionType").asText(),
          question.path("options"), question.path("correctAnswer"),
          request.answers().get(question.path("questionId").asLong()));
      if (matched) {
        correct++;
      } else {
        review.add(reviewItem(question));
      }
    }
    int percent = 100 * correct / questions.size();
    boolean passed = percent >= PASS_PERCENT;
    db.update("""
        UPDATE learning_path_assessments SET status=?,score_percent=?,review_json=?,
          completed_at=CASE WHEN ? THEN CURRENT_TIMESTAMP(6) ELSE NULL END
        WHERE user_id=? AND path_revision=?
        """, passed ? "COMPLETED" : "NEEDS_REVIEW", percent, db.encode(review), passed, user, context.revision());
    if (passed) {
      notifications.sendOnce(user, NotificationMessage.standard(
          "Chúc mừng bạn đã hoàn thành lộ trình!",
          "Bạn đã đạt bài kiểm tra tổng kết. Mở lộ trình học để xem gợi ý học tiếp.",
          NotificationType.COURSE, "/learning-path"), "LEARNING_PATH_COMPLETED:" + user + ":" + context.revision());
    }
    return me(user);
  }

  @Transactional
  public Map<String, Object> advance(long user, long revision) {
    var context = lockedContext(user, revision);
    var assessment = currentAssessment(user, context);
    if (!"COMPLETED".equals(assessment.get("status"))) {
      throw ContentException.forbidden("PATH_ASSESSMENT_REQUIRED", "Pass the final assessment to start the next path.");
    }
    var next = paths.nextLevelRecommendation(user, (String) assessment.get("assessedLevel"), context.courseIds());
    var courses = (List<?>) next.get("recommendedPath");
    if (courses.isEmpty()) {
      throw ContentException.conflict("NEXT_PATH_UNAVAILABLE", "No published courses match the next level.");
    }
    var courseIds = courses.stream().map(course -> ((Number) ((Map<?, ?>) course).get("id")).longValue()).toList();
    paths.updatePreferences(user, new LearningPathRequests.Preferences(
        (String) next.get("level"), "USER_CONFIRMED", null, null, null));
    return withAssessment(user, paths.apply(user, courseIds));
  }

  private PathContext lockedContext(long user, long revision) {
    // Match the user-row lock used by enrollment and quiz writes.
    db.one("SELECT id FROM users WHERE id=? FOR UPDATE", user);
    var context = context(paths.me(user));
    if (context.courseIds().isEmpty() || context.revision() != revision) {
      throw ContentException.conflict("ACTIVE_PATH_CHANGED", "The active path has changed. Reload the learning path.");
    }
    return context;
  }

  @SuppressWarnings("unchecked")
  private PathContext context(Map<String, Object> path) {
    var preferences = (Map<String, Object>) path.get("preferences");
    var courses = (List<Map<String, Object>>) path.get("activePath");
    var revision = (Number) preferences.getOrDefault("pathRevision", 0L);
    return new PathContext(revision.longValue(), courses);
  }

  private Map<String, Object> currentAssessment(long user, PathContext context) {
    if (context.courseIds().isEmpty()) return Map.of();
    return db.rows("SELECT * FROM learning_path_assessments WHERE user_id=? AND path_revision=?", user, context.revision())
        .stream().findFirst().orElseGet(Map::of);
  }

  private String status(long user, PathContext context, Map<String, Object> assessment) {
    if ("COMPLETED".equals(assessment.get("status"))) return "COMPLETED";
    if (!lessonsComplete(user, context)) return "LOCKED";
    if (!assessment.isEmpty()) return (String) assessment.get("status");
    return questionSet(context.courseIds()).isEmpty() ? "UNAVAILABLE" : "AVAILABLE";
  }

  private void requireCompletedLessons(long user, PathContext context) {
    if (!lessonsComplete(user, context)) {
      throw ContentException.forbidden("PATH_ASSESSMENT_LOCKED", "Complete all published lessons in the active path first.");
    }
  }

  private boolean lessonsComplete(long user, PathContext context) {
    if (context.courseIds().isEmpty()) return false;
    if (db.count("""
        SELECT COUNT(*) FROM learning_path_courses p JOIN courses c ON c.id=p.course_id
        WHERE p.user_id=? AND c.status<>'PUBLISHED'
        """, user) > 0) return false;
    for (long course : context.courseIds()) {
      if (db.count("""
          SELECT COUNT(*) FROM enrollments e WHERE e.user_id=? AND e.course_id=?
            AND e.status NOT IN ('CANCELLED','DROPPED')
            AND EXISTS (SELECT 1 FROM lessons l WHERE l.course_id=e.course_id AND l.published=true)
            AND NOT EXISTS (SELECT 1 FROM lessons l WHERE l.course_id=e.course_id AND l.published=true
              AND NOT EXISTS (SELECT 1 FROM lesson_progress p
                WHERE p.enrollment_id=e.id AND p.lesson_id=l.id AND p.status='COMPLETED'))
          """, user, course) == 0) return false;
    }
    return true;
  }

  private List<QuestionReference> questionSet(List<Long> courseIds) {
    var pools = courseIds.stream().map(this::courseQuestions).toList();
    if (pools.stream().anyMatch(List::isEmpty)) return List.of();
    var selected = new LinkedHashMap<Long, QuestionReference>();
    // Alternate courses so that the earliest courses cannot fill the assessment by themselves.
    for (int round = 0; round < MAX_QUESTIONS && selected.size() < MAX_QUESTIONS; round++) {
      for (var pool : pools) {
        if (round >= pool.size()) continue;
        var question = pool.get(round);
        selected.putIfAbsent(question.questionId(), question);
        if (selected.size() == MAX_QUESTIONS) break;
      }
    }
    return List.copyOf(selected.values());
  }

  private List<QuestionReference> courseQuestions(long course) {
    var rows = db.rows("""
        SELECT v.id AS question_id, CASE WHEN q.quiz_type<>'COURSE' THEN COALESCE(q.lesson_id,
          (SELECT MIN(l.id) FROM lesson_activities a JOIN lessons l ON l.id=a.lesson_id
           WHERE a.quiz_id=q.id AND a.status='PUBLISHED' AND l.published=true AND l.course_id=c.id)) END AS lesson_id
        FROM courses c
        JOIN quizzes q ON q.id=c.final_assessment_quiz_id
          OR (q.course_id=c.id AND q.lesson_id IS NULL)
          OR q.lesson_id IN (SELECT l.id FROM lessons l WHERE l.course_id=c.id AND l.published=true)
          OR q.id IN (SELECT a.quiz_id FROM lesson_activities a JOIN lessons l ON l.id=a.lesson_id
            WHERE l.course_id=c.id AND l.published=true AND a.status='PUBLISHED')
        JOIN quiz_questions qq ON qq.quiz_id=q.id
        JOIN questions b ON b.id=qq.question_id AND b.status='PUBLISHED'
        JOIN question_versions v ON v.question_id=b.id AND v.version_number=b.current_version
        WHERE c.id=? AND q.status='PUBLISHED' AND q.quiz_type<>'PLACEMENT'
        ORDER BY CASE WHEN q.id=c.final_assessment_quiz_id THEN 0 WHEN q.quiz_type='COURSE' THEN 1 ELSE 2 END,
          qq.order_index,q.id
        LIMIT 48
        """, course);
    var unique = new LinkedHashMap<Long, QuestionReference>();
    for (var row : rows) {
      long question = id(row, "questionId");
      Long lesson = row.get("lessonId") instanceof Number n ? n.longValue() : null;
      unique.merge(question, new QuestionReference(question, course, lesson),
          (original, duplicate) -> original.lessonId() == null ? duplicate : original);
    }
    return List.copyOf(unique.values());
  }

  private Map<String, Object> attempt(Map<String, Object> assessment) {
    var questions = new ArrayList<Map<String, Object>>();
    for (var question : db.json(assessment.get("questionsJson"))) {
      var visible = new LinkedHashMap<String, Object>();
      for (String field : List.of("questionId", "questionType", "prompt", "promptVi", "imageUrl", "audioUrl")) {
        if (question.hasNonNull(field)) visible.put(field, question.get(field));
      }
      visible.put("options", scoring.safeOptions(question.path("options")));
      questions.add(visible);
    }
    return Map.of("revision", assessment.get("pathRevision"), "attemptNumber", assessment.get("attemptNumber"),
        "passingScore", PASS_PERCENT, "questions", questions);
  }

  private Map<String, Object> snapshot(QuestionReference reference) {
    var question = db.one("""
        SELECT v.id AS question_id,v.question_type,v.prompt,v.prompt_vi,v.image_url,v.audio_url,
          v.options_snapshot_json,v.correct_answer_json,b.topic
        FROM question_versions v JOIN questions b ON b.id=v.question_id WHERE v.id=?
        """, reference.questionId());
    question.put("courseId", reference.courseId());
    question.put("lessonId", reference.lessonId());
    question.put("options", db.json(question.remove("optionsSnapshotJson")));
    question.put("correctAnswer", db.json(question.remove("correctAnswerJson")));
    return question;
  }

  private Map<String, Object> reviewItem(JsonNode question) {
    long course = question.path("courseId").asLong();
    var review = new LinkedHashMap<String, Object>();
    review.put("questionId", question.get("questionId"));
    review.put("prompt", question.get("prompt"));
    review.put("promptVi", question.get("promptVi"));
    review.put("topic", question.get("topic"));
    var courses = db.rows("SELECT id,title,title_vi FROM courses WHERE id=? AND status='PUBLISHED'", course);
    if (!courses.isEmpty()) review.put("course", courses.getFirst());
    if (question.hasNonNull("lessonId")) {
      var lessons = db.rows("SELECT id,title,title_vi FROM lessons WHERE id=? AND course_id=? AND published=true",
          question.path("lessonId").asLong(), course);
      if (!lessons.isEmpty()) review.put("lesson", lessons.getFirst());
    }
    return review;
  }

  private ContentException assessmentClosed() {
    return ContentException.conflict("PATH_ASSESSMENT_CLOSED", "This assessment is no longer active. Reload the learning path.");
  }

  private record PathContext(long revision, List<Map<String, Object>> courses) {
    List<Long> courseIds() {
      return courses.stream().map(course -> id(course, "id")).toList();
    }
  }

  private record QuestionReference(long questionId, long courseId, Long lessonId) {}
}
