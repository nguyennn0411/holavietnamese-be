package com.sep490.backend.modules.learning.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.common.exception.ContentException;
import com.sep490.backend.common.exception.LearningException;
import com.sep490.backend.common.security.LearnerPrincipal;
import com.sep490.backend.modules.auth.dto.response.BadgeResponse;
import com.sep490.backend.modules.auth.entity.User;
import com.sep490.backend.modules.auth.repository.UserRepository;
import com.sep490.backend.modules.learning.authoring.dto.ContentRequests;
import com.sep490.backend.modules.learning.authoring.service.ActivityService;
import com.sep490.backend.modules.learning.authoring.service.CourseContentService;
import com.sep490.backend.modules.learning.course.service.CourseService;
import com.sep490.backend.modules.learning.lesson.service.ActivityProgressService;
import com.sep490.backend.modules.learning.lesson.service.LessonService;
import com.sep490.backend.modules.learning.path.service.LearningPathService;
import com.sep490.backend.modules.learning.progress.entity.Badge;
import com.sep490.backend.modules.learning.progress.repository.BadgeRepository;
import com.sep490.backend.modules.learning.progress.service.AchievementService;
import com.sep490.backend.modules.learning.progress.service.LearningProgressService;
import com.sep490.backend.modules.learning.progress.service.UserProgressService;
import com.sep490.backend.modules.learning.quiz.service.QuizService;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Kiểm thử tiến độ học tập theo các mã test case của Report 5.1.
 * Loại kiểm thử: Integration Test; bao gồm bài học, activity, quiz, XP, huy hiệu và mở khóa.
 * Learning Progress cases of Report 5.1; each display name starts with the documented case ID.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@SuppressWarnings("unchecked")
class LearningProgressCaseTests {
  @Autowired ContentStore db;
  @Autowired JdbcTemplate jdbc;
  @Autowired CourseContentService content;
  @Autowired CourseService courses;
  @Autowired ActivityService activities;
  @Autowired ActivityProgressService progress;
  @Autowired LearningProgressService learningProgress;
  @Autowired LessonService lessons;
  @Autowired QuizService quizzes;
  @Autowired LearningPathService paths;
  @Autowired UserProgressService userProgress;
  @Autowired AchievementService achievements;
  @Autowired UserRepository users;
  @Autowired BadgeRepository badges;
  @Autowired MockMvc mvc;

  /** U02 is enrolled; U01 is not. Module M1 holds L1 and L2; L2 follows L1. */
  private long u01, u02, course, m1, l1, l2;

  @BeforeEach
  void fixture() throws Exception {
    try (var connection = jdbc.getDataSource().getConnection()) {
      if (!connection.getMetaData().getURL().matches("jdbc:mysql://[^/]+/hola_vietnamese_test(\\?.*)?"))
        throw new IllegalStateException("Only isolated test databases are allowed.");
    }
    u01 = newUser();
    u02 = newUser();
    course = newCourse();
    m1 = newModule(course, 1);
    l1 = newLesson(course, m1, 1);
    l2 = newLesson(course, m1, 2);
    courses.enroll(u02, course);
  }

  @AfterEach
  void clearSecurity() {
    SecurityContextHolder.clearContext();
  }

  // ---- Lesson access ----

  // Trường hợp: Xem metadata bài học đầu tiên của module.
  // Mong đợi: Trả đúng ID bài, module và khóa học.
  @Test
  @DisplayName("UTC-LRN-001 lesson metadata references its module")
  void lessonReferencesModule() {
    assertThat(activities.lesson(l1, u02, false))
        .containsEntry("id", l1).containsEntry("moduleId", m1).containsEntry("courseId", course);
  }

  // Trường hợp: Xem bài học với ID không tồn tại.
  // Mong đợi: Trả ContentException HTTP 404.
  @Test
  @DisplayName("UTC-LRN-002 missing lesson returns no content")
  void missingLessonIsReported() {
    assertStatus(() -> activities.lesson(missingId("lessons"), u02, false), 404);
  }

  // Trường hợp: Xem bài thứ hai khi chưa hoàn thành bài trước.
  // Mong đợi: Báo LESSON_LOCKED, không lộ nội dung.
  @Test
  @DisplayName("UTC-LRN-003 locked lesson content is not exposed")
  void lockedLessonIsNotExposed() {
    assertCode(() -> activities.lesson(l2, u02, false), "LESSON_LOCKED");
  }

  // Trường hợp: Xem bài đầu đã mở có activity đọc.
  // Mong đợi: Trả activity và nội dung tiếng Việt Xin chào.
  @Test
  @DisplayName("UTC-LRN-004 unlocked lesson returns its content")
  void unlockedLessonReturnsContent() {
    long activity = text(l1);
    var returned = list(activities.lesson(l1, u02, false), "activities");
    assertThat(returned).extracting("id").containsExactly(activity);
    assertThat(((JsonNode) returned.getFirst().get("contentJson")).path("body").asText())
        .isEqualTo("Xin chào");
  }

  // Trường hợp: Xem bài học chưa có activity.
  // Mong đợi: Danh sách activity không null và rỗng.
  @Test
  @DisplayName("UTC-LRN-005 lesson without activities returns an empty list")
  void emptyLessonReturnsEmptyActivities() {
    assertThat(list(activities.lesson(l1, u02, false), "activities")).isNotNull().isEmpty();
  }

  // Trường hợp: Sửa bài học lần lượt sang VOCABULARY, CONVERSATION, GRAMMAR và CULTURE.
  // Mong đợi: Đọc lại đúng từng loại bài vừa lưu.
  @Test
  @DisplayName("UTC-LRN-006 supported lesson types are preserved")
  void lessonTypesArePreserved() {
    for (String type : List.of("VOCABULARY", "CONVERSATION", "GRAMMAR", "CULTURE")) {
      content.editLesson(l1, lessonRequest(type, List.of()));
      assertThat(activities.lesson(l1, u02, false)).containsEntry("lessonType", type);
    }
  }

