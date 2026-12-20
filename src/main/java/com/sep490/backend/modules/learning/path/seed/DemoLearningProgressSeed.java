/**
 * Tạo dữ liệu tiến độ học mẫu cho tài khoản demo.
 */
package com.sep490.backend.modules.learning.path.seed;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.sep490.backend.modules.learning.authoring.service.ActivityService;
import com.sep490.backend.modules.learning.path.dto.LearningPathRequests;
import com.sep490.backend.modules.learning.path.service.LearningPathService;
import com.sep490.backend.modules.learning.quiz.service.QuestionScoring;
import com.sep490.backend.modules.learning.quiz.service.QuizService;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.sep490.backend.modules.learning.shared.repository.ContentStore.id;

/**
 * One-time, transactional fixture built through the normal learner, path and quiz services:
 * learnerdemo has an A1 path with every A1 course (required and elective) completed,
 * and has not taken the level-up assessment yet.
 */
@Service
@RequiredArgsConstructor
public class DemoLearningProgressSeed {
  /** Seed state of the current fixture. Older states (ACCOUNT_CREATED, COMPLETE) are rebuilt once. */
  static final String READY_FOR_LEVEL_UP = "A1_READY_FOR_LEVEL_UP";
  private static final String LEVEL = "A1";
  private final ContentStore db;
  private final LearningPathService paths;
  private final ActivityService activities;
  private final QuizService quizzes;
  private final QuestionScoring scoring;

  /** Explicit development-only reset. The caller enforces the environment and confirmation gate. */
  @Transactional
  public void reset() {
    var owned = db.rows("SELECT s.user_id FROM demo_learning_seed_state s JOIN users u ON u.id=s.user_id"
        + " WHERE u.username='learnerdemo' AND u.email='learnerdemo@holavietnamese.com'"
        + " AND u.role='LEARNER' FOR UPDATE");
    if (owned.size() != 1)
      throw new IllegalStateException("Demo reset refused: system-owned learnerdemo provenance is missing");
    long user = id(owned.getFirst(), "userId");
    clearProgress(user);
  }

  private void clearProgress(long user) {
    db.one("SELECT id FROM users WHERE id=? FOR UPDATE", user);
    db.update("DELETE FROM quiz_answers WHERE attempt_id IN (SELECT id FROM quiz_attempts WHERE user_id=?)", user);
    db.update("DELETE FROM quiz_attempts WHERE user_id=?", user);
    db.update("DELETE FROM activity_progress WHERE user_id=?", user);
    db.update("DELETE FROM lesson_progress WHERE enrollment_id IN (SELECT id FROM enrollments WHERE user_id=?)", user);
    db.update("DELETE FROM enrollments WHERE user_id=?", user);
    db.update("DELETE FROM learning_path_assessments WHERE user_id=?", user);
    db.update("DELETE FROM learning_path_courses WHERE user_id=?", user);
    db.update("DELETE FROM learning_path_preferences WHERE user_id=?", user);
    db.update("DELETE FROM learner_trial_results WHERE user_id=?", user);
    db.update("DELETE FROM vocabulary_entries WHERE user_id=?", user);
    db.update("DELETE FROM learning_events WHERE user_id=?", user);
    db.update("DELETE FROM user_badges WHERE user_id=?", user);
    db.update("DELETE FROM xp_transactions WHERE user_id=?", user);
    db.update("DELETE FROM notifications WHERE user_id=?", user);
    db.update("UPDATE users SET onboarding_completed=false,target_level=NULL,learning_goal=NULL,"
        + " total_xp=0,streak_count=0,last_activity_date=NULL WHERE id=?", user);
    db.update("UPDATE demo_learning_seed_state SET status='ACCOUNT_CREATED',completed_at=NULL WHERE user_id=?", user);
  }

