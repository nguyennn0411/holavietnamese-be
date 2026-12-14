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
    if ("COMPLETE".equals(owned.getFirst().get("status"))) return false;
    long user = id(owned.getFirst(), "userId");
    db.one("SELECT id FROM users WHERE id=? FOR UPDATE", user);
    if (db.count("SELECT COUNT(*) FROM enrollments WHERE user_id=?", user) != 0
        || db.count("SELECT COUNT(*) FROM learning_path_courses WHERE user_id=?", user) != 0)
      throw new IllegalStateException("Demo account already has learning data; refusing to overwrite it");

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
        if ("QUIZ".equals(type)) {
          if (activity.get("quizId") == null) throw new IllegalStateException("Unlinked demo quiz activity " + activityId);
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
            throw new IllegalStateException("Demo activity did not complete: " + activityId);
        }
        completed++;
      }
    }
    if (total < 2 || completed != total - 1
        || db.count("SELECT COUNT(*) FROM quiz_attempts WHERE user_id=? AND quiz_id=?", user, finalQuiz) != 0
        || db.count("SELECT COUNT(*) FROM enrollments WHERE user_id=? AND course_id=? AND status='COMPLETED'", user, course) != 0)
      throw new IllegalStateException("Demo course progress or final quiz state is inconsistent: " + course);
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
