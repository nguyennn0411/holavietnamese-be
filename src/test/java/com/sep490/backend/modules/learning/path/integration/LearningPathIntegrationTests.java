package com.sep490.backend.modules.learning.path.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.databind.JsonNode;
import com.sep490.backend.common.exception.ContentException;
import com.sep490.backend.modules.auth.dto.request.UserRegisterRequest;
import com.sep490.backend.modules.auth.service.UserService;
import com.sep490.backend.modules.learning.path.dto.LearningPathRequests;
import com.sep490.backend.modules.learning.path.service.LearningPathAssessmentService;
import com.sep490.backend.modules.learning.path.service.LearningPathService;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/**
 * Kiểm thử Learning Path, đánh giá nâng trình độ và tiến độ trên database.
 * Loại kiểm thử: Integration Test với Spring context.
 * Bao gồm mở khóa, retry, đổi lộ trình, khử câu trùng và đề xuất theo mức/mục tiêu.
 */
@SpringBootTest
@Transactional
class LearningPathIntegrationTests {
  @Autowired ContentStore db;
  @Autowired LearningPathService paths;
  @Autowired LearningPathAssessmentService assessments;
  @Autowired UserService users;

  // Trường hợp: Học viên A1 hoàn thành hai khóa, thi sai một câu rồi thi lại đạt 100%.
  // Mong đợi: Đánh giá khóa trước khi xong khóa, lần đầu 50% NEEDS_REVIEW;
  // lần sau hoàn thành lộ trình, chỉ một thông báo và mở khóa A2.
  @Test
  void gradesTheActivePathAndUnlocksTheNextLevelOnce() {
    db.update("UPDATE courses SET status='DRAFT' WHERE status='PUBLISHED'");
    long learner = user("A1");
    long first = course("PATH-A1-1", "Greetings", "A1", "PUBLISHED");
    long second = course("PATH-A1-2", "Introductions", "A1", "PUBLISHED");
    long next = course("PATH-A2", "Conversations", "A2", "PUBLISHED");
    long firstLesson = lesson(first, module(first, "PATH-M1"), "PATH-L1", 1);
    long secondLesson = lesson(second, module(second, "PATH-M2"), "PATH-L2", 1);
    lesson(next, module(next, "PATH-M3"), "PATH-L3", 1);
    long question1 = addPathQuestion(first, firstLesson, "How do you say hello?");
    long question2 = addPathQuestion(second, secondLesson, "How do you introduce yourself?");

    var active = paths.apply(learner, List.of(first, second));
    long revision = ((Number) pref(active, "pathRevision")).longValue();
    completeLesson(learner, first, firstLesson);
    assertThat(cast(assessments.me(learner).get("finalAssessment"))).containsEntry("status", "LOCKED");
    assertThatThrownBy(() -> assessments.start(learner, revision)).isInstanceOf(ContentException.class);
    assertThatThrownBy(() -> assessments.advance(learner, revision)).isInstanceOf(ContentException.class);
    completeLesson(learner, second, secondLesson);

    var attempt = assessments.start(learner, revision);
    var publicQuestions = (List<?>) attempt.get("questions");
    assertThat(publicQuestions).hasSize(2);
    assertThat(cast(publicQuestions.getFirst())).doesNotContainKeys("correctAnswer", "correctAnswerJson");
    long firstAttempt = ((Number) attempt.get("attemptNumber")).longValue();
    JsonNode right = db.json("{\"optionIds\":[\"yes\"]}");
    JsonNode wrong = db.json("{\"optionIds\":[\"no\"]}");
    var failed = assessments.submit(learner, new LearningPathRequests.AssessmentSubmission(
        revision, firstAttempt, Map.of(question1, right, question2, wrong)));
    var failedAssessment = cast(failed.get("finalAssessment"));
    assertThat(failedAssessment).containsEntry("status", "NEEDS_REVIEW").containsEntry("score", 50);
    assertThat(((JsonNode) failedAssessment.get("review")).get(0).path("lesson").path("id").asLong())
        .isEqualTo(secondLesson);

    var retry = assessments.start(learner, revision);
    long secondAttempt = ((Number) retry.get("attemptNumber")).longValue();
    assertThat(secondAttempt).isGreaterThan(firstAttempt);
    assertThatThrownBy(() -> assessments.submit(learner, new LearningPathRequests.AssessmentSubmission(
        revision, firstAttempt, Map.of(question1, right, question2, right)))).isInstanceOf(ContentException.class);
    var submission = new LearningPathRequests.AssessmentSubmission(
        revision, secondAttempt, Map.of(question1, right, question2, right));
    assertThat(assessments.submit(learner, submission)).containsEntry("pathStatus", "COMPLETED");
    assertThat(cast(assessments.submit(learner, submission).get("finalAssessment"))).containsEntry("nextLevel", "A2");
    assertThat(db.count("SELECT COUNT(*) FROM notifications WHERE user_id=? AND event_key=?",
        learner, "LEARNING_PATH_COMPLETED:" + learner + ":" + revision)).isEqualTo(1);

    var advanced = assessments.advance(learner, revision);
    assertThat(courseId(advanced, "activeCourse")).isEqualTo(next);
    assertThat(advanced).containsEntry("pathStatus", "IN_PROGRESS");
    assertThat(db.count("SELECT COUNT(*) FROM learning_path_assessments WHERE user_id=? AND status='COMPLETED'",
        learner)).isEqualTo(1);
  }