  /** Chạy tạo dữ liệu. */
  @Transactional
  public boolean seed() {
    var owned = db.rows("SELECT s.user_id,s.status FROM demo_learning_seed_state s JOIN users u ON u.id=s.user_id "
        + "WHERE u.username='learnerdemo' AND u.email='learnerdemo@holavietnamese.com' AND u.role='LEARNER' FOR UPDATE");
    if (owned.isEmpty()) {
      if (db.count("SELECT COUNT(*) FROM users WHERE username='learnerdemo' OR email='learnerdemo@holavietnamese.com'") > 0)
        throw new IllegalStateException("Existing learnerdemo identity has no demo seed provenance; refusing to adopt it");
      return false;
    }
    long user = id(owned.getFirst(), "userId");
    // Built once; what the demo learner does afterwards (e.g. taking the level-up test) is kept.
    if (READY_FOR_LEVEL_UP.equals(owned.getFirst().get("status"))) return false;

    // An older fixture (or a half-built one) is replaced: the account is system-owned (provenance row above).
    clearProgress(user);
    db.update("UPDATE users SET onboarding_completed=true,target_level=?,learning_goal='connection' WHERE id=?", LEVEL, user);
    paths.updatePreferences(user, new LearningPathRequests.Preferences(
        LEVEL, "USER_CONFIRMED", List.of("connection"), 15, null));

    // Every published A1 course, required and elective, in curriculum order.
    @SuppressWarnings("unchecked")
    var levelCourses = (List<Map<String, Object>>) paths.recommendation(user).get("courses");
    var courseIds = levelCourses.stream().map(course -> id(course, "id")).toList();
    if (courseIds.isEmpty()) throw new IllegalStateException("No published " + LEVEL + " courses for the demo path");
    paths.apply(user, courseIds);

    @SuppressWarnings("unchecked")
    var activePath = (List<Map<String, Object>>) paths.me(user).get("activePath");
    for (var course : activePath) {
      long courseId = id(course, "id");
      var finalQuiz = db.one("SELECT final_assessment_quiz_id FROM courses WHERE id=?", courseId).get("finalAssessmentQuizId");
      seedCourse(user, courseId, finalQuiz == null ? null : ((Number) finalQuiz).longValue());
    }
    verifySeed(user, activePath.stream().map(course -> id(course, "id")).toList());
    db.update("UPDATE demo_learning_seed_state SET status=?,completed_at=CURRENT_TIMESTAMP WHERE user_id=?",
        READY_FOR_LEVEL_UP, user);
    return true;
  }

  /** Completes every lesson activity and lesson quiz, then the course final quiz, so the course is COMPLETED. */
  void seedCourse(long user, long course, Long finalQuiz) {
    seedCourse(user, course, finalQuiz, true);
  }

  void seedCourse(long user, long course, Long finalQuiz, boolean completeFinal) {
    var lessons = db.rows("SELECT id FROM lessons WHERE course_id=? AND published=true ORDER BY lesson_order,id", course);
    if (lessons.isEmpty()) throw new IllegalStateException("Demo course has no published lessons: " + course);
    for (var lesson : lessons) {
      for (var activity : db.rows("SELECT id,activity_type,content_json,quiz_id FROM lesson_activities "
          + "WHERE lesson_id=? AND status='PUBLISHED' ORDER BY order_index,id", id(lesson, "id"))) {
        long activityId = id(activity, "id");
        // The course final quiz opens only after everything else, so it is taken last.
        if (finalQuiz != null && activity.get("quizId") != null && id(activity, "quizId") == finalQuiz) continue;
        String type = activity.get("activityType").toString();
        try {
          if ("QUIZ".equals(type)) {
            if (activity.get("quizId") == null) throw new IllegalStateException("Unlinked quiz activity");
            completeQuiz(user, id(activity, "quizId"));
          } else completeActivity(user, activityId);
        } catch (Exception ex) {
          throw new IllegalStateException("Demo seed failed: course=" + course + " lesson=" + id(lesson, "id")
              + " activity=" + activityId + " type=" + type
              + (activity.get("quizId") == null ? "" : " quiz=" + activity.get("quizId"))
              + " reason=" + ex.getMessage(), ex);
        }
      }
    }
    if (finalQuiz != null && completeFinal) {
      try {
        completeQuiz(user, finalQuiz);
      } catch (Exception ex) {
        throw new IllegalStateException("Demo seed failed on final quiz " + finalQuiz + " of course " + course
            + ": " + ex.getMessage(), ex);
      }
    }
  }