  // Trường hợp: Thêm bài học với loại UNSUPPORTED.
  // Mong đợi: Báo VALIDATION_ERROR.
  @Test
  @DisplayName("UTC-LRN-007 unsupported lesson type is rejected")
  void unsupportedLessonTypeIsRejected() {
    assertCode(() -> content.addLesson(m1, lessonRequest("UNSUPPORTED", List.of())), "VALIDATION_ERROR");
  }

  // Trường hợp: Học viên U01 chưa ghi danh xem bài học.
  // Mong đợi: Báo ENROLLMENT_REQUIRED.
  @Test
  @DisplayName("UTC-LRN-008 unenrolled learner is denied")
  void unenrolledLearnerIsDenied() {
    assertCode(() -> activities.lesson(l1, u01, false), "ENROLLMENT_REQUIRED");
  }

  // ---- Activities ----

  // Trường hợp: Tạo hai activity và đảo thứ tự bằng API service.
  // Mong đợi: Danh sách activity phản ánh thứ tự trước và sau khi đảo.
  @Test
  @DisplayName("UTC-LRN-009 activities follow their configured order")
  void activitiesFollowOrder() {
    long a1 = text(l1);
    long a2 = text(l1);
    assertThat(activities.activities(l1, u02, false)).extracting("id").containsExactly(a1, a2);
    activities.reorder(l1, List.of(a2, a1));
    assertThat(activities.activities(l1, u02, false)).extracting("id").containsExactly(a2, a1);
  }

  // Trường hợp: U02 hoàn thành một activity đọc.
  // Mong đợi: Kết quả báo hoàn thành và database có một bản ghi COMPLETED.
  @Test
  @DisplayName("UTC-LRN-010 completing an activity persists it")
  void activityCompletionIsPersisted() {
    long a1 = text(l1);
    assertThat(activities.interact(u02, a1, null, true)).containsEntry("activityCompleted", true);
    assertThat(completedActivity(u02, a1)).isEqualTo(1);
  }

  // Trường hợp: U02 hoàn thành cùng activity hai lần.
  // Mong đợi: Một bản ghi COMPLETED và số lần thực hiện vẫn là 1.
  @Test
  @DisplayName("UTC-LRN-011 completing an activity twice keeps one record")
  void activityCompletionIsIdempotent() {
    long a1 = text(l1);
    activities.interact(u02, a1, null, true);
    activities.interact(u02, a1, null, true);
    assertThat(completedActivity(u02, a1)).isEqualTo(1);
    assertThat(db.count("SELECT attempts FROM activity_progress WHERE user_id=? AND activity_id=?", u02, a1))
        .isEqualTo(1);
  }

  // Trường hợp: Làm activity của bài thứ hai đang khóa.
  // Mong đợi: Báo LESSON_LOCKED và không ghi tiến độ activity.
  @Test
  @DisplayName("UTC-LRN-012 activity of a locked lesson is not recorded")
  void lockedActivityIsNotRecorded() {
    long a2 = text(l2);
    assertCode(() -> activities.interact(u02, a2, null, true), "LESSON_LOCKED");
    assertThat(activityRows(u02)).isZero();
  }

  // Trường hợp: Tương tác với ID activity không tồn tại.
  // Mong đợi: HTTP 404 và không ghi tiến độ.
  @Test
  @DisplayName("UTC-LRN-013 missing activity is not recorded")
  void missingActivityIsNotRecorded() {
    assertStatus(() -> activities.interact(u02, missingId("lesson_activities"), null, true), 404);
    assertThat(activityRows(u02)).isZero();
  }

  // Trường hợp: U02 hoàn thành activity, sau đó U01 tương tác cùng activity.
  // Mong đợi: Tiến độ U02 giữ nguyên, U01 không có bản ghi hoàn thành.
  @Test
  @DisplayName("UTC-LRN-014 another learner cannot change an owner's activity")
  void otherLearnerCannotChangeCompletion() {
    long a1 = text(l1);
    activities.interact(u02, a1, null, true);
    courses.enroll(u01, course);
    activities.interact(u01, a1, null, false);
    assertThat(completedActivity(u02, a1)).isEqualTo(1);
    assertThat(completedActivity(u01, a1)).isZero();
  }

  // Trường hợp: Bài có hai activity bắt buộc nhưng chỉ hoàn thành một.
  // Mong đợi: Báo LESSON_INCOMPLETE và không ghi hoàn thành bài.
  @Test
  @DisplayName("UTC-LRN-015 lesson needs every required activity")
  void lessonNeedsEveryRequiredActivity() {
    long a1 = text(l1);
    text(l1);
    activities.interact(u02, a1, null, true);
    assertCode(() -> lessons.complete(u02, l1), "LESSON_INCOMPLETE");
    assertThat(lessonDone(u02, l1)).isZero();
  }

  // ---- Quiz content and grading ----

  // Trường hợp: Xem quiz có ba câu và bắt đầu làm.
  // Mong đợi: Trả hướng dẫn, số câu 3 và đúng danh sách ID câu hỏi.
  @Test
  @DisplayName("UTC-LRN-016 quiz returns instructions and its questions")
  void quizReturnsInstructionsAndQuestions() {
    var q = quiz(l1, 70, ones(3));
    assertThat(quizzes.detail(q.id(), false, u02)).containsEntry("description", "Instructions")
        .containsEntry("questionCount", 3L);
    assertThat(list(quizzes.start(u02, q.id()), "questions").stream().map(row -> row.get("questionId")).toList())
        .isEqualTo(q.questions());
  }

