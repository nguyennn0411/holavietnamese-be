package com.sep490.backend.modules.learning.path.service;

import com.sep490.backend.common.exception.LearningException;

import static com.sep490.backend.modules.learning.shared.repository.ContentStore.id;

import com.fasterxml.jackson.databind.JsonNode;
import com.sep490.backend.common.exception.ContentException;
import com.sep490.backend.common.notification.NotificationEventCode;
import com.sep490.backend.common.notification.NotificationMessage;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.common.notification.NotificationType;
import com.sep490.backend.modules.learning.path.dto.LearningPathRequests;
import com.sep490.backend.modules.learning.quiz.service.QuestionScoring;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.text.Normalizer;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Nghiệp vụ bài kiểm tra cuối cấp của lộ trình: tạo đề, chấm, lên cấp.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class LearningPathAssessmentService {
  private static final int PASS_PERCENT = 70;
  public static final int MAX_QUESTIONS = 24;

  private final ContentStore db;
  private final LearningPathService paths;
  private final QuestionScoring scoring;
  private final NotificationPort notifications;

  /** Lộ trình kèm trạng thái bài kiểm tra. */
  public Map<String, Object> me(long user) {
    return me(user, null);
  }

  public Map<String, Object> me(long user, Long selectedCourseId) {
    return withAssessment(user, paths.me(user, selectedCourseId));
  }

  /**
   * Báo một lần cho học viên khi đã học xong mọi khóa trong lộ trình đã áp dụng
   * (mỗi lần áp dụng lộ trình mới là một lần báo). Không bao giờ ném lỗi ra ngoài.
   */
  @Transactional(propagation = Propagation.NOT_SUPPORTED)
  public void notifyIfAllPathCoursesCompleted(long user) {
    try {
      if (db.count("SELECT COUNT(*) FROM learning_path_courses WHERE user_id=?", user) == 0) return;
      var context = context(paths.me(user));
      if (!lessonsComplete(user, context)) return;
      if ("COMPLETED".equals(currentAssessment(user, context).get("status"))) return;
      boolean hasFinalAssessment = !questionSet(context.courseIds()).isEmpty();
      var message = hasFinalAssessment
          ? NotificationMessage.standard(
              "Bạn đã hoàn thành tất cả khóa học trong lộ trình!",
              "Hãy làm bài kiểm tra tổng kết để hoàn tất lộ trình và mở khóa cấp độ tiếp theo.",
              NotificationType.ACHIEVEMENT, "/learning-path").withEnglish(
              "You finished every course in your learning path!",
              "Take the final assessment to complete your path and unlock the next level.")
          : NotificationMessage.standard(
              "Bạn đã hoàn thành tất cả khóa học trong lộ trình!",
              "Mở lộ trình học để chuyển sang cấp độ tiếp theo.",
              NotificationType.ACHIEVEMENT, "/learning-path").withEnglish(
              "You finished every course in your learning path!",
              "Open your learning path to move on to the next level.");
      notifications.sendOnce(user, message.withEvent(NotificationEventCode.LEARNING_PATH_COURSES_COMPLETED),
          "LEARNING_PATH_COURSES_COMPLETED:" + user + ":" + context.revision());
    } catch (RuntimeException exception) {
      log.warn("Could not check learning path completion for user {}: {}", user, exception.getMessage());
    }
  }

  /** Gợi ý cho cấp tiếp theo. */
  public Map<String, Object> nextRecommendation(long user) {
    var payload = me(user);
    return castMap(payload.get("progression"));
  }

  /** Gắn thông tin bài kiểm tra vào lộ trình. */
  public Map<String, Object> withAssessment(long user, Map<String, Object> path) {
    var context = context(path);
    var assessment = currentAssessment(user, context);
    boolean allCoursesDone = lessonsComplete(user, context);
    String status = status(user, context, assessment, allCoursesDone);
    boolean canAdvanceDirectly = "UNAVAILABLE".equals(status) && allCoursesDone;

    var preferences = castMap(path.get("preferences"));
    String currentLevel = "COMPLETED".equals(status) && assessment.get("assessedLevel") != null
        ? (String) assessment.get("assessedLevel")
        : !context.courses().isEmpty()
            ? paths.assessedLevel(context.courses())
            : (String) preferences.get("level");
    var next = currentLevel == null
        ? Map.<String, Object>of("recommendedPath", List.of(), "nearestCourses", List.of())
        : paths.nextLevelRecommendation(user, currentLevel, context.courseIds());
    String nextLevel = (String) next.get("level");
    List<?> nextCourses = (List<?>) next.getOrDefault("recommendedPath", List.of());
    List<?> nearestNextCourses = (List<?>) next.getOrDefault("nearestCourses", List.of());

    var summary = new LinkedHashMap<String, Object>();
    summary.put("status", status);
    summary.put("revision", context.revision());
    summary.put("passingScore", PASS_PERCENT);
    summary.put("canAdvanceWithoutAssessment", canAdvanceDirectly);
    if (!"IN_PROGRESS".equals(status) && assessment.get("scorePercent") != null) {
      summary.put("score", assessment.get("scorePercent"));
      summary.put("attemptNumber", assessment.get("attemptNumber"));
      summary.put("review", db.json(assessment.get("reviewJson")));
      JsonNode detailedResult = db.json(assessment.get("resultJson"));
      if (detailedResult != null && detailedResult.isObject()) {
        summary.put("totalQuestions", detailedResult.path("totalQuestions").asInt(0));
        summary.put("correctCount", detailedResult.path("correctCount").asInt(0));
        summary.put("incorrectCount", detailedResult.path("incorrectCount").asInt(0));
        summary.put("unansweredCount", detailedResult.path("unansweredCount").asInt(0));
        summary.put("questions", detailedResult.path("questions"));
      }
    }
    if ("COMPLETED".equals(status) || canAdvanceDirectly) {
      if (assessment.get("completedAt") != null) {
        summary.put("completedAt", assessment.get("completedAt"));
      }
      summary.put("nextLevel", nextLevel);
      summary.put("nextCourses", nextCourses);
    }

    boolean pathCompleted = "COMPLETED".equals(status) || canAdvanceDirectly;
    boolean canAdvance = pathCompleted && nextLevel != null && !nextCourses.isEmpty();
    String progressionState;
    if (context.courseIds().isEmpty()) {
      progressionState = "NOT_STARTED";
    } else if (!pathCompleted) {
      progressionState = allCoursesDone ? "READY_FOR_ASSESSMENT" : "IN_PROGRESS";
    } else if (nextLevel == null) {
      progressionState = "MAX_LEVEL_COMPLETED";
    } else if (!nextCourses.isEmpty()) {
      progressionState = "READY_TO_ADVANCE";
    } else {
      progressionState = "NEXT_LEVEL_UNAVAILABLE";
    }

    var completedAssessments = db.rows("""
        SELECT path_revision AS revision, assessed_level AS level, score_percent AS score, completed_at
        FROM learning_path_assessments
        WHERE user_id=? AND status='COMPLETED'
        ORDER BY completed_at ASC, path_revision ASC
        """, user);

    var progression = new LinkedHashMap<String, Object>();
    progression.put("state", progressionState);
    progression.put("revision", context.revision());
    progression.put("currentLevel", currentLevel);
    progression.put("nextLevel", nextLevel);
    progression.put("levels", paths.allLevels());
    progression.put("completedAssessments", completedAssessments);
    progression.put("allCoursesCompleted", allCoursesDone);
    progression.put("requiresFinalAssessment", !pathCompleted && !"UNAVAILABLE".equals(status));
    progression.put("canAdvance", canAdvance);
    progression.put("canAdvanceWithoutAssessment", canAdvanceDirectly);
    progression.put("nextCourses", nextCourses);
    progression.put("nearestNextCourses", nearestNextCourses);
    progression.put("remainingCourses", paths.remainingRequirements(context.courses()));

    var trial = db.rows("SELECT correct_answers,total_questions FROM learner_trial_results WHERE user_id=?", user);
    if (!trial.isEmpty()) path.put("trialResult", trial.getFirst());
    path.put("pathStatus", pathCompleted ? "COMPLETED"
        : context.courseIds().isEmpty() ? "NOT_STARTED" : "IN_PROGRESS");
    path.put("finalAssessment", summary);
    path.put("progression", progression);
    return path;
  }

  /** Bắt đầu bài kiểm tra. */
  @Transactional
  public Map<String, Object> start(long user, long revision) {
    var context = lockedContext(user, revision);
    var assessment = currentAssessment(user, context);
    if ("COMPLETED".equals(assessment.get("status"))) throw assessmentClosed();
    requireCompletedLessons(user, context);
    if ("IN_PROGRESS".equals(assessment.get("status"))) {
      return attempt(sanitizeInProgressAssessment(user, revision, context, assessment));
    }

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

  /** Nộp và chấm. */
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
    var detailedQuestions = new ArrayList<Map<String, Object>>();
    int correct = 0;
    int unanswered = 0;
    for (var question : questions) {
      JsonNode submittedAnswer = request.answers().get(question.path("questionId").asLong());
      if (isAnswerEmpty(submittedAnswer)) {
        unanswered++;
      }
      boolean matched = scoring.correct(question.path("questionType").asText(),
          question.path("options"), question.path("correctAnswer"),
          submittedAnswer);
      if (matched) {
        correct++;
      } else {
        review.add(reviewItem(question));
      }
      detailedQuestions.add(detailedQuestionResult(question, submittedAnswer, matched));
    }
    int totalQuestions = questions.size();
    int incorrect = Math.max(0, totalQuestions - correct - unanswered);
    int percent = 100 * correct / totalQuestions;
    boolean passed = percent >= PASS_PERCENT;
    var resultPayload = new LinkedHashMap<String, Object>();
    resultPayload.put("revision", context.revision());
    resultPayload.put("attemptNumber", assessment.get("attemptNumber"));
    resultPayload.put("totalQuestions", totalQuestions);
    resultPayload.put("correctCount", correct);
    resultPayload.put("incorrectCount", incorrect);
    resultPayload.put("unansweredCount", unanswered);
    resultPayload.put("questions", detailedQuestions);
    db.update("""
        UPDATE learning_path_assessments SET status=?,score_percent=?,review_json=?,result_json=?,
          completed_at=CASE WHEN ? THEN CURRENT_TIMESTAMP(6) ELSE NULL END
        WHERE user_id=? AND path_revision=?
        """, passed ? "COMPLETED" : "NEEDS_REVIEW", percent, db.encode(review), db.encode(resultPayload),
        passed, user, context.revision());
    if (passed) {
      notifications.sendOnce(user, NotificationMessage.standard(
          "Chúc mừng bạn đã hoàn thành lộ trình!",
          "Bạn đã đạt bài kiểm tra tổng kết. Mở lộ trình học để xem gợi ý học tiếp.",
          NotificationType.COURSE, "/learning-path").withEnglish(
          "Congratulations on completing your learning path!",
          "You passed the final assessment. Open your learning path to see what to learn next.")
          .withEvent(NotificationEventCode.LEARNING_PATH_COMPLETED),
          "LEARNING_PATH_COMPLETED:" + user + ":" + context.revision());
    }
    return me(user);
  }

  /**
   * The learner left the open path assessment: it is recorded as a 0% attempt
   * (the attempt number was already increased when it started).
   */
  @Transactional
  public Map<String, Object> forfeit(long user) {
    db.one("SELECT id FROM users WHERE id=? FOR UPDATE", user);
    for (var open : db.rows(
        "SELECT path_revision,questions_json FROM learning_path_assessments WHERE user_id=? AND status='IN_PROGRESS'",
        user)) {
      var review = new ArrayList<Map<String, Object>>();
      JsonNode questions = db.json(open.get("questionsJson"));
      if (questions != null && questions.isArray()) {
        for (var question : questions) review.add(reviewItem(question));
      }
      db.update("""
          UPDATE learning_path_assessments SET status='NEEDS_REVIEW',score_percent=0,review_json=?,result_json=NULL,completed_at=NULL
          WHERE user_id=? AND path_revision=? AND status='IN_PROGRESS'
          """, db.encode(review), user, open.get("pathRevision"));
    }
    return me(user);
  }

  /** Lên cấp (áp dụng khóa học cấp mới). */
  @Transactional
  public Map<String, Object> advance(long user, long revision) {
    return advance(user, revision, null);
  }

  @Transactional
  public Map<String, Object> advance(long user, long revision, List<Long> requestedCourseIds) {
    var context = lockedContext(user, revision);
    var assessment = currentAssessment(user, context);
    boolean passedAssessment = "COMPLETED".equals(assessment.get("status"));
    boolean completedWithoutQuestions = !passedAssessment
        && lessonsComplete(user, context)
        && questionSet(context.courseIds()).isEmpty();
    if (!passedAssessment && !completedWithoutQuestions) {
      throw ContentException.forbidden("PATH_ASSESSMENT_REQUIRED", "Pass the final assessment to start the next path.");
    }
    String assessedLevel = passedAssessment && assessment.get("assessedLevel") != null
        ? (String) assessment.get("assessedLevel")
        : paths.assessedLevel(context.courses());
    var next = paths.nextLevelRecommendation(user, assessedLevel, context.courseIds());
    @SuppressWarnings("unchecked")
    var recommendedCourses = (List<Map<String, Object>>) next.getOrDefault("recommendedPath", List.of());
    if (recommendedCourses.isEmpty()) {
      throw ContentException.conflict("NEXT_PATH_UNAVAILABLE", "No published courses match the next level.");
    }
    var recommendedIds = recommendedCourses.stream()
        .map(course -> ((Number) course.get("id")).longValue())
        .toList();
    List<Long> selectedCourseIds;
    if (requestedCourseIds == null || requestedCourseIds.isEmpty()) {
      selectedCourseIds = recommendedIds;
    } else {
      var allowed = new HashSet<>(recommendedIds);
      selectedCourseIds = requestedCourseIds.stream().filter(Objects::nonNull).distinct().toList();
      if (selectedCourseIds.isEmpty() || !allowed.containsAll(selectedCourseIds)) {
        throw new LearningException(LearningException.Kind.INVALID, "Các khóa học được chọn không thuộc lộ trình đề xuất cho cấp độ tiếp theo.");
      }
    }
    String nextLevel = (String) next.get("level");
    paths.updatePreferences(user, new LearningPathRequests.Preferences(
        nextLevel, "USER_CONFIRMED", null, null, null));
    var applied = paths.apply(user, selectedCourseIds);
    notifications.sendOnce(user, NotificationMessage.standard(
        "Chúc mừng bạn đã lên cấp " + nextLevel + "!",
        "Lộ trình mới cấp " + nextLevel + " gồm " + selectedCourseIds.size() + " khóa học đã sẵn sàng cho bạn.",
        NotificationType.COURSE,
        "/learning-path").withEnglish(
        "Congratulations on reaching level " + nextLevel + "!",
        "Your new " + nextLevel + " path with " + selectedCourseIds.size() + " courses is ready for you.")
        .withEvent(NotificationEventCode.LEARNING_PATH_LEVEL_ADVANCED),
        "LEARNING_PATH_ADVANCED:" + user + ":" + revision + ":" + nextLevel);
    return withAssessment(user, applied);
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

  private String status(long user, PathContext context, Map<String, Object> assessment, boolean allCoursesDone) {
    if ("COMPLETED".equals(assessment.get("status"))) return "COMPLETED";
    if (!allCoursesDone) return "LOCKED";
    if (!assessment.isEmpty()) return (String) assessment.get("status");
    return questionSet(context.courseIds()).isEmpty() ? "UNAVAILABLE" : "AVAILABLE";
  }

  private void requireCompletedLessons(long user, PathContext context) {
    if (!lessonsComplete(user, context)) {
      throw ContentException.forbidden("PATH_ASSESSMENT_LOCKED", "Complete all published lessons and required course quizzes in the active path first.");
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
      if (db.count("""
          SELECT COUNT(*) FROM courses c
          WHERE c.id=?
            AND (
              (c.final_assessment_quiz_id IS NOT NULL AND EXISTS (
                SELECT 1 FROM quizzes q
                JOIN quiz_attempts a ON a.quiz_id=q.id
                WHERE q.id=c.final_assessment_quiz_id AND q.status='PUBLISHED'
                  AND a.user_id=? AND a.status='SUBMITTED' AND a.passed=true
              ))
              OR (c.final_assessment_quiz_id IS NOT NULL AND NOT EXISTS (
                SELECT 1 FROM quizzes q WHERE q.id=c.final_assessment_quiz_id AND q.status='PUBLISHED'
              ))
              OR (c.final_assessment_quiz_id IS NULL AND (
                NOT EXISTS (
                  SELECT 1 FROM quizzes q WHERE q.course_id=c.id AND q.quiz_type='COURSE' AND q.status='PUBLISHED'
                )
                OR EXISTS (
                  SELECT 1 FROM quizzes q
                  JOIN quiz_attempts a ON a.quiz_id=q.id
                  WHERE q.course_id=c.id AND q.quiz_type='COURSE' AND q.status='PUBLISHED'
                    AND a.user_id=? AND a.status='SUBMITTED' AND a.passed=true
                )
              ))
            )
          """, course, user, user) == 0) return false;
    }
    return true;
  }

  private Map<String, Object> sanitizeInProgressAssessment(
      long user, long revision, PathContext context, Map<String, Object> assessment) {
    JsonNode existing = db.json(assessment.get("questionsJson"));
    if (existing == null || !existing.isArray() || !hasDuplicateSnapshots(existing)) {
      return assessment;
    }

    var freshQuestions = questionSet(context.courseIds());
    String sanitizedSnapshot;
    if (!freshQuestions.isEmpty()) {
      sanitizedSnapshot = db.encode(freshQuestions.stream().map(this::snapshot).toList());
    } else {
      var uniqueNodes = new ArrayList<JsonNode>();
      var seenIds = new HashSet<Long>();
      var seenKeys = new HashSet<String>();
      for (var node : existing) {
        long qId = node.path("questionId").asLong(-1L);
        String key = snapshotDedupKey(node);
        if ((qId > 0 && !seenIds.add(qId)) || !seenKeys.add(key)) continue;
        uniqueNodes.add(node);
      }
      if (uniqueNodes.isEmpty()) return assessment;
      sanitizedSnapshot = db.encode(uniqueNodes);
    }

    db.update(
        "UPDATE learning_path_assessments SET questions_json=? WHERE user_id=? AND path_revision=?",
        sanitizedSnapshot, user, revision);
    return currentAssessment(user, context);
  }

  private List<QuestionReference> questionSet(List<Long> courseIds) {
    var pools = courseIds.stream().map(this::courseQuestions).toList();
    if (pools.stream().anyMatch(List::isEmpty)) return List.of();
    var selectedById = new LinkedHashMap<Long, QuestionReference>();
    var seenKeys = new HashSet<String>();
    int[] cursors = new int[pools.size()];
    // Alternate courses with per-pool cursors so duplicate questions skipped from one course
    // still allow pulling the next distinct question from that same course.
    boolean progressed = true;
    while (selectedById.size() < MAX_QUESTIONS && progressed) {
      progressed = false;
      for (int i = 0; i < pools.size() && selectedById.size() < MAX_QUESTIONS; i++) {
        var pool = pools.get(i);
        while (cursors[i] < pool.size()) {
          var question = pool.get(cursors[i]++);
          if (selectedById.containsKey(question.questionId())) continue;
          if (!seenKeys.add(question.dedupKey())) continue;
          selectedById.put(question.questionId(), question);
          progressed = true;
          break;
        }
      }
    }
    return List.copyOf(selectedById.values());
  }

  private List<QuestionReference> courseQuestions(long course) {
    var rows = db.rows("""
        SELECT v.id AS question_id,
          v.question_type,
          v.prompt,
          v.prompt_vi,
          v.image_url,
          v.audio_url,
          v.options_snapshot_json,
          v.correct_answer_json,
          CASE WHEN q.quiz_type<>'COURSE' THEN COALESCE(q.lesson_id,
            (SELECT MIN(l.id) FROM lesson_activities a JOIN lessons l ON l.id=a.lesson_id
             WHERE a.quiz_id=q.id AND a.status='PUBLISHED' AND l.published=true AND l.course_id=c.id)) END AS lesson_id
        FROM courses c
        CROSS JOIN quizzes q
        JOIN quiz_questions qq ON qq.quiz_id=q.id
        JOIN questions b ON b.id=qq.question_id AND b.status='PUBLISHED'
        JOIN question_versions v ON v.question_id=b.id AND v.version_number=b.current_version
        WHERE c.id=? AND q.status='PUBLISHED' AND q.quiz_type<>'PLACEMENT'
          -- TiDB rejects subqueries inside JOIN ... ON, so the quiz filter lives in WHERE.
          AND (q.id=c.final_assessment_quiz_id
            OR (q.course_id=c.id AND q.lesson_id IS NULL)
            OR q.lesson_id IN (SELECT l.id FROM lessons l WHERE l.course_id=c.id AND l.published=true)
            OR q.id IN (SELECT a.quiz_id FROM lesson_activities a JOIN lessons l ON l.id=a.lesson_id
              WHERE l.course_id=c.id AND l.published=true AND a.status='PUBLISHED'))
        ORDER BY CASE WHEN q.id=c.final_assessment_quiz_id THEN 0 WHEN q.quiz_type='COURSE' THEN 1 ELSE 2 END,
          qq.order_index,q.id,v.id
        LIMIT 250
        """, course);
    var uniqueByKey = new LinkedHashMap<String, QuestionReference>();
    var keyById = new HashMap<Long, String>();
    for (var row : rows) {
      long question = id(row, "questionId");
      Long lesson = row.get("lessonId") instanceof Number n ? n.longValue() : null;
      String dedupKey = questionDedupKey(
          stringValue(row.get("questionType")),
          stringValue(row.get("prompt")),
          stringValue(row.get("promptVi")),
          stringValue(row.get("imageUrl")),
          stringValue(row.get("audioUrl")),
          db.json(row.get("optionsSnapshotJson")),
          db.json(row.get("correctAnswerJson")));
      String existingKey = keyById.getOrDefault(question, dedupKey);
      QuestionReference existing = uniqueByKey.get(existingKey);
      if (existing != null) {
        if (existing.lessonId() == null && lesson != null) {
          uniqueByKey.put(existingKey, new QuestionReference(
              existing.questionId(), existing.courseId(), lesson, existing.dedupKey()));
        }
        continue;
      }
      var ref = new QuestionReference(question, course, lesson, dedupKey);
      uniqueByKey.put(dedupKey, ref);
      keyById.put(question, dedupKey);
    }
    return List.copyOf(uniqueByKey.values());
  }

  static boolean hasDuplicateSnapshots(JsonNode questions) {
    if (questions == null || !questions.isArray()) return false;
    var seenIds = new HashSet<Long>();
    var seenKeys = new HashSet<String>();
    for (var node : questions) {
      long qId = node.path("questionId").asLong(-1L);
      if (qId > 0 && !seenIds.add(qId)) return true;
      if (!seenKeys.add(snapshotDedupKey(node))) return true;
    }
    return false;
  }

  static String snapshotDedupKey(JsonNode node) {
    return questionDedupKey(
        node.path("questionType").asText(""),
        node.path("prompt").asText(""),
        node.path("promptVi").asText(""),
        node.path("imageUrl").asText(""),
        node.path("audioUrl").asText(""),
        node.path("options"),
        node.path("correctAnswer"));
  }

  static String questionDedupKey(
      String questionType,
      String prompt,
      String promptVi,
      String imageUrl,
      String audioUrl,
      JsonNode options,
      JsonNode correctAnswer) {
    String type = normalizeKeyText(questionType);
    String rawEn = prompt == null ? "" : prompt;
    String rawVi = promptVi == null ? "" : promptVi;
    String en = normalizeKeyText(!rawEn.isBlank() ? rawEn : rawVi);
    String vi = normalizeKeyText(!rawVi.isBlank() ? rawVi : rawEn);
    String img = normalizeKeyUrl(imageUrl);
    String aud = normalizeKeyUrl(audioUrl);
    String optionsSig = normalizedOptionsSignature(options);
    String answerSig = optionsSig.isEmpty() ? normalizedAnswerSignature(correctAnswer) : "";
    return type + "|" + en + "|" + vi + "|" + img + "|" + aud + "|" + optionsSig + "|" + answerSig;
  }

  private static String normalizedOptionsSignature(JsonNode options) {
    if (options == null || !options.isArray() || options.isEmpty()) return "";
    var parts = new ArrayList<String>(options.size());
    for (var option : options) {
      String rawText = option.path("text").asText("");
      String rawVi = option.path("textVi").asText("");
      String rawEn = option.path("textEn").asText("");
      String vi = normalizeKeyText(!rawVi.isBlank() ? rawVi : (!rawText.isBlank() ? rawText : rawEn));
      String en = normalizeKeyText(!rawEn.isBlank() ? rawEn : (!rawText.isBlank() ? rawText : rawVi));
      String img = normalizeKeyUrl(option.path("imageUrl").asText(""));
      String aud = normalizeKeyUrl(option.path("audioUrl").asText(""));
      String side = normalizeKeyText(option.path("side").asText(""));
      parts.add(vi + "~" + en + "~" + img + "~" + aud + "~" + side);
    }
    Collections.sort(parts);
    return String.join(",", parts);
  }

  private static String normalizedAnswerSignature(JsonNode correctAnswer) {
    if (correctAnswer == null || !correctAnswer.isObject()) return "";
    JsonNode accepted = correctAnswer.path("acceptedAnswers");
    if (!accepted.isArray() || accepted.isEmpty()) return "";
    var parts = new ArrayList<String>(accepted.size());
    for (var item : accepted) {
      String value = normalizeKeyText(item.asText(""));
      if (!value.isEmpty()) parts.add(value);
    }
    Collections.sort(parts);
    return String.join(",", parts);
  }

  private static String normalizeKeyText(String value) {
    if (value == null) return "";
    return Normalizer.normalize(value, Normalizer.Form.NFC)
        .strip()
        .replaceAll("\\s+", " ")
        .toLowerCase(Locale.ROOT);
  }

  private static String normalizeKeyUrl(String value) {
    return value == null ? "" : value.strip();
  }

  private static String stringValue(Object value) {
    return value == null ? null : value.toString();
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
          v.options_snapshot_json,v.correct_answer_json,v.explanation,v.explanation_vi,b.topic
        FROM question_versions v JOIN questions b ON b.id=v.question_id WHERE v.id=?
        """, reference.questionId());
    question.put("courseId", reference.courseId());
    question.put("lessonId", reference.lessonId());
    question.put("options", db.json(question.remove("optionsSnapshotJson")));
    question.put("correctAnswer", db.json(question.remove("correctAnswerJson")));
    return question;
  }

  private Map<String, Object> detailedQuestionResult(JsonNode question, JsonNode submittedAnswer, boolean isCorrect) {
    var item = reviewItem(question);
    item.put("questionType", question.path("questionType").asText(""));
    item.put("imageUrl", question.hasNonNull("imageUrl") ? question.get("imageUrl") : null);
    item.put("audioUrl", question.hasNonNull("audioUrl") ? question.get("audioUrl") : null);
    item.put("options", question.path("options"));
    item.put("answer", submittedAnswer == null || submittedAnswer.isNull() || submittedAnswer.isMissingNode()
        ? null : submittedAnswer);
    item.put("correctAnswer", question.path("correctAnswer"));
    item.put("isCorrect", isCorrect);
    item.put("explanation", question.hasNonNull("explanation") ? question.get("explanation") : null);
    item.put("explanationVi", question.hasNonNull("explanationVi") ? question.get("explanationVi") : null);
    return item;
  }

  private static boolean isAnswerEmpty(JsonNode answer) {
    if (answer == null || answer.isNull() || answer.isMissingNode()) return true;
    if (answer.isTextual()) return answer.asText("").isBlank();
    if (!answer.isObject()) return false;
    if (answer.has("optionIds")) return answer.path("optionIds").isEmpty();
    if (answer.has("sequence")) return answer.path("sequence").isEmpty();
    if (answer.has("pairs")) return answer.path("pairs").isEmpty();
    return answer.path("text").asText("").isBlank();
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

  @SuppressWarnings("unchecked")
  private Map<String, Object> castMap(Object value) {
    return value instanceof Map<?, ?> map ? (Map<String, Object>) map : Map.of();
  }

  private ContentException assessmentClosed() {
    return ContentException.conflict("PATH_ASSESSMENT_CLOSED", "This assessment is no longer active. Reload the learning path.");
  }

  private record PathContext(long revision, List<Map<String, Object>> courses) {
    List<Long> courseIds() {
      return courses.stream().map(course -> id(course, "id")).toList();
    }
  }

  private record QuestionReference(long questionId, long courseId, Long lessonId, String dedupKey) {}
}