  void completeActivity(long user, long activityId) {
    var activity = db.one("SELECT activity_type,content_json FROM lesson_activities WHERE id=?", activityId);
    String type = activity.get("activityType").toString();
    JsonNode answer = null;
    if (Set.of("MULTIPLE_CHOICE", "MULTIPLE_SELECT", "TRUE_FALSE", "FILL_BLANK", "MATCHING",
        "REORDER_SENTENCE", "REORDER", "IMAGE_SELECTION", "LISTEN_AND_CHOOSE", "LISTEN_AND_TYPE",
        "LISTENING", "TRANSLATION", "PRACTICE").contains(type)) {
      JsonNode content = db.json(activity.get("contentJson"));
      String questionType = ActivityService.questionType(type, content);
      answer = correctAnswer(questionType, content.path("options"), content.path("correctAnswer"));
    }
    if (!Boolean.TRUE.equals(activities.interact(user, activityId, answer, true).get("activityCompleted")))
      throw new IllegalStateException("Activity did not complete: " + activityId);
  }

  private void verifySeed(long user, List<Long> pathCourses) {
    for (long course : pathCourses) {
      if (db.count("SELECT COUNT(*) FROM enrollments WHERE user_id=? AND course_id=? AND status='COMPLETED'", user, course) != 1)
        throw new IllegalStateException("Demo seed verification: course " + course + " is not completed");
    }
    if (db.count("SELECT COUNT(*) FROM learning_path_assessments WHERE user_id=?", user) != 0)
      throw new IllegalStateException("Demo seed verification: the level-up assessment must not be started");
  }

  void completeQuiz(long user, long quiz) {
    var attempt = quizzes.start(user, quiz);
    long attemptId = id(attempt, "id");
    var answers = db.rows("SELECT a.question_id,v.question_type,v.options_snapshot_json,v.correct_answer_json "
        + "FROM quiz_answers a JOIN question_versions v ON v.id=a.question_version_id "
        + "WHERE a.attempt_id=? ORDER BY a.order_index", attemptId);
    if (answers.isEmpty()) throw new IllegalStateException("Demo quiz has no questions: " + quiz);
    for (var row : answers) {
      String type = row.get("questionType").toString();
      JsonNode answer = correctAnswer(type, db.json(row.get("optionsSnapshotJson")), db.json(row.get("correctAnswerJson")));
      quizzes.save(user, attemptId, id(row, "questionId"), answer);
    }
    if (!Boolean.TRUE.equals(quizzes.submit(user, attemptId).get("passed")))
      throw new IllegalStateException("Demo quiz did not pass: " + quiz);
  }

  private JsonNode correctAnswer(String type, JsonNode options, JsonNode key) {
    ObjectNode answer = JsonNodeFactory.instance.objectNode();
    if (Set.of("MULTIPLE_CHOICE", "MULTIPLE_SELECT", "TRUE_FALSE", "IMAGE_SELECTION", "LISTEN_AND_CHOOSE").contains(type)
        || ("LISTENING".equals(type) && !options.isEmpty())) answer.set("optionIds", key.path("optionIds"));
    else if ("MATCHING".equals(type)) answer.set("pairs", key.path("pairs"));
    else if ("REORDER_SENTENCE".equals(type) || "REORDER".equals(type)) answer.set("sequence", key.path("sequence"));
    else answer.put("text", key.path("acceptedAnswers").path(0).asText());
    if (!scoring.correct(type, options, key, answer))
      throw new IllegalStateException("Demo question has no usable answer for type " + type);
    return answer;
  }
}