  // Trường hợp: Xem chi tiết quiz và câu hỏi khi mới bắt đầu.
  // Mong đợi: Không lộ correctAnswer hoặc isCorrect.
  @Test
  @DisplayName("UTC-LRN-017 answer key is hidden before submission")
  void answerKeyIsHidden() {
    var q = quiz(l1, 70, ones(2));
    assertThat(quizzes.detail(q.id(), false, u02).toString()).doesNotContain("correctAnswer", "isCorrect");
    assertThat(list(quizzes.start(u02, q.id()), "questions").toString())
        .doesNotContain("correctAnswer", "isCorrect");
  }

  // Trường hợp: Xem quiz với ID không tồn tại.
  // Mong đợi: Trả HTTP 404.
  @Test
  @DisplayName("UTC-LRN-018 missing quiz is reported")
  void missingQuizIsReported() {
    assertStatus(() -> quizzes.detail(missingId("quizzes"), false, u02), 404);
  }

  // Trường hợp: Làm đúng quiz chỉ có một câu.
  // Mong đợi: Đếm một câu và chấm 100%.
  @Test
  @DisplayName("UTC-LRN-019 one-question quiz is graded")
  void oneQuestionQuizIsGraded() {
    var q = quiz(l1, 70, ones(1));
    assertThat(quizzes.detail(q.id(), false, u02)).containsEntry("questionCount", 1L);
    assertThat(percentage(take(q, 1))).isEqualTo("100.00");
  }

  // Trường hợp: Bắt đầu quiz không có câu hỏi.
  // Mong đợi: Báo VALIDATION_ERROR và không tạo attempt.
  @Test
  @DisplayName("UTC-LRN-020 empty quiz is rejected before grading")
  void emptyQuizIsRejected() {
    var q = quiz(l1, 70, List.of());
    assertCode(() -> quizzes.start(u02, q.id()), "VALIDATION_ERROR");
    assertThat(attempts(u02)).isZero();
  }

  // Trường hợp: Trả lời đúng 10/10 câu.
  // Mong đợi: Tỷ lệ 100.00 và correctCount bằng 10.
  @Test
  @DisplayName("UTC-LRN-021 ten correct answers score 100 percent")
  void tenCorrectAnswers() {
    var result = take(quiz(l1, 70, ones(10)), 10);
    assertThat(percentage(result)).isEqualTo("100.00");
    assertThat(result).containsEntry("correctCount", 10);
  }

  // Trường hợp: Trả lời đúng 7/10 câu.
  // Mong đợi: Tỷ lệ 70.00 và correctCount bằng 7.
  @Test
  @DisplayName("UTC-LRN-022 seven correct answers score 70 percent")
  void sevenCorrectAnswers() {
    var result = take(quiz(l1, 70, ones(10)), 7);
    assertThat(percentage(result)).isEqualTo("70.00");
    assertThat(result).containsEntry("correctCount", 7);
  }

  // Trường hợp: Lưu đáp án cho câu hỏi không thuộc attempt.
  // Mong đợi: Báo QUESTION_VERSION_NOT_FOUND.
  @Test
  @DisplayName("UTC-LRN-023 foreign question is rejected")
  void foreignQuestionIsRejected() {
    long attempt = start(u02, quiz(l1, 70, ones(10)));
    assertCode(() -> quizzes.save(u02, attempt, missingId("questions"), answer("yes")),
        "QUESTION_VERSION_NOT_FOUND");
  }

  // ---- Quiz attempts ----

  // Trường hợp: U02 bắt đầu quiz của bài đã mở.
  // Mong đợi: Tạo đúng một attempt thuộc U02 ở trạng thái IN_PROGRESS.
  @Test
  @DisplayName("UTC-LRN-024 starting creates an owned in-progress attempt")
  void startCreatesOwnedAttempt() {
    assertThat(quizzes.start(u02, quiz(l1, 70, ones(1)).id()))
        .containsEntry("userId", u02).containsEntry("status", "IN_PROGRESS");
    assertThat(attempts(u02)).isEqualTo(1);
  }

  // Trường hợp: Bắt đầu quiz thuộc bài thứ hai đang khóa.
  // Mong đợi: Báo LESSON_LOCKED và không tạo attempt.
  @Test
  @DisplayName("UTC-LRN-025 quiz of a locked lesson cannot start")
  void lockedQuizCannotStart() {
    var q = quiz(l2, 70, ones(1));
    assertCode(() -> quizzes.start(u02, q.id()), "LESSON_LOCKED");
    assertThat(attempts(u02)).isZero();
  }

  // Trường hợp: Nộp quiz đạt 7/10 câu.
  // Mong đợi: Database lưu SUBMITTED và tỷ lệ 70.00.
  @Test
  @DisplayName("UTC-LRN-026 submission stores status and score")
  void submissionStoresResult() {
    long attempt = id(take(quiz(l1, 70, ones(10)), 7));
    var stored = db.one("SELECT status,percentage FROM quiz_attempts WHERE id=?", attempt);
    assertThat(stored).containsEntry("status", "SUBMITTED");
    assertThat(percentage(stored)).isEqualTo("70.00");
  }

  // Trường hợp: Nộp lại attempt đã nộp đạt.
  // Mong đợi: Báo ATTEMPT_ALREADY_SUBMITTED, XP không đổi và chỉ một sự kiện đạt quiz.
  @Test
  @DisplayName("UTC-LRN-027 resubmission neither regrades nor rewards")
  void resubmissionIsRejected() {
    long attempt = id(take(quiz(l1, 70, ones(10)), 7));
    long xp = totalXp(u02);
    assertCode(() -> quizzes.submit(u02, attempt), "ATTEMPT_ALREADY_SUBMITTED");
    assertThat(totalXp(u02)).isEqualTo(xp);
    assertThat(events(u02, "QUIZ_PASSED")).isEqualTo(1);
  }

