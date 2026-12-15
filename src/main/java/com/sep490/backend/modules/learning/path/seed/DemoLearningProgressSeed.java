/**
 * Tạo dữ liệu tiến độ học mẫu cho tài khoản demo.
 */
package com.sep490.backend.modules.learning.path.seed;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.sep490.backend.modules.learning.authoring.service.ActivityService;
import com.sep490.backend.modules.learning.course.service.CourseService;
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

/** One-time, transactional fixture built through the normal learner progress and quiz services. */
@Service
@RequiredArgsConstructor
public class DemoLearningProgressSeed {
  private static final List<String> CODES = List.of("BV-A1-00", "BV-A1-01");
  private final ContentStore db;
  private final CourseService courses;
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
        + "WHERE u.username='learnerdemo' AND u.email='learnerdemo@holavietnamese.com' FOR UPDATE");
    if (owned.isEmpty()) {
      if (db.count("SELECT COUNT(*) FROM users WHERE username='learnerdemo' OR email='learnerdemo@holavietnamese.com'") > 0)
        throw new IllegalStateException("Existing learnerdemo identity has no demo seed provenance; refusing to adopt it");
      return false;
    }
    long user = id(owned.getFirst(), "userId");
    db.one("SELECT id FROM users WHERE id=? FOR UPDATE", user);
    if ("COMPLETE".equals(owned.getFirst().get("status"))) {
      verifySeed(user);
      return false;
    }
    if (db.count("SELECT COUNT(*) FROM enrollments WHERE user_id=?", user) != 0
        || db.count("SELECT COUNT(*) FROM learning_path_courses WHERE user_id=?", user) != 0)
      throw new IllegalStateException("Incomplete demo seed has existing enrollments or path data; "
          + "use scripts/dev/reset-demo-data.ps1 for this system-owned account. enrollments="
          + db.count("SELECT COUNT(*) FROM enrollments WHERE user_id=?", user)
          + ", pathCourses=" + db.count("SELECT COUNT(*) FROM learning_path_courses WHERE user_id=?", user));

    var selected = CODES.stream().map(code -> {
      var rows = db.rows("SELECT id,final_assessment_quiz_id FROM courses WHERE code=? AND status='PUBLISHED'", code);
      if (rows.size() != 1 || rows.getFirst().get("finalAssessmentQuizId") == null)
        throw new IllegalStateException("Published demo course or final quiz missing: " + code);
      return rows.getFirst();
    }).toList();
    // With no path selected yet, both enrollments can be prepared through the normal
    // learner services. Path locking takes effect when the learner later applies a path.
    for (var course : selected) courses.enroll(user, id(course, "id"));
    for (var course : selected) seedCourse(user, id(course, "id"), id(course, "finalAssessmentQuizId"));

    // Onboarding, entry test, preferences and path application belong to the learner.
    if (db.count("SELECT COUNT(*) FROM learning_path_preferences WHERE user_id=?", user) != 0
        || db.count("SELECT COUNT(*) FROM learning_path_courses WHERE user_id=?", user) != 0
        || db.count("SELECT COUNT(*) FROM learning_path_assessments WHERE user_id=?", user) != 0)
      throw new IllegalStateException("Demo seed unexpectedly created a learning path");
    verifySeed(user);
    db.update("UPDATE demo_learning_seed_state SET status='COMPLETE',completed_at=CURRENT_TIMESTAMP WHERE user_id=?", user);
    return true;
  }

  private void seedCourse(long user, long course, long finalQuiz) {
    var lessons = db.rows("SELECT id FROM lessons WHERE course_id=? AND published=true ORDER BY lesson_order,id", course);
    if (lessons.isEmpty()) throw new IllegalStateException("Demo course has no published lessons: " + course);
    long completed = 0;
    long total = 0;
    for (var lesson : lessons) {
      for (var activity : db.rows("SELECT id,activity_type,content_json,quiz_id FROM lesson_activities "
          + "WHERE lesson_id=? AND status='PUBLISHED' ORDER BY order_index,id", id(lesson, "id"))) {
        total++;
        long activityId = id(activity, "id");
        if (activity.get("quizId") != null && id(activity, "quizId") == finalQuiz) continue;
        String type = activity.get("activityType").toString();
        try {
          if ("QUIZ".equals(type)) {
            if (activity.get("quizId") == null) throw new IllegalStateException("Unlinked quiz activity");
            completeQuiz(user, id(activity, "quizId"));
          } else {
            JsonNode answer = null;
            if (Set.of("MULTIPLE_CHOICE", "MULTIPLE_SELECT", "TRUE_FALSE", "FILL_BLANK", "MATCHING",
                "REORDER_SENTENCE", "REORDER", "IMAGE_SELECTION", "LISTEN_AND_CHOOSE", "LISTEN_AND_TYPE",
                "LISTENING", "TRANSLATION", "PRACTICE").contains(type)) {
              JsonNode content = db.json(activity.get("contentJson"));
              String questionType = ActivityService.questionType(type, content);
              answer = correctAnswer(questionType, content.path("options"), content.path("correctAnswer"));
            }
            if (!Boolean.TRUE.equals(activities.interact(user, activityId, answer, true).get("activityCompleted")))
              throw new IllegalStateException("Activity did not complete");
          }
        } catch (Exception ex) {
          throw new IllegalStateException("Demo seed failed: course=" + course + " lesson=" + id(lesson, "id")
              + " activity=" + activityId + " type=" + type
              + (activity.get("quizId") == null ? "" : " quiz=" + activity.get("quizId"))
              + " reason=" + ex.getMessage(), ex);
        }
        completed++;
      }
    }
    long finalActivities = db.count("SELECT COUNT(*) FROM lesson_activities a JOIN lessons l ON l.id=a.lesson_id"
        + " WHERE l.course_id=? AND l.published=true AND a.status='PUBLISHED' AND a.quiz_id=?", course, finalQuiz);
    if (total < 2 || completed != total - finalActivities
        || db.count("SELECT COUNT(*) FROM quiz_attempts WHERE user_id=? AND quiz_id=?", user, finalQuiz) != 0
        || db.count("SELECT COUNT(*) FROM enrollments WHERE user_id=? AND course_id=? AND status='COMPLETED'", user, course) != 0)
      throw new IllegalStateException("Demo course progress or final quiz state is inconsistent: " + course);
  }

  private void verifySeed(long user) {
    for (String code : CODES) {
      var course = db.rows("SELECT id,final_assessment_quiz_id FROM courses WHERE code=? AND status='PUBLISHED'", code);
      if (course.size() != 1 || course.getFirst().get("finalAssessmentQuizId") == null)
        throw new IllegalStateException("Demo seed verification: published course/final quiz missing: " + code);
      long courseId = id(course.getFirst(), "id"), finalQuiz = id(course.getFirst(), "finalAssessmentQuizId");
      if (db.count("SELECT COUNT(*) FROM enrollments WHERE user_id=? AND course_id=? AND status NOT IN ('CANCELLED','DROPPED')", user, courseId) != 1)
        throw new IllegalStateException("Demo seed verification: enrollment missing for " + code);
      long expected = db.count("SELECT COUNT(*) FROM lesson_activities a JOIN lessons l ON l.id=a.lesson_id"
          + " WHERE l.course_id=? AND l.published=true AND a.status='PUBLISHED' AND (a.quiz_id IS NULL OR a.quiz_id<>?)", courseId, finalQuiz);
      long done = db.count("SELECT COUNT(*) FROM activity_progress p JOIN lesson_activities a ON a.id=p.activity_id"
          + " JOIN lessons l ON l.id=a.lesson_id WHERE p.user_id=? AND l.course_id=? AND l.published=true"
          + " AND a.status='PUBLISHED' AND (a.quiz_id IS NULL OR a.quiz_id<>?) AND p.status='COMPLETED'", user, courseId, finalQuiz);
      if (expected == 0 || done != expected)
        throw new IllegalStateException("Demo seed verification: " + code + " activities " + done + "/" + expected);
      long expectedLessons = db.count("SELECT COUNT(*) FROM lessons l WHERE l.course_id=? AND l.published=true"
          + " AND NOT EXISTS(SELECT 1 FROM lesson_activities a WHERE a.lesson_id=l.id"
          + " AND a.status='PUBLISHED' AND a.is_required=true AND a.quiz_id=?)", courseId, finalQuiz);
      long completedLessons = db.count("SELECT COUNT(*) FROM lesson_progress lp JOIN enrollments e ON e.id=lp.enrollment_id"
          + " JOIN lessons l ON l.id=lp.lesson_id WHERE e.user_id=? AND e.course_id=? AND lp.status='COMPLETED'"
          + " AND l.published=true AND NOT EXISTS(SELECT 1 FROM lesson_activities a WHERE a.lesson_id=l.id"
          + " AND a.status='PUBLISHED' AND a.is_required=true AND a.quiz_id=?)", user, courseId, finalQuiz);
      if (expectedLessons == 0 || completedLessons != expectedLessons)
        throw new IllegalStateException("Demo seed verification: " + code + " lessons " + completedLessons + "/" + expectedLessons);
      long quizzesExpected = db.count("SELECT COUNT(DISTINCT a.quiz_id) FROM lesson_activities a JOIN lessons l ON l.id=a.lesson_id"
          + " WHERE l.course_id=? AND l.published=true AND a.status='PUBLISHED' AND a.quiz_id IS NOT NULL AND a.quiz_id<>?", courseId, finalQuiz);
      long quizzesPassed = db.count("SELECT COUNT(DISTINCT qa.quiz_id) FROM quiz_attempts qa JOIN quizzes q ON q.id=qa.quiz_id"
          + " WHERE qa.user_id=? AND q.course_id=? AND qa.quiz_id<>? AND qa.status='SUBMITTED' AND qa.passed=true", user, courseId, finalQuiz);
      if (quizzesPassed < quizzesExpected)
        throw new IllegalStateException("Demo seed verification: " + code + " lesson quizzes " + quizzesPassed + "/" + quizzesExpected);
    }
  }

  private void completeQuiz(long user, long quiz) {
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