  // Trường hợp: Học viên đổi thứ tự cùng tập khóa khi đang làm bài, rồi thay một khóa.
  // Mong đợi: Đổi thứ tự không tăng revision; thay khóa hủy bài đang mở,
  // giữ tiến độ bài cũ và khi chọn lại khóa cũ bài đánh giá có thể mở.
  @Test
  void changingSelectedCoursesCancelsOnlyTheOpenAssessmentAndKeepsCourseProgress() {
    long learner = user("A1");
    long first = course("SWAP-A1-1", "Greetings", "A1", "PUBLISHED");
    long removed = course("SWAP-A1-2", "Introductions", "A1", "PUBLISHED");
    long replacement = course("SWAP-A1-3", "Daily life", "A1", "PUBLISHED");
    long firstLesson = lesson(first, module(first, "SWAP-M1"), "SWAP-L1", 1);
    long removedLesson = lesson(removed, module(removed, "SWAP-M2"), "SWAP-L2", 1);
    lesson(replacement, module(replacement, "SWAP-M3"), "SWAP-L3", 1);
    addPathQuestion(first, firstLesson, "Which phrase is a greeting?");
    addPathQuestion(removed, removedLesson, "Which phrase introduces your name?");

    var applied = paths.apply(learner, List.of(first, removed));
    long revision = ((Number) pref(applied, "pathRevision")).longValue();
    completeLesson(learner, first, firstLesson);
    completeLesson(learner, removed, removedLesson);
    var attempt = assessments.start(learner, revision);
    long attemptNumber = ((Number) attempt.get("attemptNumber")).longValue();

    var samePath = paths.apply(learner, List.of(removed, first));
    assertThat(((Number) pref(samePath, "pathRevision")).longValue()).isEqualTo(revision);
    assertThat(cast(assessments.me(learner).get("finalAssessment"))).containsEntry("status", "IN_PROGRESS");

    var changed = paths.apply(learner, List.of(first, replacement));
    assertThat(((Number) pref(changed, "pathRevision")).longValue()).isGreaterThan(revision);
    assertThat((List<Map<String, Object>>) changed.get("activePath")).extracting("id")
        .containsExactly(first, replacement);
    assertThat(db.one("SELECT status,score_percent FROM learning_path_assessments WHERE user_id=? AND path_revision=?",
        learner, revision)).containsEntry("status", "CANCELLED").containsEntry("scorePercent", null);
    assertThatThrownBy(() -> assessments.submit(learner,
        new LearningPathRequests.AssessmentSubmission(revision, attemptNumber, Map.of())))
        .isInstanceOf(ContentException.class);
    assertThat(cast(assessments.me(learner).get("finalAssessment"))).containsEntry("status", "LOCKED");

    var restored = paths.apply(learner, List.of(first, removed));
    assertThat(cast(restored.get("progress"))).containsEntry("completedLessons", 2L);
    assertThat(cast(assessments.me(learner).get("finalAssessment"))).containsEntry("status", "AVAILABLE");
  }

