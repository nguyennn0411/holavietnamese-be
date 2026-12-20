package com.sep490.backend.modules.learning.path.seed;

import com.sep490.backend.modules.auth.entity.User;
import com.sep490.backend.modules.auth.repository.UserRepository;
import com.sep490.backend.modules.learning.path.dto.LearningPathRequests;
import com.sep490.backend.modules.learning.path.service.LearningPathService;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import com.sep490.backend.modules.vocabulary.dto.request.VocabularyNotebookRequest;
import com.sep490.backend.modules.vocabulary.service.VocabularyNotebookService;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.sep490.backend.modules.learning.shared.repository.ContentStore.id;

/** One-time, separately transactional fixtures for the three additional demo learners. */
@Service
@RequiredArgsConstructor
public class AdditionalDemoLearnersSeed {
  private static final List<String> PREFERRED_WORDS = List.of(
      "Cảm ơn", "Xin lỗi", "Tạm biệt", "Bạn bè", "Gia đình", "Học tập",
      "Nhà", "Trường học", "Giáo viên", "Học sinh", "Việt Nam", "Tiếng Việt");
  private static final int[] REPETITIONS = {0, 0, 0, 0, 2, 3, 0, 1, 2, 3, 4, 5};
  private static final boolean[] DUE = {true, true, true, true, true, true,
      false, false, false, false, false, false};

  private final ContentStore db;
  private final UserRepository users;
  private final PasswordEncoder passwords;
  private final LearningPathService paths;
  private final DemoLearningProgressSeed progressSeed;
  private final VocabularyNotebookService notebook;
  private final Clock clock;

  @Value("${DEMO_LEARNER_PASSWORD:123456}")
  private String demoPassword;

  @Transactional
  public boolean seedLearningInProgress() {
    long user = createOrVerify("learnerdemo01", "Demo Learner – Learning in Progress", "A1_IN_PROGRESS");
    if (isComplete(user, "A1_IN_PROGRESS")) return false;
    List<Long> courseIds = setupPath(user, "A1");
    long course = courseIds.getFirst();
    var lessons = db.rows("SELECT id FROM lessons WHERE course_id=? AND published=true ORDER BY lesson_order,id", course);
    long chosenLesson = -1;
    for (int index = 0; index + 1 < lessons.size(); index++) {
      long lesson = id(lessons.get(index), "id");
      if (db.count("SELECT count(*) FROM lesson_activities a JOIN quizzes q ON q.id=a.quiz_id"
          + " WHERE a.lesson_id=? AND a.status='PUBLISHED' AND a.is_required=true"
          + " AND q.status='PUBLISHED' AND q.quiz_type<>'COURSE'", lesson) > 0) {
        chosenLesson = lesson;
        break;
      }
    }
    if (chosenLesson < 0) throw new IllegalStateException("No A1 lesson with a required quiz and successor");
    for (var lesson : lessons) {
      long lessonId = id(lesson, "id");
      if (lessonId == chosenLesson) break;
      completeLessonActivities(user, lessonId, null, null);
    }
    var pending = db.rows("SELECT id,quiz_id FROM lesson_activities WHERE lesson_id=?"
        + " AND status='PUBLISHED' AND is_required=true ORDER BY order_index,id", chosenLesson);
    Long pendingQuiz = pending.stream().filter(row -> row.get("quizId") != null)
        .map(row -> id(row, "quizId")).findFirst().orElseThrow();
    // Leave one activity before the quiz when the lesson has one.
    long quizActivity = pending.stream().filter(row -> row.get("quizId") != null)
        .map(row -> id(row, "id")).findFirst().orElseThrow();
    Long pendingActivity = null;
    for (var row : pending) {
      if (id(row, "id") == quizActivity) break;
      if (row.get("quizId") == null) pendingActivity = id(row, "id");
    }
    completeLessonActivities(user, chosenLesson, pendingActivity, pendingQuiz);
    if (db.count("SELECT count(*) FROM quiz_attempts WHERE user_id=? AND quiz_id=?", user, pendingQuiz) != 0)
      throw new IllegalStateException("The demonstration quiz already has an attempt");
    if (db.count("SELECT count(*) FROM lesson_progress p JOIN enrollments e ON e.id=p.enrollment_id"
        + " WHERE e.user_id=? AND p.lesson_id=? AND p.status='COMPLETED'", user, chosenLesson) != 0)
      throw new IllegalStateException("The demonstration lesson unexpectedly completed");
    seedNotebook(user);
    finish(user, "A1_IN_PROGRESS");
    return true;
  }

