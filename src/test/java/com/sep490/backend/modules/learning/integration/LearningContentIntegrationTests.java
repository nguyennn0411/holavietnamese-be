package com.sep490.backend.modules.learning.integration;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.*;
import com.sep490.backend.common.security.LearnerPrincipal;
import com.sep490.backend.modules.learning.authoring.controller.ContentDeletionController;
import com.sep490.backend.modules.learning.authoring.service.CourseContentService;
import com.sep490.backend.modules.learning.authoring.service.ActivityService;
import com.sep490.backend.modules.learning.lesson.service.ActivityProgressService;
import com.sep490.backend.modules.learning.course.service.CourseService;
import com.sep490.backend.modules.learning.grammar.service.GrammarService;
import com.sep490.backend.modules.learning.lesson.service.LessonService;
import com.sep490.backend.modules.learning.quiz.service.QuestionBankService;
import com.sep490.backend.modules.learning.quiz.service.QuizService;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import com.sep490.backend.modules.learning.authoring.dto.ContentRequests;
import com.sep490.backend.common.exception.ContentException;
import java.math.BigDecimal;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Kiểm thử toàn bộ luồng nội dung học tập bằng service, API và database kiểm thử.
 * Loại kiểm thử: Integration Test; bao gồm mở bài, activity, quiz, tiến độ và quyền truy cập.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LearningContentIntegrationTests {
  @Autowired ContentStore db;
  @Autowired CourseContentService courses;
  @Autowired ActivityService activities;
  @Autowired org.springframework.jdbc.core.JdbcTemplate jdbc;
  @Autowired ActivityProgressService progress;
  @Autowired QuestionBankService questions;
  @Autowired QuizService quizzes;
  @Autowired CourseService enrollments;
  @Autowired LessonService legacy;
  @Autowired MockMvc mvc;
  @Autowired ContentDeletionController deletion;
  @Autowired com.sep490.backend.modules.learning.grammar.service.GrammarService grammar;
  long user, other, course, module, lesson, next, text, quizActivity, question, quiz;
  LearnerPrincipal principal;

  @BeforeEach
  void fixture() throws Exception {
    try (var c = jdbc.getDataSource().getConnection()) {
      String url = c.getMetaData().getURL();
      if (!url.matches("jdbc:mysql://[^/]+/hola_vietnamese_test(\\?.*)?"))
        throw new IllegalStateException("Only isolated test databases are allowed.");
    }
    String unique = UUID.randomUUID().toString();
    user =
        db.insert(
            "INSERT INTO users(email,password_hash,enabled) VALUES(?, 'test',true)",
            unique + "@test.local");
    other =
        db.insert(
            "INSERT INTO users(email,password_hash,enabled) VALUES(?, 'test',true)",
            unique + "-other@test.local");
    principal = new LearnerPrincipal(user, unique + "@test.local", "", true);
    course =
        courses.create(
            new ContentRequests.Course(
                unique,
                unique,
                "Test Vietnamese",
                "Description",
                "A1",
                null,
                10,
                "Learn words",
                true),
            user);
    module = courses.addModule(course, new ContentRequests.Module("Module", "Description"));
    lesson =
        courses.addLesson(
            module,
            new ContentRequests.Lesson(
                unique + "-1",
                unique + "-1",
                "Ordering Food",
                "Description",
                "NORMAL",
                5,
                List.of()));
    next =
        courses.addLesson(
            module,
            new ContentRequests.Lesson(
                unique + "-2",
                unique + "-2",
                "Shopping",
                "Description",
                "NORMAL",
                5,
                List.of(lesson)));
    text =
        activities.create(
            lesson,
            new ContentRequests.Activity(
                "TEXT",
                "Introduction",
                "Read",
                db.json("{\"body\":\"Xin chào\"}"),
                true,
                BigDecimal.ZERO,
                "PUBLISHED",
                null,
                List.of()));
    activities.create(
        next,
        new ContentRequests.Activity(
            "TEXT",
            "Next",
            "Read",
            db.json("{\"body\":\"Next\"}"),
            true,
            BigDecimal.ZERO,
            "PUBLISHED",
            null,
            List.of()));
    question = questions.create(question("a"));
    quiz =
        quizzes.create(
            new ContentRequests.Quiz(
                "Food Quiz",
                "Test",
                "LESSON",
                course,
                lesson,
                BigDecimal.valueOf(70),
                10,
                2,
                false));
    quizzes.addQuestion(quiz, new ContentRequests.QuizQuestion(question, BigDecimal.TEN));
    quizzes.status(quiz, "PUBLISHED");
    quizActivity =
        activities.create(
            lesson,
            new ContentRequests.Activity(
                "QUIZ",
                "Quiz",
                "Pass",
                db.json("{}"),
                true,
                BigDecimal.TEN,
                "PUBLISHED",
                quiz,
                List.of()));
    courses.lessonStatus(lesson, "PUBLISHED");
    courses.lessonStatus(next, "PUBLISHED");
    courses.status(course, "PUBLISHED");
    enrollments.enroll(user, course);
  }

  private ContentRequests.Question question(String answer) {
    return new ContentRequests.Question(
        "MULTIPLE_CHOICE",
        "Choose tô",
        "A bowl",
        "EASY",
        "Food",
        null,
        null,
        "PUBLISHED",
        db.json("{\"optionIds\":[\"" + answer + "\"]}"),
        db.json(
            "[{\"id\":\"a\",\"text\":\"tô\",\"isCorrect\":true},{\"id\":\"b\",\"text\":\"ly\"}]"));
  }

  /** The quiz activity opens after the required reading before it. */
  private long start() {
    activities.interact(user, text, null, true);
    return ((Number) quizzes.start(user, quiz).get("id")).longValue();
  }

  private JsonNode answer(String option) {
    return db.json("{\"optionIds\":[\"" + option + "\"]}");
  }

  // Trường hợp: Ghi danh lại khóa học mới có trạng thái NOT_STARTED.
  // Mong đợi: Chỉ một enrollment cho học viên và khóa học.
  @Test
  void enrollIsUniqueAndNewEnrollmentIsNotStarted() {
    assertThat(progress.courseProgress(user, course).get("status")).isEqualTo("NOT_STARTED");
    assertThat(enrollments.enroll(user, course).courseId()).isEqualTo(course);
    assertThat(
            db.count(
                "SELECT count(*) FROM enrollments WHERE user_id=? AND course_id=?", user, course))
        .isEqualTo(1);
  }

  // Trường hợp: Chuyển khóa học thành DRAFT rồi truy vấn danh mục và chi tiết công khai.
  // Mong đợi: Danh mục rỗng và chi tiết trả HTTP 404.
  @Test
  void catalogHidesDraftsAndUsesPagination() throws Exception {
    courses.status(course, "DRAFT");
    mvc.perform(get("/api/courses").param("page", "0").param("q", "Test Vietnamese"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content").isEmpty());
    mvc.perform(get("/api/courses/" + course)).andExpect(status().isNotFound());
  }

  // Trường hợp: Bài kế tiếp có điều kiện hoàn thành bài trước gồm đọc và quiz.
  // Mong đợi: Ban đầu bị khóa 403; sau khi đạt yêu cầu thì mở, học xong và hoàn thành khóa.
  @Test
  void lessonsRequireAllPreviousLessonsToBeCompleted() throws Exception {
    mvc.perform(get("/api/courses/" + course).with(user(principal)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.modules[0].lessons[1].isLocked").value(true));
    mvc.perform(get("/api/lessons/" + next).with(user(principal)))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.code").value("LESSON_LOCKED"));
    assertThatThrownBy(() -> progress.startLesson(user, next))
        .isInstanceOf(ContentException.class)
        .hasMessageContaining("prerequisite");

    activities.interact(user, text, null, true);
    long quizAttempt = start();
    quizzes.save(user, quizAttempt, question, answer("a"));
    quizzes.submit(user, quizAttempt);
    assertThat(progress.lessonProgress(user, lesson).get("completed")).isEqualTo(true);

    mvc.perform(get("/api/courses/" + course).with(user(principal)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.modules[0].lessons[1].isLocked").value(false));
    mvc.perform(get("/api/lessons/" + next).with(user(principal))).andExpect(status().isOk());
    progress.startLesson(user, next);
    legacy.start(user, next);
    assertThat(activities.lesson(next, user, false)).containsEntry("id", next);
    long nextActivity = db.count("SELECT id FROM lesson_activities WHERE lesson_id=?", next);
    assertThat(activities.interact(user, nextActivity, null, true).get("activityCompleted"))
        .isEqualTo(true);
    assertThat(progress.lessonProgress(user, next).get("completed")).isEqualTo(true);
    assertThat(progress.courseProgress(user, course).get("completedLessons")).isEqualTo(2L);
    assertThat(progress.courseProgress(user, course).get("status")).isEqualTo("COMPLETED");
  }

  // Trường hợp: Người chưa ghi danh mở bài và người đã ghi danh mở bài DRAFT.
  // Mong đợi: Trả lần lượt HTTP 403 ENROLLMENT_REQUIRED và HTTP 404.
  @Test
  void openLessonsStillRequireEnrollmentAndPublication() throws Exception {
    var unenrolled = new LearnerPrincipal(other, "other@test", "", true);
    mvc.perform(get("/api/lessons/" + next).with(user(unenrolled)))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.code").value("ENROLLMENT_REQUIRED"));
    courses.lessonStatus(next, "DRAFT");
    mvc.perform(get("/api/lessons/" + next).with(user(principal)))
        .andExpect(status().isNotFound());
  }

  // Trường hợp: Sửa bài đầu để phụ thuộc bài sau vốn đã phụ thuộc bài đầu.
  // Mong đợi: Từ chối vì quan hệ điều kiện tiên quyết tạo vòng lặp.
  @Test
  void prerequisitesRejectCyclesAndDuplicates() {
    assertThatThrownBy(
            () ->
                courses.editLesson(
                    lesson,
                    new ContentRequests.Lesson(
                        "c", "slug", "Title", "Description", "NORMAL", 1, List.of(next))))
        .hasMessageContaining("Circular");
  }

  // Trường hợp: Hoàn thành bài đọc hai lần rồi cố hoàn thành bài học và quiz activity.
  // Mong đợi: Chỉ một attempt đọc; bài chưa hoàn thành nếu quiz bắt buộc chưa đạt.
  @Test
  void textCompletionIsIdempotentAndCannotBypassRequiredQuiz() {
    activities.interact(user, text, null, true);
    activities.interact(user, text, null, true);
    assertThat(
            db.count(
                "SELECT attempts FROM activity_progress WHERE user_id=? AND activity_id=?",
                user,
                text))
        .isEqualTo(1);
    assertThat(progress.lessonProgress(user, lesson).get("completed")).isEqualTo(false);
    assertThatThrownBy(() -> legacy.complete(user, lesson)).hasMessageContaining("required");
    assertThat(activities.interact(user, quizActivity, null, true).get("activityCompleted"))
        .isEqualTo(false);
  }

  // Trường hợp: Học viên xem danh sách khóa đã ghi danh.
  // Mong đợi: API trả thời lượng 10 phút, hai bài và chưa bài nào hoàn thành.
  @Test
  void enrolledCatalogIncludesDurationAndRealProgress() throws Exception {
    mvc.perform(get("/api/users/me/courses").with(user(principal)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].estimatedDuration").value(10))
        .andExpect(jsonPath("$.content[0].progress.totalLessons").value(2))
        .andExpect(jsonPath("$.content[0].progress.completedLessons").value(0));
  }

  // Trường hợp: Bài có activity đọc tùy chọn, còn các activity bắt buộc đã hoàn thành.
  // Mong đợi: Bài đánh dấu hoàn thành nhưng tiến độ lưu là 66% và kết quả quiz có ngưỡng đạt.
  @Test
  void percentageIncludesOptionalActivitiesAndPersistsAfterRequiredCompletion() {
    activities.create(lesson, new ContentRequests.Activity("TEXT", "Optional reading", "",
        db.json("{\"body\":\"Read more\"}"), false, BigDecimal.ZERO, "PUBLISHED", null, List.of()));
    activities.interact(user, text, null, true);
    long attempt = start();
    quizzes.save(user, attempt, question, answer("a"));
    quizzes.submit(user, attempt);
    var result = progress.lessonProgress(user, lesson);
    assertThat(result.get("completed")).isEqualTo(true);
    assertThat(((Number) result.get("progressPercent")).intValue()).isEqualTo(66);
    assertThat(db.count("SELECT progress_percent FROM lesson_progress WHERE lesson_id=?", lesson)).isEqualTo(66);
    assertThat(quizzes.result(user, attempt).get("passingScore")).isNotNull();
  }

  // Trường hợp: Xóa khóa đã có lịch sử học và quiz chưa dùng nhưng cùng tham chiếu câu hỏi.
  // Mong đợi: Không xóa khóa; xóa quiz chưa dùng và giữ câu hỏi.
  @Test
  void deletionPreservesLearnerHistoryAndRemovesUnusedDrafts() {
    assertThatThrownBy(() -> deletion.course(course)).hasMessageContaining("learning history");
    long unused = quizzes.create(new ContentRequests.Quiz("Unused", "", "PRACTICE", null, null,
        BigDecimal.valueOf(70), null, null, false));
    quizzes.addQuestion(unused, new ContentRequests.QuizQuestion(question, BigDecimal.TEN));
    deletion.quiz(unused);
    assertThat(db.count("SELECT COUNT(*) FROM quizzes WHERE id=?", unused)).isZero();
    assertThat(db.count("SELECT COUNT(*) FROM questions WHERE id=?", question)).isEqualTo(1);
  }

  // Trường hợp: Lưu mục tiêu bài học và metadata chủ điểm ngữ pháp.
  // Mong đợi: Đọc lại đúng learningObjective, description và notes.
  @Test
  void lessonObjectiveAndGrammarMetadataRoundTrip() {
    courses.editLesson(lesson, new ContentRequests.Lesson("metadata", "metadata", "Title", "Description",
        "NORMAL", 5, List.of(), "Order a meal politely"));
    assertThat(activities.lesson(lesson, user, false).get("learningObjective")).isEqualTo("Order a meal politely");
    long topic = grammar.create(new ContentRequests.Grammar("meta", "meta", "Grammar", "S + V", "Explain",
        "Mistakes", "A1", List.of(), "Short description", "Usage notes"));
    assertThat(grammar.detail(topic, true)).containsEntry("description", "Short description").containsEntry("notes", "Usage notes");
  }

  private void passQuiz() {
    long attempt = start();
    quizzes.save(user, attempt, question, answer("a"));
    quizzes.submit(user, attempt);
  }

  private static void assertActivityLocked(org.assertj.core.api.ThrowableAssert.ThrowingCallable call) {
    assertThatThrownBy(call).isInstanceOf(ContentException.class)
        .hasMessageContaining("previous activities");
  }

  private long reading(boolean required) {
    return activities.create(lesson, new ContentRequests.Activity("TEXT", "Reading", "",
        db.json("{\"body\":\"Read\"}"), required, BigDecimal.ZERO, "PUBLISHED", null, List.of()));
  }

  // Trường hợp: Cố hoàn thành activity cuối và mở quiz trước các activity trước đó.
  // Mong đợi: Ban đầu trả 409 ACTIVITY_LOCKED, không ghi tiến độ; sau khi đi đúng thứ tự thì hoàn thành.
  @Test
  void activitiesOpenInOrder() throws Exception {
    long last = reading(true);
    mvc.perform(post("/api/activities/" + last + "/complete").with(user(principal)).with(csrf())
            .contentType("application/json").content("{}"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.code").value("ACTIVITY_LOCKED"));
    assertActivityLocked(() -> activities.interact(user, last, null, false));
    assertActivityLocked(() -> quizzes.start(user, quiz));
    assertThat(db.count("SELECT count(*) FROM activity_progress WHERE user_id=?", user)).isZero();

    activities.interact(user, text, null, true);
    assertActivityLocked(() -> activities.interact(user, last, null, true));
    passQuiz();
    assertThat(activities.interact(user, last, null, true)).containsEntry("activityCompleted", true);
    assertThat(progress.lessonProgress(user, lesson).get("completed")).isEqualTo(true);
  }

  // Trường hợp: Activity tùy chọn nằm trước activity bắt buộc cuối.
  // Mong đợi: Bỏ qua activity tùy chọn vẫn hoàn thành được activity sau.
  @Test
  void optionalActivitiesDoNotHoldBackLaterOnes() {
    activities.interact(user, text, null, true);
    passQuiz();
    reading(false);
    long last = reading(true);
    assertThat(activities.interact(user, last, null, true)).containsEntry("activityCompleted", true);
  }

  // Trường hợp: Database có activity cuối được đánh dấu hoàn thành trước thứ tự.
  // Mong đợi: Tương tác activity đó được công nhận nhưng quiz trước nó vẫn bị khóa.
  @Test
  void activityCompletedOutOfOrderEarlierStaysOpen() {
    long last = reading(true);
    db.update("INSERT INTO activity_progress(user_id,activity_id,status,progress_percent)"
        + " VALUES(?,?,'COMPLETED',100)", user, last);
    assertThat(activities.interact(user, last, null, true)).containsEntry("activityCompleted", true);
    assertActivityLocked(() -> quizzes.start(user, quiz));
  }

  // Trường hợp: Bài điền khuyết được nộp sai rồi nộp đúng với chữ hoa và khoảng trắng.
  // Mong đợi: Backend chỉ công nhận lần trả lời đúng sau chuẩn hóa.
  @Test
  void practiceIsScoredByBackend() {
    passQuiz();
    long practice =
        activities.create(
            lesson,
            new ContentRequests.Activity(
                "FILL_BLANK",
                "Practice",
                "",
                db.json(
                    "{\"prompt\":\"a"
                        + " bowl\",\"options\":[],\"correctAnswer\":{\"acceptedAnswers\":[\"tô\"]}}"),
                true,
                BigDecimal.TEN,
                "PUBLISHED",
                null,
                List.of()));
    assertThat(
            activities
                .interact(user, practice, db.json("{\"text\":\"wrong\"}"), true)
                .get("activityCompleted"))
        .isEqualTo(false);
    assertThat(
            activities
                .interact(user, practice, db.json("{\"text\":\" TÔ \"}"), true)
                .get("activityCompleted"))
        .isEqualTo(true);
  }

  // Trường hợp: Mở lại quiz attempt đang làm và lưu đáp án.
  // Mong đợi: Giữ cùng ID, có đáp án đã chọn và chưa lộ đáp án đúng.
  @Test
  void startResumesAndAnswerPersists() {
    long id = start();
    assertThat(((Number) quizzes.start(user, quiz).get("id")).longValue()).isEqualTo(id);
    quizzes.save(user, id, question, answer("a"));
    assertThat(db.encode(quizzes.attempt(user, id, false)))
        .contains("optionIds")
        .doesNotContain("correctAnswer", "isCorrect", "A bowl");
  }

  // Trường hợp: Học viên xem attempt và kết quả trước khi nộp.
  // Mong đợi: Không lộ trường chấm điểm; API kết quả trả HTTP 409.
  @Test
  void learnerPayloadDoesNotLeakScoringBeforeSubmit() throws Exception {
    long id = start();
    var response =
        mvc.perform(get("/api/quiz-attempts/" + id).with(user(principal)))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();
    assertThat(response)
        .doesNotContain(
            "isCorrect",
            "correctAnswer",
            "correctAnswerJson",
            "optionsSnapshotJson",
            "passingScore",
            "A bowl");
    mvc.perform(get("/api/quiz-attempts/" + id + "/result").with(user(principal)))
        .andExpect(status().isConflict());
  }

  // Trường hợp: Người khác xem, ghi đáp án hoặc nộp attempt không thuộc mình.
  // Mong đợi: API đọc/ghi trả 404 và service nộp bài ném ContentException.
  @Test
  void otherLearnerCannotReadWriteOrSubmitAttempt() throws Exception {
    long id = start();
    var intruder = new LearnerPrincipal(other, "other@test", "", true);
    mvc.perform(get("/api/quiz-attempts/" + id).with(user(intruder)))
        .andExpect(status().isNotFound());
    mvc.perform(
            put("/api/quiz-attempts/" + id + "/answers/" + question)
                .with(user(intruder))
                .with(csrf())
                .contentType("application/json")
                .content("{\"answer\":{\"optionIds\":[\"a\"]}}"))
        .andExpect(status().isNotFound());
    assertThatThrownBy(() -> quizzes.submit(other, id)).isInstanceOf(ContentException.class);
  }

  // Trường hợp: Sửa câu hỏi và quiz sau khi bắt đầu attempt, rồi sửa tiếp trước lần làm lại.
  // Mong đợi: Lần đầu chấm theo snapshot cũ và giữ version 1; lần sau chấm theo bản mới.
  @Test
  void snapshotSurvivesEditsBeforeAndAfterSubmission() {
    long id = start();
    questions.edit(question, question("b"));
    quizzes.edit(
        quiz,
        new ContentRequests.Quiz(
            "Changed quiz", "", "LESSON", course, lesson, BigDecimal.valueOf(100), 1, 2, true));
    quizzes.save(user, id, question, answer("a"));
    var result = quizzes.submit(user, id);
    assertThat(result.get("passed")).isEqualTo(true);
    assertThat(result.get("quizTitle")).isEqualTo("Food Quiz");
    assertThat(db.encode(result)).contains("\"optionIds\":[\"a\"]");
    questions.edit(question, question("b"));
    assertThat(db.encode(quizzes.result(user, id))).contains("\"versionNumber\":1");
    long retry = start();
    quizzes.save(user, retry, question, answer("a"));
    assertThat(quizzes.submit(user, retry).get("passed")).isEqualTo(false);
  }

  // Trường hợp: Nộp lại attempt cũ và làm thêm 11 attempt không đạt.
  // Mong đợi: Từ chối nộp trùng, cho phép 12 attempt, giữ thành tích đạt và thưởng một lần.
  @Test
  void doubleSubmitRejectedButQuizCanBeRetakenWithoutLimit() {
    assertThat(db.one("SELECT max_attempts FROM quizzes WHERE id=?", quiz).get("maxAttempts")).isNull();
    long id = start();
    quizzes.save(user, id, question, answer("a"));
    quizzes.submit(user, id);
    assertThatThrownBy(() -> quizzes.submit(user, id)).hasMessageContaining("already");
    for (int i = 0; i < 11; i++) {
      long retry = start();
      assertThat(retry).isNotEqualTo(id);
      assertThat(quizzes.submit(user, retry).get("passed")).isEqualTo(false);
    }
    assertThat(progress.lessonProgress(user, lesson).get("completed")).isEqualTo(true);
    assertThat(db.count("SELECT count(*) FROM quiz_attempts WHERE user_id=? AND quiz_id=?", user, quiz)).isEqualTo(12);
    assertThat(db.count("SELECT count(*) FROM learning_events WHERE user_id=? AND entity_id=? AND event_type='QUIZ_PASSED'", user, quiz)).isEqualTo(1);
    assertThat(((Number)db.one("SELECT best_score FROM lesson_progress WHERE lesson_id=? AND enrollment_id=(SELECT id FROM enrollments WHERE user_id=? AND course_id=?)", lesson, user, course).get("bestScore")).intValue()).isEqualTo(100);
  }

  // Trường hợp: Attempt đã quá thời hạn.
  // Mong đợi: Không hiển thị activeAttempt, từ chối lưu đáp án và nộp với kết quả không đạt.
  @Test
  void expiredAttemptCannotAcceptNewAnswers() {
    long id = start();
    db.update(
        "UPDATE quiz_attempts SET expires_at=? WHERE id=?",
        java.sql.Timestamp.from(java.time.Instant.now().minusSeconds(1)),
        id);
    assertThat(quizzes.detail(quiz, false, user)).doesNotContainKey("activeAttempt");
    assertThatThrownBy(() -> quizzes.save(user, id, question, answer("a")))
        .hasMessageContaining("expired");
    assertThat(quizzes.submit(user, id).get("passed")).isEqualTo(false);
  }

  // Trường hợp: Học viên hoàn thành quiz bài đầu và activity bài sau.
  // Mong đợi: Mở bài kế tiếp, hoàn thành khóa và chỉ ghi hai sự kiện bài, một sự kiện khóa.
  @Test
  void completeLessonsAndCourseRewardsAreOnce() {
    activities.interact(user, text, null, true);
    long id = start();
    quizzes.save(user, id, question, answer("a"));
    quizzes.submit(user, id);
    assertThat(progress.lessonProgress(user, lesson).get("completed")).isEqualTo(true);
    assertThat(courses.locked(user, next)).isFalse();
    long nextActivity = db.count("SELECT id FROM lesson_activities WHERE lesson_id=?", next);
    activities.interact(user, nextActivity, null, true);
    progress.evaluate(user, next);
    assertThat(progress.courseProgress(user, course).get("status")).isEqualTo("COMPLETED");
    assertThat(
            db.count(
                "SELECT count(*) FROM learning_events WHERE user_id=? AND"
                    + " event_type='LESSON_COMPLETED'",
                user))
        .isEqualTo(2);
    assertThat(
            db.count(
                "SELECT count(*) FROM learning_events WHERE user_id=? AND"
                    + " event_type='COURSE_COMPLETED'",
                user))
        .isEqualTo(1);
  }

  // Trường hợp: Khóa có final riêng; học viên xong hai bài rồi đạt final.
  // Mong đợi: Chưa hoàn thành trước final; sau final có COMPLETED và một sự kiện khóa.
  @Test
  void passingFinalAssessmentAfterAllLessonsCompletesCourseAndRecordsEvent() {
    long finalQuiz =
        quizzes.create(
            new ContentRequests.Quiz(
                "Final Assessment",
                "Course final assessment",
                "COURSE",
                course,
                null,
                BigDecimal.valueOf(70),
                10,
                2,
                false));
    quizzes.addQuestion(finalQuiz, new ContentRequests.QuizQuestion(question, BigDecimal.TEN));
    quizzes.status(finalQuiz, "PUBLISHED");
    courses.setFinalAssessment(course, finalQuiz);

    activities.interact(user, text, null, true);
    long lessonQuizAttempt = start();
    quizzes.save(user, lessonQuizAttempt, question, answer("a"));
    quizzes.submit(user, lessonQuizAttempt);
    long nextActivity = db.count("SELECT id FROM lesson_activities WHERE lesson_id=?", next);
    activities.interact(user, nextActivity, null, true);

    assertThat(progress.courseProgress(user, course).get("status"))
        .isNotEqualTo("COMPLETED");
    assertThat(
            db.count(
                "SELECT count(*) FROM learning_events WHERE user_id=? AND entity_id=?"
                    + " AND event_type='COURSE_COMPLETED'",
                user,
                course))
        .isZero();

    long finalAttempt = ((Number) quizzes.start(user, finalQuiz).get("id")).longValue();
    quizzes.save(user, finalAttempt, question, answer("a"));
    quizzes.submit(user, finalAttempt);

    assertThat(progress.courseProgress(user, course).get("status")).isEqualTo("COMPLETED");
    assertThat(
            db.count(
                "SELECT count(*) FROM learning_events WHERE user_id=? AND entity_id=?"
                    + " AND event_type='COURSE_COMPLETED'",
                user,
                course))
        .isEqualTo(1);
  }

  // Trường hợp: Admin xem trước bài và quiz, học viên thường truy cập danh sách câu hỏi admin.
  // Mong đợi: Preview trả 200 không ghi tiến độ; học viên thường bị 403.
  @Test
  void adminPreviewDoesNotMutateProgress() throws Exception {
    var admin = new LearnerPrincipal(user, "admin@test", "", true, "ADMIN");
    long before = db.count("SELECT count(*) FROM quiz_attempts");
    mvc.perform(get("/api/admin/lessons/" + lesson + "/preview").with(user(admin)))
        .andExpect(status().isOk());
    mvc.perform(get("/api/admin/quizzes/" + quiz + "/preview").with(user(admin)))
        .andExpect(status().isOk());
    assertThat(db.count("SELECT count(*) FROM quiz_attempts")).isEqualTo(before);
    assertThat(db.count("SELECT count(*) FROM activity_progress WHERE user_id=?", user)).isZero();
    mvc.perform(get("/api/admin/questions").with(user(principal)))
        .andExpect(status().isForbidden());
  }

  // Trường hợp: Sắp xếp activity với ID lạ rồi sắp xếp lại bằng các ID hợp lệ.
  // Mong đợi: Lần đầu bị từ chối và giữ thứ tự; lần sau đổi order_index thành 2.
  @Test
  void reorderRejectsForeignIdsWithoutPartialWrites() {
    assertThatThrownBy(() -> activities.reorder(lesson, List.of(text, 9999999L)))
        .hasMessageContaining("exactly once");
    assertThat(db.count("SELECT order_index FROM lesson_activities WHERE id=?", text)).isEqualTo(1);
    activities.reorder(lesson, List.of(quizActivity, text));
    assertThat(db.count("SELECT order_index FROM lesson_activities WHERE id=?", text)).isEqualTo(2);
  }

  // Trường hợp: Khóa chuyển DRAFT sau khi học viên đã mở quiz attempt.
  // Mong đợi: Attempt vẫn được chấm đạt và lưu SUBMITTED, không tự ghi tiến độ activity.
  @Test
  void publishingChangesCannotRollbackHistoricalScoring() {
    long id = start();
    quizzes.save(user, id, question, answer("a"));
    courses.status(course, "DRAFT");
    assertThat(quizzes.submit(user, id).get("passed")).isEqualTo(true);
    assertThat(quizzes.result(user, id).get("status")).isEqualTo("SUBMITTED");
    assertThat(
            db.count(
                "SELECT count(*) FROM activity_progress WHERE user_id=? AND activity_id=?",
                user,
                quizActivity))
        .isZero();
  }

  // Trường hợp: Có một attempt đã nộp trong 120 giây và một lần làm lại chưa nộp.
  // Mong đợi: Thống kê chỉ tính một attempt, điểm trung bình 100 và thời gian 120 giây.
  @Test
  void analyticsUsesSubmittedAttemptsAndTheirElapsedTime() {
    long id = start();
    quizzes.save(user, id, question, answer("a"));
    quizzes.submit(user, id);
    db.update("UPDATE quiz_attempts SET started_at=?,submitted_at=? WHERE id=?",
        java.sql.Timestamp.valueOf("2026-10-01 10:00:00"),
        java.sql.Timestamp.valueOf("2026-10-01 10:02:00"), id);
    start(); // An unfinished retry must not affect submitted-only statistics.
    var stats = quizzes.analytics(quiz);
    assertThat(((Number) stats.get("attemptCount")).longValue()).isEqualTo(1);
    assertThat(((Number) stats.get("averageDurationSeconds")).doubleValue()).isEqualTo(120);
    assertThat(((Number) stats.get("averageScore")).doubleValue()).isEqualTo(100);
  }
}