  // Trường hợp: U01 nộp attempt thuộc U02.
  // Mong đợi: Báo ATTEMPT_NOT_FOUND và attempt vẫn IN_PROGRESS.
  @Test
  @DisplayName("UTC-LRN-028 another learner cannot submit an attempt")
  void otherLearnerCannotSubmit() {
    long attempt = start(u02, quiz(l1, 70, ones(1)));
    assertCode(() -> quizzes.submit(u01, attempt), "ATTEMPT_NOT_FOUND");
    assertThat(db.one("SELECT status FROM quiz_attempts WHERE id=?", attempt))
        .containsEntry("status", "IN_PROGRESS");
  }

  // Trường hợp: Nộp ID attempt không tồn tại.
  // Mong đợi: Báo ATTEMPT_NOT_FOUND và không tạo attempt.
  @Test
  @DisplayName("UTC-LRN-029 missing attempt stores no grade")
  void missingAttemptStoresNothing() {
    assertCode(() -> quizzes.submit(u02, missingId("quiz_attempts")), "ATTEMPT_NOT_FOUND");
    assertThat(attempts(u02)).isZero();
  }

  // Trường hợp: Trả lời 9/10 câu và để trống một câu.
  // Mong đợi: Chấm 90%, correctCount 9 và unansweredCount 1.
  @Test
  @DisplayName("UTC-LRN-030 unanswered question counts as incorrect")
  void unansweredQuestionIsIncorrect() {
    var q = quiz(l1, 70, ones(10));
    long attempt = start(u02, q);
    q.questions().subList(0, 9).forEach(x -> quizzes.save(u02, attempt, x, answer("yes")));
    var result = quizzes.submit(u02, attempt);
    assertThat(percentage(result)).isEqualTo("90.00");
    assertThat(result).containsEntry("unansweredCount", 1).containsEntry("correctCount", 9);
  }

  // Trường hợp: Ghi trùng đáp án câu đầu và thử ghi câu không thuộc quiz.
  // Mong đợi: Từ chối câu lạ, chỉ 10 kết quả và điểm tối đa 100%.
  @Test
  @DisplayName("UTC-LRN-031 extra and duplicated answers add no score")
  void extraAnswersAddNoScore() {
    var q = quiz(l1, 70, ones(10));
    long attempt = start(u02, q);
    q.questions().forEach(x -> quizzes.save(u02, attempt, x, answer("yes")));
    quizzes.save(u02, attempt, q.questions().getFirst(), answer("yes"));
    assertCode(() -> quizzes.save(u02, attempt, missingId("questions"), answer("yes")),
        "QUESTION_VERSION_NOT_FOUND");
    var result = quizzes.submit(u02, attempt);
    assertThat(result).containsEntry("correctCount", 10);
    assertThat(list(result, "questions")).hasSize(10);
    assertThat(percentage(result)).isEqualTo("100.00");
  }

  // Trường hợp: Đạt đúng 70 điểm với ngưỡng 70.
  // Mong đợi: Tỷ lệ 70.00 và passed=true.
  @Test
  @DisplayName("UTC-LRN-032 score 70 passes at the threshold")
  void score70Passes() {
    var result = take(quiz(l1, 70, List.of(70, 30)), 1);
    assertThat(percentage(result)).isEqualTo("70.00");
    assertThat(result).containsEntry("passed", true);
  }

  // Trường hợp: Đạt 69 điểm, thấp hơn ngưỡng 70.
  // Mong đợi: Tỷ lệ 69.00 và passed=false.
  @Test
  @DisplayName("UTC-LRN-033 score 69 fails")
  void score69Fails() {
    var result = take(quiz(l1, 70, List.of(69, 31)), 1);
    assertThat(percentage(result)).isEqualTo("69.00");
    assertThat(result).containsEntry("passed", false);
  }

  // ---- Lesson completion ----

  @Test
  @DisplayName("UTC-LRN-034 finished activities and quiz complete the lesson")
  void finishedWorkCompletesLesson() {
    long a1 = text(l1);
    var q = requiredQuiz(l1);
    activities.interact(u02, a1, null, true);
    take(q, 1);
    assertThat(lessonDone(u02, l1)).isEqualTo(1);
    assertThat(db.one("SELECT p.completed_at FROM lesson_progress p JOIN enrollments e ON"
        + " e.id=p.enrollment_id WHERE e.user_id=? AND p.lesson_id=?", u02, l1).get("completedAt")).isNotNull();
  }

  @Test
  @DisplayName("UTC-LRN-035 lesson stays incomplete until its quiz is passed")
  void lessonNeedsPassedQuiz() {
    long a1 = text(l1);
    var q = requiredQuiz(l1);
    activities.interact(u02, a1, null, true);
    take(q, 0);
    assertCode(() -> lessons.complete(u02, l1), "LESSON_INCOMPLETE");
    assertThat(lessonDone(u02, l1)).isZero();
  }

  @Test
  @DisplayName("UTC-LRN-036 passed quiz does not replace an unfinished activity")
  void passedQuizDoesNotReplaceActivity() {
    var q = requiredQuiz(l1);
    text(l1);
    assertThat(take(q, 1)).containsEntry("passed", true);
    assertCode(() -> lessons.complete(u02, l1), "LESSON_INCOMPLETE");
    assertThat(lessonDone(u02, l1)).isZero();
  }

  @Test
  @DisplayName("UTC-LRN-037 completing a lesson again keeps one record and no extra XP")
  void completingAgainKeepsOneRecord() {
    lessons.complete(u02, l1);
    long xp = totalXp(u02);
    lessons.complete(u02, l1);
    assertThat(lessonDone(u02, l1)).isEqualTo(1);
    assertThat(events(u02, "LESSON_COMPLETED")).isEqualTo(1);
    assertThat(totalXp(u02)).isEqualTo(xp);
  }