  @Transactional
  public boolean seedB1() {
    long user = createOrVerify("learnerdemo02", "Demo Learner – B1", "B1_READY");
    if (isComplete(user, "B1_READY")) return false;
    setupPath(user, "B1");
    finish(user, "B1_READY");
    return true;
  }

  @Transactional
  public boolean seedBeforeFinal() {
    long user = createOrVerify("learnerdemo03", "Demo Learner – Course Final Assessment", "A1_FINAL_READY");
    if (isComplete(user, "A1_FINAL_READY")) return false;
    List<Long> courseIds = setupPath(user, "A1");
    long lastCourse = courseIds.getLast();
    Long lastFinal = finalQuiz(lastCourse);
    if (lastFinal == null) throw new IllegalStateException("Last A1 course has no published final assessment");
    for (long course : courseIds) {
      Long finalId = finalQuiz(course);
      progressSeed.seedCourse(user, course, finalId, course != lastCourse);
    }
    if (db.count("SELECT count(*) FROM quiz_attempts WHERE user_id=? AND quiz_id=?", user, lastFinal) != 0)
      throw new IllegalStateException("Last course final assessment already has an attempt");
    if (db.count("SELECT count(*) FROM enrollments WHERE user_id=? AND course_id=? AND status='COMPLETED'",
        user, lastCourse) != 0)
      throw new IllegalStateException("Last course completed before its final assessment");
    if (db.count("SELECT count(*) FROM learning_path_assessments WHERE user_id=?", user) != 0)
      throw new IllegalStateException("Level assessment must not be started");
    finish(user, "A1_FINAL_READY");
    return true;
  }

  private long createOrVerify(String username, String fullName, String completeStatus) {
    String email = username + "@holavietnamese.com";
    var matching = db.rows("SELECT id,username,email,role FROM users WHERE username=? OR email=? FOR UPDATE",
        username, email);
    if (!matching.isEmpty()) {
      if (matching.size() != 1 || !username.equals(matching.getFirst().get("username"))
          || !email.equals(matching.getFirst().get("email"))
          || !"LEARNER".equals(matching.getFirst().get("role")))
        throw new IllegalStateException("Demo identity collision: " + username);
      long user = id(matching.getFirst(), "id");
      var state = db.rows("SELECT status FROM demo_learning_seed_state WHERE user_id=? FOR UPDATE", user);
      if (state.isEmpty()) throw new IllegalStateException("Demo account has no provenance: " + username);
      if (!"ACCOUNT_CREATED".equals(state.getFirst().get("status"))
          && !completeStatus.equals(state.getFirst().get("status")))
        throw new IllegalStateException("Unexpected demo provenance status: " + username);
      if ("ACCOUNT_CREATED".equals(state.getFirst().get("status")))
        throw new IllegalStateException("Incomplete demo fixture requires manual review: " + username);
      return user;
    }
    User demo = new User();
    demo.setUsername(username);
    demo.setEmail(email);
    demo.setFullName(fullName);
    demo.setPasswordHash(passwords.encode(demoPassword));
    demo.setRole("LEARNER");
    demo.setStatus("ACTIVE");
    demo.setEnabled(true);
    demo.setEmailVerified(true);
    demo.setLearningEmailEnabled(false);
    demo.setLearningReminderEmailEnabled(false);
    demo.setAchievementEmailEnabled(false);
    demo.setSystemEmailEnabled(false);
    users.saveAndFlush(demo);
    db.update("INSERT INTO demo_learning_seed_state(user_id,status) VALUES(?,'ACCOUNT_CREATED')", demo.getId());
    return demo.getId();
  }