  // Trường hợp: Học viên A2 xong bài nhưng chưa đậu quiz cuối khóa, sau đó đậu quiz
  // và đánh giá Learning Path để chọn khóa B1.
  // Mong đợi: Đánh giá bị khóa trước quiz, mở sau quiz; đậu đánh giá cho nâng B1,
  // lộ trình mới chọn đúng khóa B1 và chỉ một thông báo nâng trình độ.
  @Test
  void enforcesCourseFinalQuizAndProposesB1PathAfterCompletingA2() {
    db.update("UPDATE courses SET status='DRAFT' WHERE status='PUBLISHED'");
    long learner = user("A2");
    long a2First = course("A2-WORK-1", "A2 Daily Workplace", "A2", "PUBLISHED");
    long a2Second = course("A2-WORK-2", "A2 Practical Life", "A2", "PUBLISHED");
    long b1First = course("B1-WORK-1", "B1 Independent Vietnamese", "B1", "PUBLISHED");
    long b1Second = course("B1-WORK-2", "B1 Workplace Communication", "B1", "PUBLISHED");

    long a2Lesson1 = lesson(a2First, module(a2First, "A2-M1"), "A2-L1", 1);
    long a2Lesson2 = lesson(a2Second, module(a2Second, "A2-M2"), "A2-L2", 1);
    lesson(b1First, module(b1First, "B1-M1"), "B1-L1", 1);
    lesson(b1Second, module(b1Second, "B1-M2"), "B1-L2", 1);

    long q1 = addPathQuestion(a2First, a2Lesson1, "A2 review question 1?");
    long q2 = addPathQuestion(a2Second, a2Lesson2, "A2 review question 2?");
    long courseFinalQuiz = db.insert(
        "INSERT INTO quizzes(title,quiz_type,course_id,passing_score,status) VALUES('A2 Final','COURSE',?,70,'PUBLISHED')",
        a2First);
    db.update("UPDATE courses SET final_assessment_quiz_id=? WHERE id=?", courseFinalQuiz, a2First);

    var applied = paths.apply(learner, List.of(a2First, a2Second));
    long revision = ((Number) pref(applied, "pathRevision")).longValue();
    completeLesson(learner, a2First, a2Lesson1);
    completeLesson(learner, a2Second, a2Lesson2);

    // Course 1 still requires passing its course final quiz before unlocking path assessment.
    var beforeQuiz = assessments.me(learner);
    var beforeAssessment = cast(beforeQuiz.get("finalAssessment"));
    var beforeProgression = cast(beforeQuiz.get("progression"));
    assertThat(beforeAssessment).containsEntry("status", "LOCKED");
    assertThat(beforeProgression).containsEntry("state", "IN_PROGRESS")
        .containsEntry("currentLevel", "A2")
        .containsEntry("nextLevel", "B1")
        .containsEntry("canAdvance", false);
    assertThat((List<Map<String, Object>>) beforeProgression.get("nextCourses"))
        .extracting("id").containsExactlyInAnyOrder(b1First, b1Second);
    assertThat((List<Map<String, Object>>) beforeProgression.get("remainingCourses"))
        .singleElement()
        .satisfies(item -> assertThat(item).containsEntry("id", a2First).containsEntry("quizPending", true));

    // Pass course final quiz -> unlocks final path assessment.
    db.insert("INSERT INTO quiz_attempts(quiz_id,user_id,quiz_version,quiz_title,passing_score,status,score,max_score,percentage,passed,started_at,submitted_at)"
        + " VALUES(?,?,1,'A2 Final',70,'SUBMITTED',90,100,90,true,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP)", courseFinalQuiz, learner);

    var afterQuiz = assessments.me(learner);
    assertThat(cast(afterQuiz.get("finalAssessment"))).containsEntry("status", "AVAILABLE");
    assertThat(cast(afterQuiz.get("progression"))).containsEntry("state", "READY_FOR_ASSESSMENT");
    assertThat(cast(afterQuiz.get("progress")))
        .containsEntry("allCoursesCompleted", true)
        .containsEntry("passedQuizzes", 1L);

    // Pass path final assessment -> unlocks B1 recommendation and allows choosing B1 courses.
    var attempt = assessments.start(learner, revision);
    long attemptNumber = ((Number) attempt.get("attemptNumber")).longValue();
    JsonNode right = db.json("{\"optionIds\":[\"yes\"]}");
    var passed = assessments.submit(learner, new LearningPathRequests.AssessmentSubmission(
        revision, attemptNumber, Map.of(q1, right, q2, right)));
    assertThat(cast(passed.get("progression")))
        .containsEntry("state", "READY_TO_ADVANCE")
        .containsEntry("canAdvance", true)
        .containsEntry("nextLevel", "B1");

    var advanced = assessments.advance(learner, revision, List.of(b1Second));
    assertThat(pref(advanced, "level")).isEqualTo("B1");
    assertThat(courseId(advanced, "activeCourse")).isEqualTo(b1Second);
    assertThat((List<Map<String, Object>>) advanced.get("activePath")).extracting("id").containsExactly(b1Second);
    assertThat(cast(advanced.get("progression")))
        .containsEntry("currentLevel", "B1")
        .containsEntry("nextLevel", "B2");
    assertThat(db.count("SELECT COUNT(*) FROM notifications WHERE user_id=? AND event_key=?",
        learner, "LEARNING_PATH_ADVANCED:" + learner + ":" + revision + ":B1")).isEqualTo(1);
  }