  @Test
  @DisplayName("UTC-LRN-038 locked lesson cannot be completed")
  void lockedLessonCannotBeCompleted() {
    assertCode(() -> lessons.complete(u02, l2), "LESSON_LOCKED");
    assertThat(lessonDone(u02, l2)).isZero();
  }

  @Test
  @DisplayName("UTC-LRN-039 module completes with its last lesson")
  void moduleCompletesWithLastLesson() {
    paths.apply(u02, course);
    lessons.complete(u02, l1);
    assertThat(firstMilestone()).isEqualTo("LOCKED");
    lessons.complete(u02, l2);
    assertThat(firstMilestone()).isEqualTo("COMPLETED");
  }

  @Test
  @DisplayName("UTC-LRN-040 another learner cannot change an owner's lesson completion")
  void otherLearnerCannotChangeLessonCompletion() {
    lessons.complete(u02, l1);
    assertThatThrownBy(() -> lessons.complete(u01, l1)).isInstanceOf(LearningException.class);
    assertThat(lessonDone(u02, l1)).isEqualTo(1);
    assertThat(lessonDone(u01, l1)).isZero();
  }

  @Test
  @DisplayName("UTC-LRN-041 retries do not increase completed lessons")
  void retriesDoNotIncreaseCount() {
    for (int i = 0; i < 4; i++) lessons.complete(u02, l1);
    assertThat(progress.courseProgress(u02, course)).containsEntry("completedLessons", 1L);
  }

  @Test
  @DisplayName("UTC-LRN-042 lesson without a quiz completes from its activities")
  void lessonWithoutQuizCompletes() {
    long a1 = text(l1);
    assertThat(activities.interact(u02, a1, null, true)).containsEntry("completed", true);
    assertThat(lessonDone(u02, l1)).isEqualTo(1);
  }

  // ---- Progress summary ----

  @Test
  @DisplayName("UTC-LRN-043 four of ten lessons is 40 percent")
  void fourOfTenLessons() {
    assertProgress(tenLessons(4), 4, 40);
  }

  @Test
  @DisplayName("UTC-LRN-044 no completed lesson is 0 percent")
  void noneOfTenLessons() {
    assertProgress(tenLessons(0), 0, 0);
  }

  @Test
  @DisplayName("UTC-LRN-045 all lessons completed is 100 percent")
  void allTenLessons() {
    assertProgress(tenLessons(10), 10, 100);
  }

  @Test
  @DisplayName("UTC-LRN-046 course without lessons reports zero progress")
  void emptyCourseReportsZero() {
    long empty = newCourse();
    courses.enroll(u02, empty);
    assertThat(learningProgress.progress(u02, empty).progressPercentage()).isZero();
    assertThat(percentOf(empty)).isZero();
  }

  @Test
  @DisplayName("UTC-LRN-048 duplicate completion rows cannot inflate progress")
  void duplicateCompletionIsImpossible() {
    completeRow(enrollment(u02, course), l1);
    assertThatThrownBy(() -> completeRow(enrollment(u02, course), l1))
        .isInstanceOf(DataIntegrityViolationException.class);
    assertThat(learningProgress.progress(u02, course).completedLessons()).isEqualTo(1);
    assertThat(learningProgress.progress(u02, course).progressPercentage()).isEqualTo(50);
  }

  @Test
  @DisplayName("UTC-LRN-050 learner cannot read another learner's progress")
  void progressIsPrivate() throws Exception {
    lessons.complete(u02, l1);
    mvc.perform(get("/api/me/courses/" + course + "/progress").with(user(principal(u01))))
        .andExpect(status().isForbidden());
    courses.enroll(u01, course);
    assertThat(learningProgress.progress(u01, course).completedLessons()).isZero();
  }

  // ---- XP ----

  @Test
  @DisplayName("UTC-LRN-052 XP award updates balance and ledger once")
  void xpAwardUpdatesBalanceAndLedger() {
    userProgress.awardXp(withXp(30), "EVENT1", 10, "case");
    users.flush();
    assertThat(totalXp(u02)).isEqualTo(40);
    assertThat(ledger(u02)).isEqualTo(1);
  }

  @Test
  @DisplayName("UTC-LRN-053 the same event is rewarded once")
  void sameEventIsRewardedOnce() {
    var learner = withXp(30);
    userProgress.awardXp(learner, "LESSON_COMPLETED", 10, "case", "event1");
    userProgress.awardXp(learner, "LESSON_COMPLETED", 10, "case", "event1");
    users.flush();
    assertThat(totalXp(u02)).isEqualTo(40);
    assertThat(ledger(u02)).isEqualTo(1);
  }

  @Test
  @DisplayName("events without an identity are always rewarded")
  void eventsWithoutIdentityAreAlwaysRewarded() {
    var learner = withXp(30);
    userProgress.awardXp(learner, "EVENT1", 10, "case");
    userProgress.awardXp(learner, "EVENT1", 10, "case");
    users.flush();
    assertThat(totalXp(u02)).isEqualTo(50);
    assertThat(ledger(u02)).isEqualTo(2);
  }

  @Test
  @DisplayName("UTC-LRN-054 failed quiz grants no completion reward")
  void failedQuizGrantsNothing() {
    long xp = totalXp(u02);
    assertThat(take(quiz(l1, 70, ones(10)), 5)).containsEntry("passed", false);
    assertThat(events(u02, "QUIZ_PASSED")).isZero();
    assertThat(totalXp(u02)).isEqualTo(xp);
    assertThat(ledger(u02)).isZero();
  }

  @Test
  @DisplayName("UTC-LRN-057 distinct events accumulate XP")
  void distinctEventsAccumulate() {
    var learner = withXp(30);
    userProgress.awardXp(learner, "EVENT1", 10, "case", "event1");
    userProgress.awardXp(learner, "EVENT1", 5, "case", "event2");
    users.flush();
    assertThat(totalXp(u02)).isEqualTo(45);
    assertThat(ledger(u02)).isEqualTo(2);
  }