  private boolean isComplete(long user, String status) {
    return status.equals(db.one("SELECT status FROM demo_learning_seed_state WHERE user_id=?", user).get("status"));
  }

  private List<Long> setupPath(long user, String level) {
    db.update("UPDATE users SET onboarding_completed=true,target_level=?,learning_goal='connection',"
        + " daily_learning_goal_minutes=15 WHERE id=?", level, user);
    paths.updatePreferences(user, new LearningPathRequests.Preferences(
        level, "USER_CONFIRMED", List.of("connection"), 15, null));
    @SuppressWarnings("unchecked")
    var courses = (List<Map<String,Object>>) paths.recommendation(user).get("courses");
    var ids = courses.stream().map(course -> id(course, "id")).toList();
    if (ids.isEmpty()) throw new IllegalStateException("No published " + level + " courses");
    paths.apply(user, ids);
    @SuppressWarnings("unchecked")
    var active = (List<Map<String,Object>>) paths.me(user).get("activePath");
    if (!active.stream().map(course -> id(course, "id")).toList().equals(ids))
      throw new IllegalStateException("Applied demo path differs from recommendation");
    return ids;
  }

  private Long finalQuiz(long course) {
    var rows = db.rows("SELECT q.id FROM courses c JOIN quizzes q ON"
        + " (q.id=c.final_assessment_quiz_id OR (q.course_id=c.id AND q.quiz_type='COURSE'))"
        + " WHERE c.id=? AND q.status='PUBLISHED'"
        + " ORDER BY CASE WHEN q.id=c.final_assessment_quiz_id THEN 0 ELSE 1 END,q.id LIMIT 1", course);
    return rows.isEmpty() ? null : id(rows.getFirst(), "id");
  }

  private void completeLessonActivities(long user, long lesson, Long stopActivity, Long stopQuiz) {
    for (var row : db.rows("SELECT id,activity_type,quiz_id FROM lesson_activities"
        + " WHERE lesson_id=? AND status='PUBLISHED' ORDER BY order_index,id", lesson)) {
      if (stopActivity != null && id(row, "id") == stopActivity) break;
      if (row.get("quizId") != null) {
        long quiz = id(row, "quizId");
        if (stopQuiz != null && quiz == stopQuiz) break;
        progressSeed.completeQuiz(user, quiz);
      } else {
        // The shared seed helper handles the activity answer formats and progress service.
        progressSeed.completeActivity(user, id(row, "id"));
      }
    }
  }