  // Trường hợp: Lộ trình A2 hoàn thành nhưng không có câu hỏi cho đánh giá cuối.
  // Mong đợi: Đánh giá UNAVAILABLE nhưng cho phép nâng thẳng B1 và chọn khóa tiếp.
  @Test
  void allowsDirectPromotionToNextLevelWhenCompletedPathHasNoAssessmentQuestions() {
    db.update("UPDATE courses SET status='DRAFT' WHERE status='PUBLISHED'");
    long learner = user("A2");
    long a2Course = course("A2-NOQ", "A2 Listening Without Quiz", "A2", "PUBLISHED");
    long b1Course = course("B1-NEXT", "B1 Next Step", "B1", "PUBLISHED");
    long a2Lesson = lesson(a2Course, module(a2Course, "A2-NOQ-M1"), "A2-NOQ-L1", 1);
    lesson(b1Course, module(b1Course, "B1-NEXT-M1"), "B1-NEXT-L1", 1);

    var applied = paths.apply(learner, List.of(a2Course));
    long revision = ((Number) pref(applied, "pathRevision")).longValue();
    completeLesson(learner, a2Course, a2Lesson);

    var state = assessments.me(learner);
    assertThat(state).containsEntry("pathStatus", "COMPLETED");
    assertThat(cast(state.get("finalAssessment")))
        .containsEntry("status", "UNAVAILABLE")
        .containsEntry("canAdvanceWithoutAssessment", true)
        .containsEntry("nextLevel", "B1");
    assertThat(cast(state.get("progression")))
        .containsEntry("state", "READY_TO_ADVANCE")
        .containsEntry("canAdvance", true);

    var promoted = assessments.advance(learner, revision, null);
    assertThat(pref(promoted, "level")).isEqualTo("B1");
    assertThat(courseId(promoted, "activeCourse")).isEqualTo(b1Course);
  }