  @Test
  @Transactional(propagation = Propagation.NOT_SUPPORTED)
  @DisplayName("UTC-LRN-058 ledger failure rolls back the balance")
  void ledgerFailureRollsBack() {
    try {
      jdbc.update("UPDATE users SET total_xp=30 WHERE id=?", u02);
      var learner = users.findById(u02).orElseThrow();
      String tooLong = "x".repeat(300);
      assertThatThrownBy(() -> userProgress.awardXp(learner, "EVENT4", 10, tooLong))
          .isInstanceOf(DataIntegrityViolationException.class);
      assertThat(totalXp(u02)).isEqualTo(30);
      assertThat(ledger(u02)).isZero();
    } finally {
      // Without a test transaction the fixture is committed, so remove it explicitly.
      jdbc.update("DELETE FROM notifications WHERE user_id IN (?,?)", u01, u02);
      jdbc.update("DELETE FROM learning_events WHERE user_id IN (?,?)", u01, u02);
      jdbc.update("DELETE FROM enrollments WHERE course_id=?", course);
      jdbc.update("DELETE FROM lessons WHERE course_id=?", course);
      jdbc.update("DELETE FROM course_units WHERE course_id=?", course);
      jdbc.update("DELETE FROM courses WHERE id=?", course);
      jdbc.update("DELETE FROM users WHERE id IN (?,?)", u01, u02);
    }
  }

  // ---- Streak ----

  @Test
  @DisplayName("UTC-LRN-064 longest streak survives a reset")
  void longestStreakSurvivesReset() throws Exception {
    var learner = users.findById(u02).orElseThrow();
    learner.setStreakCount(9);
    learner.setLastActivityDate(LocalDate.now().minusDays(10));
    userProgress.awardXp(learner, "EVENT1", 10, "case");
    users.flush();
    assertThat(learner.getStreakCount()).isEqualTo(1);
    String body = mvc.perform(get("/api/learner/streak").with(user(principal(u02))))
        .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    assertThat(new ObjectMapper().readTree(body).path("result").path("longestStreak").asInt())
        .isGreaterThanOrEqualTo(9);
  }

  // ---- Milestones ----

  @Test
  @DisplayName("UTC-LRN-067 reaching the XP threshold awards the milestone")
  void reachingXpThresholdAwardsMilestone() {
    long badge = xpBadge(100);
    userProgress.awardXp(withXp(90), "EVENT1", 10, "case");
    users.flush();
    assertThat(totalXp(u02)).isEqualTo(100);
    assertThat(awards(badge)).isEqualTo(1);
  }

  @Test
  @DisplayName("UTC-LRN-068 milestone is not awarded below its threshold")
  void belowThresholdAwardsNothing() {
    long badge = xpBadge(100);
    achievements.checkAndAwardBadges(withXp(99), "TOTAL_XP", 99);
    users.flush();
    assertThat(awards(badge)).isZero();
  }

  @Test
  @DisplayName("UTC-LRN-069 passing the threshold awards the milestone once")
  void passingThresholdAwardsOnce() {
    long badge = xpBadge(100);
    achievements.checkAndAwardBadges(withXp(110), "TOTAL_XP", 110);
    users.flush();
    assertThat(awards(badge)).isEqualTo(1);
  }

  @Test
  @DisplayName("UTC-LRN-070 earned milestone is not awarded again")
  void earnedMilestoneIsNotRepeated() {
    long badge = xpBadge(100);
    var learner = withXp(110);
    achievements.checkAndAwardBadges(learner, "TOTAL_XP", 110);
    assertThat(achievements.checkAndAwardBadges(learner, "TOTAL_XP", 110)).isEmpty();
    users.flush();
    assertThat(awards(badge)).isEqualTo(1);
  }

  @Test
  @DisplayName("UTC-LRN-071 crossing two thresholds awards both milestones")
  void crossingTwoThresholdsAwardsBoth() {
    long badge50 = xpBadge(50);
    long badge100 = xpBadge(100);
    achievements.checkAndAwardBadges(withXp(120), "TOTAL_XP", 120);
    users.flush();
    assertThat(awards(badge50)).isEqualTo(1);
    assertThat(awards(badge100)).isEqualTo(1);
  }

  @Test
  @DisplayName("UTC-LRN-072 another learner's milestone is not returned")
  void milestonesArePrivate() {
    long badge = xpBadge(100);
    achievements.checkAndAwardBadges(withXp(110), "TOTAL_XP", 110);
    assertThat(badgeOf(u02, badge).getIsUnlocked()).isTrue();
    assertThat(badgeOf(u01, badge).getIsUnlocked()).isFalse();
  }

  @Test
  @DisplayName("UTC-LRN-073 summary shows earned and locked milestones")
  void summaryShowsEachStatus() {
    long earned = xpBadge(100);
    long locked = xpBadge(500);
    achievements.checkAndAwardBadges(withXp(110), "TOTAL_XP", 110);
    assertThat(badgeOf(u02, earned).getIsUnlocked()).isTrue();
    assertThat(badgeOf(u02, locked).getIsUnlocked()).isFalse();
  }

  // ---- Lesson unlock ----

  @Test
  @DisplayName("UTC-LRN-074 first lesson is available")
  void firstLessonIsAvailable() {
    assertThat(progress.canApplyProgress(u02, l1)).isTrue();
  }

  @Test
  @DisplayName("UTC-LRN-075 next lesson is locked before its prerequisite")
  void nextLessonIsLocked() {
    assertThat(progress.canApplyProgress(u02, l2)).isFalse();
  }