  private void seedNotebook(long user) {
    var words = db.rows("SELECT v.id,v.word,v.pronunciation,m.translation_en,m.definition_vi,m.definition_en"
        + " FROM vocabularies v JOIN vocabulary_meanings m ON m.id=(SELECT m2.id FROM vocabulary_meanings m2"
        + " WHERE m2.vocabulary_id=v.id ORDER BY m2.display_order,m2.id LIMIT 1)"
        + " WHERE v.status='PUBLISHED' AND v.cefr_level='A1' ORDER BY v.id").stream()
        .filter(word -> firstText(word, "translationEn", "definitionVi", "definitionEn") != null).toList();
    var picked = new ArrayList<Map<String,Object>>();
    for (String preferred : PREFERRED_WORDS) {
      words.stream().filter(word -> preferred.equalsIgnoreCase(String.valueOf(word.get("word")))
          && picked.stream().noneMatch(item -> String.valueOf(item.get("word"))
              .equalsIgnoreCase(String.valueOf(word.get("word")))))
          .findFirst().ifPresent(picked::add);
    }
    for (var word : words) {
      if (picked.size() == 12) break;
      if (picked.stream().noneMatch(item -> String.valueOf(item.get("word"))
          .equalsIgnoreCase(String.valueOf(word.get("word"))))) picked.add(word);
    }
    if (picked.size() != 12) throw new IllegalStateException("Fewer than 12 published A1 vocabulary words");
    Instant now = clock.instant();
    for (int index = 0; index < 12; index++) {
      var word = picked.get(index);
      String meaning = firstText(word, "translationEn", "definitionVi", "definitionEn");
      if (meaning == null) throw new IllegalStateException("Vocabulary has no notebook meaning: " + word.get("id"));
      var entry = notebook.add(user, new VocabularyNotebookRequest(null, String.valueOf(word.get("word")),
          meaning.length() > 1000 ? meaning.substring(0, 1000) : meaning,
          word.get("pronunciation") == null ? null : String.valueOf(word.get("pronunciation")),
          null, null, id(word, "id")));
      if (REPETITIONS[index] == 0 && index < 4) continue;
      seedReviewHistory(entry.id(), REPETITIONS[index], DUE[index], now);
    }
    if (db.count("SELECT count(*) FROM vocabulary_entries WHERE user_id=?", user) != 12)
      throw new IllegalStateException("Demo notebook did not contain 12 entries");
  }

  private String firstText(Map<String,Object> row, String... keys) {
    for (String key : keys) {
      Object value = row.get(key);
      if (value != null && !String.valueOf(value).isBlank()) return String.valueOf(value).strip();
    }
    return null;
  }

  void seedReviewHistory(long entry, int repetitions, boolean due, Instant now) {
    int reviews = Math.max(1, repetitions);
    long interval = repetitions == 0 ? 10 : 1440;
    for (int index = 2; index <= repetitions; index++) interval = Math.min(525600, Math.round(interval * 2.5));
    Instant last = due ? now.minus(interval + 60, ChronoUnit.MINUTES)
        : now.minus(5, ChronoUnit.MINUTES);
    var intervals = new long[reviews];
    if (repetitions == 0) intervals[0] = 10;
    else {
      intervals[0] = 1440;
      for (int index = 1; index < reviews; index++)
        intervals[index] = Math.min(525600, Math.round(intervals[index - 1] * 2.5));
    }
    Instant[] reviewed = new Instant[reviews];
    reviewed[reviews - 1] = last;
    for (int index = reviews - 2; index >= 0; index--)
      reviewed[index] = reviewed[index + 1].minus(intervals[index], ChronoUnit.MINUTES);
    for (int index = 0; index < reviews; index++) {
      Instant next = reviewed[index].plus(intervals[index], ChronoUnit.MINUTES);
      db.update("INSERT INTO vocabulary_review_logs(vocabulary_entry_id,session_id,rating,reviewed_at,"
          + " next_review_at,interval_minutes) VALUES(?,?,?,?,?,?)", entry, UUID.randomUUID().toString(),
          repetitions == 0 ? "AGAIN" : "GOOD", Timestamp.from(reviewed[index]),
          Timestamp.from(next), intervals[index]);
    }
    db.update("INSERT INTO vocabulary_review_states(vocabulary_entry_id,repetition_count,interval_minutes,"
        + " ease_factor,lapse_count,last_reviewed_at,next_review_at,updated_at) VALUES(?,?,?,?,?,?,?,?)",
        entry, repetitions, interval, 2.50, repetitions == 0 ? 1 : 0,
        Timestamp.from(last), Timestamp.from(last.plus(interval, ChronoUnit.MINUTES)), Timestamp.from(now));
  }

  private void finish(long user, String status) {
    db.update("UPDATE demo_learning_seed_state SET status=?,completed_at=CURRENT_TIMESTAMP WHERE user_id=?",
        status, user);
  }
}