  // Trường hợp: Câu cùng nội dung lặp trong và giữa hai khóa;
  // snapshot lượt làm cũ cũng chứa câu lặp với ID/option khác.
  // Mong đợi: Bài mới chỉ có ba câu khác nhau và khi mở lại snapshot được làm sạch.
  @Test
  void deduplicatesIdenticalQuestionsWithinAndAcrossCoursesAndSanitizesInProgressAttempts() {
    db.update("UPDATE courses SET status='DRAFT' WHERE status='PUBLISHED'");
    long learner = user("A1");
    long course1 = course("DEDUP-A1-1", "A1 Foundations", "A1", "PUBLISHED");
    long course2 = course("DEDUP-A1-2", "A1 Greetings", "A1", "PUBLISHED");
    long lesson1 = lesson(course1, module(course1, "DEDUP-M1"), "DEDUP-L1", 1);
    long lesson2 = lesson(course2, module(course2, "DEDUP-M2"), "DEDUP-L2", 1);

    // Same question content added twice in course 1 (different question rows) and repeated in course 2.
    long q1Original = addPathQuestion(course1, lesson1, "What does Xin chào mean?");
    addPathQuestion(course1, lesson1, "  what does   Xin chào mean? ");
    long q1Unique = addPathQuestion(course1, lesson1, "How do you say thank you?");
    addPathQuestion(course2, lesson2, "What does Xin chào mean?");
    long q2Unique = addPathQuestion(course2, lesson2, "How do you say goodbye?");

    var applied = paths.apply(learner, List.of(course1, course2));
    long revision = ((Number) pref(applied, "pathRevision")).longValue();
    completeLesson(learner, course1, lesson1);
    completeLesson(learner, course2, lesson2);

    var attempt = assessments.start(learner, revision);
    @SuppressWarnings("unchecked")
    var questions = (List<Map<String, Object>>) attempt.get("questions");
    assertThat(questions).hasSize(3);
    assertThat(questions)
        .extracting(q -> ((JsonNode) q.get("questionId")).asLong())
        .containsExactlyInAnyOrder(q1Original, q1Unique, q2Unique);

    // Simulate a legacy IN_PROGRESS snapshot containing duplicate content; resuming start() must clean it.
    String duplicatedJson = db.encode(List.of(
        Map.of("questionId", q1Original, "questionType", "MULTIPLE_CHOICE",
            "prompt", "What does Xin chào mean?",
            "options", List.of(Map.of("id", "yes", "text", "Yes"), Map.of("id", "no", "text", "No")),
            "correctAnswer", Map.of("optionIds", List.of("yes")),
            "courseId", course1, "lessonId", lesson1),
        Map.of("questionId", 999999L, "questionType", "MULTIPLE_CHOICE",
            "prompt", "What does Xin chào mean?",
            "options", List.of(Map.of("id", "a", "text", "Yes"), Map.of("id", "b", "text", "No")),
            "correctAnswer", Map.of("optionIds", List.of("a")),
            "courseId", course2, "lessonId", lesson2)));
    db.update("UPDATE learning_path_assessments SET questions_json=? WHERE user_id=? AND path_revision=?",
        duplicatedJson, learner, revision);

    var resumed = assessments.start(learner, revision);
    @SuppressWarnings("unchecked")
    var resumedQuestions = (List<Map<String, Object>>) resumed.get("questions");
    assertThat(resumedQuestions).hasSize(3);
    assertThat(resumedQuestions)
        .extracting(q -> ((JsonNode) q.get("questionId")).asLong())
        .doesNotHaveDuplicates()
        .containsExactlyInAnyOrder(q1Original, q1Unique, q2Unique);
  }

  // Trường hợp: Đăng ký tài khoản với ba đáp án thử trình độ, hai đáp án đúng.
  // Mong đợi: Kết quả đã chấm lưu 2/3 trong trialResult.
  @Test
  void savesOnlyTheGradedTrialResultOnRegistration() {
    String username = "trial_" + UUID.randomUUID().toString().substring(0, 8);
    var learner = users.register(UserRegisterRequest.builder()
        .username(username).email(username + "@learning-path.test").password("Dawn!River482")
        .trialAnswers(List.of(1, 2, 2)).build());
    long user = ((Number) db.one("SELECT id FROM users WHERE username=?", learner.getUsername()).get("id")).longValue();
    assertThat(cast(assessments.me(user).get("trialResult")))
        .containsEntry("correctAnswers", 2).containsEntry("totalQuestions", 3);
  }

  private long addPathQuestion(long course, long lesson, String prompt) {
    long quiz = db.insert("INSERT INTO quizzes(title,quiz_type,course_id,lesson_id,passing_score,status)"
        + " VALUES(?,'LESSON',?,?,70,'PUBLISHED')", prompt, course, lesson);
    long question = db.insert("INSERT INTO questions(question_type,prompt,difficulty,status)"
        + " VALUES('MULTIPLE_CHOICE',?,'A1','PUBLISHED')", prompt);
    long version = db.insert("INSERT INTO question_versions(question_id,version_number,question_type,prompt,"
        + " difficulty,correct_answer_json,options_snapshot_json) VALUES(?,1,'MULTIPLE_CHOICE',?,'A1',?,?)",
        question, prompt, "{\"optionIds\":[\"yes\"]}", "[{\"id\":\"yes\",\"text\":\"Yes\"},{\"id\":\"no\",\"text\":\"No\"}]");
    db.update("INSERT INTO quiz_questions(quiz_id,question_id,order_index,points) VALUES(?,?,1,1)", quiz, question);
    return version;
  }