  @Test
  @DisplayName("UTC-LRN-076 completing the prerequisite unlocks the lesson")
  void prerequisiteUnlocksLesson() {
    lessons.complete(u02, l1);
    assertThat(progress.canApplyProgress(u02, l2)).isTrue();
  }

  @Test
  @DisplayName("UTC-LRN-077 passing the required quiz unlocks the next lesson")
  void passedQuizUnlocksLesson() {
    take(requiredQuiz(l1), 1);
    assertThat(progress.canApplyProgress(u02, l2)).isTrue();
  }

  @Test
  @DisplayName("UTC-LRN-078 failing the required quiz keeps the next lesson locked")
  void failedQuizKeepsLessonLocked() {
    take(requiredQuiz(l1), 0);
    assertThat(progress.canApplyProgress(u02, l2)).isFalse();
  }

  @Test
  @DisplayName("UTC-LRN-079 unlock state is per learner")
  void unlockIsPerLearner() {
    courses.enroll(u01, course);
    lessons.complete(u02, l1);
    assertThat(progress.canApplyProgress(u01, l2)).isFalse();
  }

  @Test
  @DisplayName("UTC-LRN-080 enrollment is mandatory for access")
  void enrollmentIsMandatory() {
    assertThat(progress.canApplyProgress(u01, l1)).isFalse();
    assertThat(progress.canApplyProgress(u01, l2)).isFalse();
  }

  @Test
  @DisplayName("UTC-LRN-081 first lesson of the next module follows the previous module")
  void nextModuleFollowsPrevious() {
    long firstOfM2 = newLesson(course, newModule(course, 2), 3);
    lessons.complete(u02, l1);
    assertThat(progress.canApplyProgress(u02, firstOfM2)).isFalse();
    lessons.complete(u02, l2);
    assertThat(progress.canApplyProgress(u02, firstOfM2)).isTrue();
  }

  @Test
  @DisplayName("UTC-LRN-082 revoked completion locks the next lesson again")
  void revokedCompletionLocksAgain() {
    completeRow(enrollment(u02, course), l1);
    assertThat(progress.canApplyProgress(u02, l2)).isTrue();
    db.update("UPDATE lesson_progress SET status='IN_PROGRESS',completed_at=NULL WHERE lesson_id=?", l1);
    assertThat(progress.canApplyProgress(u02, l2)).isFalse();
  }

  @Test
  @DisplayName("UTC-LRN-083 circular prerequisites are rejected")
  void circularPrerequisitesAreRejected() {
    content.editLesson(l2, lessonRequest("NORMAL", List.of(l1)));
    assertThatThrownBy(() -> content.editLesson(l1, lessonRequest("NORMAL", List.of(l2))))
        .isInstanceOf(ContentException.class).hasMessageContaining("Circular");
  }

  // ---- Helpers ----

  private record Quiz(long id, List<Long> questions) {}

  private Quiz quiz(long lesson, int passingScore, List<Integer> points) {
    long quiz = db.insert("INSERT INTO quizzes(title,description,quiz_type,course_id,lesson_id,"
        + "passing_score,status) VALUES('Quiz','Instructions','LESSON',?,?,?,'PUBLISHED')",
        course, lesson, passingScore);
    var questions = new ArrayList<Long>();
    for (int i = 0; i < points.size(); i++) {
      String prompt = "Question " + UUID.randomUUID();
      long question = db.insert("INSERT INTO questions(question_type,prompt,difficulty,status)"
          + " VALUES('MULTIPLE_CHOICE',?,'A1','PUBLISHED')", prompt);
      db.insert("INSERT INTO question_versions(question_id,version_number,question_type,prompt,difficulty,"
              + "correct_answer_json,options_snapshot_json) VALUES(?,1,'MULTIPLE_CHOICE',?,'A1',?,?)",
          question, prompt, "{\"optionIds\":[\"yes\"]}",
          "[{\"id\":\"yes\",\"text\":\"Yes\"},{\"id\":\"no\",\"text\":\"No\"}]");
      db.update("INSERT INTO quiz_questions(quiz_id,question_id,order_index,points) VALUES(?,?,?,?)",
          quiz, question, i + 1, points.get(i));
      questions.add(question);
    }
    return new Quiz(quiz, questions);
  }

  private Quiz requiredQuiz(long lesson) {
    var q = quiz(lesson, 70, ones(1));
    activities.create(lesson, new ContentRequests.Activity("QUIZ", "Quiz", "Pass", db.json("{}"), true,
        BigDecimal.ONE, "PUBLISHED", q.id(), List.of()));
    return q;
  }

  private static List<Integer> ones(int count) {
    return Collections.nCopies(count, 1);
  }

  /** Answers the first {@code correct} questions correctly, the rest incorrectly, then submits as U02. */
  private Map<String, Object> take(Quiz q, int correct) {
    long attempt = start(u02, q);
    for (int i = 0; i < q.questions().size(); i++)
      quizzes.save(u02, attempt, q.questions().get(i), answer(i < correct ? "yes" : "no"));
    return quizzes.submit(u02, attempt);
  }

  private long start(long user, Quiz q) {
    return id(quizzes.start(user, q.id()));
  }

  private JsonNode answer(String option) {
    return db.json("{\"optionIds\":[\"" + option + "\"]}");
  }

  private static String percentage(Map<String, Object> result) {
    return result.get("percentage").toString();
  }

  private static long id(Map<String, Object> row) {
    return ((Number) row.get("id")).longValue();
  }

  private static List<Map<String, Object>> list(Map<String, Object> row, String key) {
    return (List<Map<String, Object>>) row.get(key);
  }

  private long text(long lesson) {
    return activities.create(lesson, new ContentRequests.Activity("TEXT", "Read", "Read",
        db.json("{\"body\":\"Xin chào\"}"), true, BigDecimal.ZERO, "PUBLISHED", null, List.of()));
  }