  private void completeLesson(long user, long course, long lesson) {
    long enrollment = ((Number) db.one("SELECT id FROM enrollments WHERE user_id=? AND course_id=?", user, course).get("id")).longValue();
    db.insert("INSERT INTO lesson_progress(enrollment_id,lesson_id,status,started_at,completed_at,progress_percent)"
        + " VALUES(?,?,'COMPLETED',CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,100)", enrollment, lesson);
  }

  // Trường hợp: Onboarding A1, Placement B1 mới/cũ, người dùng xác nhận C1
  // và hồ sơ có B2 khi onboarding gợi A1.
  // Mong đợi: Mức mới ưu tiên đúng nguồn/thời điểm, khóa đề xuất đúng level;
  // khóa DRAFT không được đề xuất.
  @Test
  void resolvesLevelPriorityAndRecommendsPublishedCourseRanges() {
    db.update("UPDATE courses SET status='DRAFT' WHERE status='PUBLISHED'");
    long learner = user(null);
    long ranged = course("A1-A2-" + UUID.randomUUID(), "Vietnamese Foundations A1-A2", "A1", "PUBLISHED");
    long b1Course = course("B1-" + UUID.randomUUID(), "Independent Vietnamese", "B1", "PUBLISHED");
    long b2Course = course("B2-" + UUID.randomUUID(), "Upper Intermediate Vietnamese", "B2", "PUBLISHED");
    long c1Course = course("C1-" + UUID.randomUUID(), "Advanced Vietnamese", "C1", "PUBLISHED");
    course("DRAFT-" + UUID.randomUUID(), "Draft A1", "A1", "DRAFT");

    assertThat(paths.me(learner).get("requiresLevel")).isEqualTo(true);

    Map<String,Object> onboarding = paths.updatePreferences(learner,
        new LearningPathRequests.Preferences("A1", "ONBOARDING", List.of("daily communication"), 15, null));
    assertThat(pref(onboarding, "level")).isEqualTo("A1");
    assertThat(pref(onboarding, "levelSource")).isEqualTo("ONBOARDING");
    assertThat(courseId(onboarding, "recommendation", "recommendedCourse")).isEqualTo(ranged);
    assertThat(pref(paths.me(learner), "level")).isEqualTo("A1");

    Instant latest = Instant.parse("2026-10-24T03:00:00Z");
    Map<String,Object> placement = paths.updatePreferences(learner,
        new LearningPathRequests.Preferences("B1", "PLACEMENT", null, null, latest));
    assertThat(pref(placement, "level")).isEqualTo("B1");
    assertThat(pref(placement, "levelSource")).isEqualTo("PLACEMENT");
    assertThat(courseId(placement, "recommendation", "recommendedCourse")).isEqualTo(b1Course);

    Map<String,Object> stale = paths.updatePreferences(learner,
        new LearningPathRequests.Preferences("A1", "PLACEMENT", null, null, latest.minusSeconds(60)));
    assertThat(pref(stale, "level")).isEqualTo("B1");

    Map<String,Object> confirmed = paths.updatePreferences(learner,
        new LearningPathRequests.Preferences("C1", "USER_CONFIRMED", null, null, null));
    assertThat(pref(confirmed, "level")).isEqualTo("C1");
    assertThat(pref(confirmed, "levelSource")).isEqualTo("USER_CONFIRMED");
    assertThat(courseId(confirmed, "recommendation", "recommendedCourse")).isEqualTo(c1Course);

    long profiledLearner = user("B2");
    Map<String,Object> profileWinsOnboarding = paths.updatePreferences(profiledLearner,
        new LearningPathRequests.Preferences("A1", "ONBOARDING", null, null, null));
    assertThat(pref(profileWinsOnboarding, "level")).isEqualTo("B2");
    assertThat(pref(profileWinsOnboarding, "levelSource")).isEqualTo("PROFILE");
    assertThat(courseId(profileWinsOnboarding, "recommendation", "recommendedCourse")).isEqualTo(b2Course);
    assertThat(pref(paths.me(profiledLearner), "level")).isEqualTo("B2");
  }

  // Trường hợp: Áp dụng cùng lộ trình hai lần khi học viên đã có tiến độ ở khóa cũ.
  // Mong đợi: Revision không tăng, khóa mới thành active; enrollment/tiến độ khóa cũ
  // còn nguyên, vẫn trong continueLearning và học viên khác không thấy dữ liệu đó.
  @Test
  void applyingPathIsIdempotentAndPreservesExistingCourseProgress() {
    long learner = user("A1");
    long oldCourse = course("OLD-" + UUID.randomUUID(), "Existing course", "A1", "PUBLISHED");
    long oldModule = module(oldCourse, "OLD-M-" + UUID.randomUUID());
    long oldLesson = lesson(oldCourse, oldModule, "OLD-L-" + UUID.randomUUID(), 1);
    long enrollment = db.insert("INSERT INTO enrollments(user_id,course_id,enrolled_at,status,last_accessed_lesson_id,last_accessed_at)"
        + " VALUES(?,?,CURRENT_TIMESTAMP,'ACTIVE',?,CURRENT_TIMESTAMP)", learner, oldCourse, oldLesson);
    db.insert("INSERT INTO lesson_progress(enrollment_id,lesson_id,status,started_at,completed_at,progress_percent)"
        + " VALUES(?,?,'COMPLETED',CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,100)", enrollment, oldLesson);

    long newCourse = course("NEW-" + UUID.randomUUID(), "Recommended course", "A1", "PUBLISHED");
    long newModule = module(newCourse, "NEW-M-" + UUID.randomUUID());
    lesson(newCourse, newModule, "NEW-L-" + UUID.randomUUID(), 1);
    long nextCourse = course("NEXT-" + UUID.randomUUID(), "Next recommended course", "A1", "PUBLISHED");

    Map<String,Object> first = paths.apply(learner, List.of(newCourse, nextCourse));
    long version = ((Number) pref(first, "preferenceVersion")).longValue();
    Map<String,Object> second = paths.apply(learner, List.of(newCourse, nextCourse));

    assertThat(courseId(second, "activeCourse")).isEqualTo(newCourse);
    assertThat(pref(second, "level")).isEqualTo("A1");
    assertThat(pref(second, "levelSource")).isEqualTo("PROFILE");
    assertThat(((Number) pref(second, "preferenceVersion")).longValue()).isEqualTo(version);
    assertThat(((List<Map<String,Object>>) second.get("activePath"))).extracting("id")
        .containsExactly(newCourse, nextCourse);
    assertThat(db.count("SELECT count(*) FROM enrollments WHERE id=? AND user_id=?", enrollment, learner)).isEqualTo(1);
    assertThat(db.count("SELECT count(*) FROM lesson_progress WHERE enrollment_id=? AND status='COMPLETED'", enrollment)).isEqualTo(1);
    assertThat(((List<Map<String,Object>>) second.get("continueLearning")))
        .anyMatch(item -> ((Number) item.get("id")).longValue() == oldCourse);

    Map<String,Object> refreshed = paths.me(learner);
    assertThat(courseId(refreshed, "activeCourse")).isEqualTo(newCourse);
    assertThat(((List<Map<String,Object>>) refreshed.get("activePath"))).extracting("id")
        .containsExactly(newCourse, nextCourse);
    assertThat(((Number) ((Map<?,?>) refreshed.get("progress")).get("completedLessons")).longValue()).isZero();
    assertThat(db.count("SELECT count(*) FROM lesson_progress WHERE enrollment_id=? AND status='COMPLETED'", enrollment)).isEqualTo(1);
    assertThat(((List<Map<String,Object>>) refreshed.get("continueLearning")))
        .anyMatch(item -> ((Number) item.get("id")).longValue() == oldCourse);

    Map<String,Object> otherLearner = paths.me(user("A1"));
    assertThat(otherLearner.get("activeCourse")).isNull();
    assertThat((List<?>) otherLearner.get("continueLearning")).isEmpty();
  }