  private Object firstMilestone() {
    var module = list(paths.me(u02), "roadmap").getFirst();
    return ((Map<String, Object>) module.get("milestone")).get("state");
  }

  private long tenLessons(int completed) {
    long ten = newCourse();
    long module = newModule(ten, 1);
    courses.enroll(u02, ten);
    for (int i = 1; i <= 10; i++) {
      long lesson = newLesson(ten, module, i);
      if (i <= completed) completeRow(enrollment(u02, ten), lesson);
    }
    return ten;
  }

  private void assertProgress(long course, int completed, int percent) {
    var result = learningProgress.progress(u02, course);
    assertThat(result.totalLessons()).isEqualTo(10);
    assertThat(result.completedLessons()).isEqualTo(completed);
    assertThat(result.progressPercentage()).isEqualTo(percent);
    assertThat(percentOf(course)).isEqualTo(percent);
  }

  private int percentOf(long course) {
    return ((Number) progress.courseProgress(u02, course).get("progressPercentage")).intValue();
  }

  private User withXp(int xp) {
    var learner = users.findById(u02).orElseThrow();
    learner.setTotalXp(xp);
    return users.saveAndFlush(learner);
  }

  private long xpBadge(int threshold) {
    Badge badge = new Badge();
    badge.setCode("XP" + threshold + "-" + UUID.randomUUID().toString().substring(0, 8));
    badge.setName("XP " + threshold);
    badge.setDescription("XP milestone");
    badge.setCategory("XP");
    badge.setConditionType("TOTAL_XP");
    badge.setConditionValue(threshold);
    badge.setXpReward(0);
    badge.setStatus("ACTIVE");
    return badges.saveAndFlush(badge).getId();
  }

  private BadgeResponse badgeOf(long user, long badge) {
    String email = users.findById(user).orElseThrow().getEmail();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(email, null, List.of()));
    return achievements.getUserBadges().stream()
        .filter(item -> item.getId().equals(badge)).findFirst().orElseThrow();
  }

  private long awards(long badge) {
    return db.count("SELECT count(*) FROM user_badges WHERE user_id=? AND badge_id=?", u02, badge);
  }

  private long totalXp(long user) {
    return db.count("SELECT COALESCE(total_xp,0) FROM users WHERE id=?", user);
  }

  private long ledger(long user) {
    return db.count("SELECT count(*) FROM xp_transactions WHERE user_id=?", user);
  }

  private long events(long user, String type) {
    return db.count("SELECT count(*) FROM learning_events WHERE user_id=? AND event_type=?", user, type);
  }

  private long attempts(long user) {
    return db.count("SELECT count(*) FROM quiz_attempts WHERE user_id=?", user);
  }

  private long activityRows(long user) {
    return db.count("SELECT count(*) FROM activity_progress WHERE user_id=?", user);
  }

  private long completedActivity(long user, long activity) {
    return db.count("SELECT count(*) FROM activity_progress WHERE user_id=? AND activity_id=?"
        + " AND status='COMPLETED'", user, activity);
  }

  private long lessonDone(long user, long lesson) {
    return db.count("SELECT count(*) FROM lesson_progress p JOIN enrollments e ON e.id=p.enrollment_id"
        + " WHERE e.user_id=? AND p.lesson_id=? AND p.status='COMPLETED'", user, lesson);
  }

  private long enrollment(long user, long course) {
    return db.count("SELECT id FROM enrollments WHERE user_id=? AND course_id=?", user, course);
  }

  private void completeRow(long enrollment, long lesson) {
    db.insert("INSERT INTO lesson_progress(enrollment_id,lesson_id,status,started_at,completed_at,"
        + "progress_percent) VALUES(?,?,'COMPLETED',CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,100)",
        enrollment, lesson);
  }

  private static LearnerPrincipal principal(long user) {
    return new LearnerPrincipal(user, user + "@progress-case.test", "", true);
  }

  private static ContentRequests.Lesson lessonRequest(String type, List<Long> prerequisites) {
    String code = "case-" + UUID.randomUUID();
    return new ContentRequests.Lesson(code, code, "Lesson", "Description", type, 5, prerequisites);
  }

  private long missingId(String table) {
    return db.count("SELECT COALESCE(MAX(id),0)+1000000 FROM " + table);
  }

  private long newUser() {
    return db.insert("INSERT INTO users(email,password_hash,enabled) VALUES(?,'test',true)",
        UUID.randomUUID() + "@progress-case.test");
  }

  private long newCourse() {
    String code = "case-" + UUID.randomUUID();
    return db.insert("INSERT INTO courses(code,slug,title,description,level,estimated_duration,status)"
        + " VALUES(?,?,'Course','Description','A1',60,'PUBLISHED')", code, code);
  }

  private long newModule(long course, int order) {
    return db.insert("INSERT INTO course_units(course_id,code,title_en,title_vi,description_en,"
            + "description_vi,sort_order,status) VALUES(?,?,'Stage','Giai đoạn','','',?,'PUBLISHED')",
        course, "M-" + UUID.randomUUID(), order);
  }

  private long newLesson(long course, long module, int order) {
    return db.insert("INSERT INTO lessons(course_id,unit_id,code,title,description,lesson_order,"
            + "unit_sort_order,content,estimated_duration,published)"
            + " VALUES(?,?,?,'Lesson','Description',?,?,'{}',10,true)",
        course, module, "L-" + UUID.randomUUID(), order, order);
  }

  private static void assertCode(Runnable action, String code) {
    assertThatThrownBy(action::run).isInstanceOfSatisfying(ContentException.class,
        error -> assertThat(error.code).isEqualTo(code));
  }

  private static void assertStatus(Runnable action, int status) {
    assertThatThrownBy(action::run).isInstanceOfSatisfying(ContentException.class,
        error -> assertThat(error.status.value()).isEqualTo(status));
  }
}