  // Trường hợp: A2 có khóa chung, du lịch và công việc; đổi thứ tự hai mục tiêu onboarding.
  // Mong đợi: Khóa khớp mục tiêu đầu được ưu tiên thay vì khóa chung.
  @Test
  void ranksSameLevelCoursesByPrimaryAndSecondaryOnboardingGoals() {
    long learner = user(null);
    long generic = course("GENERIC-" + UUID.randomUUID(), "Vietnamese A2 foundations", "A2", "PUBLISHED");
    long travel = course("TRAVEL-" + UUID.randomUUID(), "Giao thông và phương tiện", "A2", "PUBLISHED");
    long work = course("WORK-" + UUID.randomUUID(), "School, study and occupations", "A2", "PUBLISHED");

    Map<String,Object> travelFirst = paths.updatePreferences(learner,
        new LearningPathRequests.Preferences("A2", "ONBOARDING", List.of("travel", "work"), 15, null));
    assertThat(courseId(travelFirst, "recommendation", "recommendedCourse")).isEqualTo(travel);
    assertThat(recommendationCourse(travelFirst).get("recommendationReason")).isEqualTo("LEVEL_AND_GOAL_MATCH");
    assertThat((List<Map<String,Object>>) cast(travelFirst.get("recommendation")).get("recommendedPath"))
        .extracting("id").contains(travel, work, generic);

    Map<String,Object> workFirst = paths.updatePreferences(learner,
        new LearningPathRequests.Preferences(null, null, List.of("work", "travel"), null, null));
    assertThat(courseId(workFirst, "recommendation", "recommendedCourse")).isEqualTo(work);
    assertThat(courseId(workFirst, "recommendation", "recommendedCourse")).isNotEqualTo(generic);
  }

  // Trường hợp: Học viên C1 chỉ có khóa A1 xuất bản gần nhất về mức.
  // Mong đợi: Không đề xuất khóa khớp C1; trả một tùy chọn NEAREST_LEVEL có giải thích.
  @Test
  void returnsAnEmptyExactMatchWithExplainedNearestOptions() {
    db.update("UPDATE courses SET status='DRAFT' WHERE status='PUBLISHED'");
    long nearest = course("NEAREST-A1-" + UUID.randomUUID(), "Nearest beginner course", "A1", "PUBLISHED");
    long learner = user("C1");

    Map<String,Object> result = paths.me(learner);
    Map<String,Object> recommendation = cast(result.get("recommendation"));

    assertThat(recommendation.get("recommendedCourse")).isNull();
    assertThat((List<?>) recommendation.get("courses")).isEmpty();
    assertThat((List<Map<String,Object>>) recommendation.get("nearestCourses"))
        .singleElement()
        .satisfies(option -> {
          assertThat(((Number) option.get("id")).longValue()).isEqualTo(nearest);
          assertThat(option.get("recommendationReason")).isEqualTo("NEAREST_LEVEL");
        });
  }

  private long user(String level) {
    return db.insert("INSERT INTO users(email,password_hash,enabled,target_level) VALUES(?,'test',true,?)",
        UUID.randomUUID() + "@learning-path.test", level);
  }

  private long course(String code, String title, String level, String status) {
    return db.insert("INSERT INTO courses(code,slug,title,description,level,estimated_duration,status) VALUES(?,?,?,?,?,60,?)",
        code, code.toLowerCase(), title, title + " description", level, status);
  }

  private long module(long course, String code) {
    return db.insert("INSERT INTO course_units(course_id,code,title_en,title_vi,description_en,description_vi,sort_order,status)"
        + " VALUES(?,?,?,'Giai đoạn','Description','Mô tả',1,'PUBLISHED')", course, code, "Stage");
  }

  private long lesson(long course, long module, String code, int order) {
    return db.insert("INSERT INTO lessons(course_id,unit_id,code,title,title_vi,description,lesson_order,unit_sort_order,content,estimated_duration,published)"
        + " VALUES(?,?,?,'Lesson','Bài học','Real published lesson',?,?, '{}',10,true)", course, module, code, order, order);
  }

  @SuppressWarnings("unchecked")
  private Object pref(Map<String,Object> result, String key) {
    return ((Map<String,Object>) result.get("preferences")).get(key);
  }

  @SuppressWarnings("unchecked")
  private long courseId(Map<String,Object> result, String first, String second) {
    Map<String,Object> nested = (Map<String,Object>) result.get(first);
    return ((Number) ((Map<String,Object>) nested.get(second)).get("id")).longValue();
  }

  @SuppressWarnings("unchecked")
  private long courseId(Map<String,Object> result, String key) {
    return ((Number) ((Map<String,Object>) result.get(key)).get("id")).longValue();
  }

  @SuppressWarnings("unchecked")
  private Map<String,Object> recommendationCourse(Map<String,Object> result) {
    return (Map<String,Object>) ((Map<String,Object>) result.get("recommendation")).get("recommendedCourse");
  }

  @SuppressWarnings("unchecked")
  private Map<String,Object> cast(Object value) {
    return (Map<String,Object>) value;
  }
}
