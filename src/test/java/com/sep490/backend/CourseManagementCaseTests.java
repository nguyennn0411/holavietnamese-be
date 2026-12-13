package com.sep490.backend;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.JsonNode;
import com.sep490.backend.common.exception.ContentException;
import com.sep490.backend.common.exception.LearningException;
import com.sep490.backend.modules.learning.authoring.dto.ContentRequests;
import com.sep490.backend.modules.learning.authoring.service.CourseContentService;
import com.sep490.backend.modules.learning.course.service.CourseService;
import com.sep490.backend.modules.learning.lesson.service.ActivityProgressService;
import com.sep490.backend.modules.learning.lesson.service.LessonService;
import com.sep490.backend.modules.learning.path.dto.LearningPathRequests;
import com.sep490.backend.modules.learning.path.service.LearningPathService;
import com.sep490.backend.modules.learning.quiz.service.QuizService;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/** Course Management cases of Report 5.1; each display name starts with the documented case ID. */
@SpringBootTest
@Transactional
@SuppressWarnings("unchecked")
class CourseManagementCaseTests {
  @Autowired ContentStore db;
  @Autowired JdbcTemplate jdbc;
  @Autowired CourseContentService content;
  @Autowired CourseService courses;
  @Autowired LearningPathService paths;
  @Autowired QuizService quizzes;
  @Autowired ActivityProgressService progress;
  @Autowired LessonService lessonService;

  private String token;
  private long learner;

  @BeforeEach
  void fixture() throws Exception {
    try (var connection = jdbc.getDataSource().getConnection()) {
      if (!connection.getMetaData().getURL().matches("jdbc:mysql://[^/]+/hola_vietnamese_test(\\?.*)?"))
        throw new IllegalStateException("Only isolated test databases are allowed.");
    }
    token = "t" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    learner = user(null);
  }

  // ---- Course catalog ----

  @Test
  @DisplayName("UTC-CRS-001 public listing contains published courses only")
  void listsPublishedCoursesOnly() {
    long published = course("Published", "A1", "PUBLISHED");
    course("Draft", "A1", "DRAFT");
    var page = catalog(Map.of("page", "0", "size", "10"));
    assertThat(page.content()).extracting("id").containsExactly(published);
    assertThat(page.totalElements()).isEqualTo(1);
  }

  @Test
  @DisplayName("UTC-CRS-002 non-public courses are excluded")
  void hidesNonPublicCourses() {
    long published = course("Visible", "A1", "PUBLISHED");
    for (String status : List.of("DRAFT", "REVIEW", "REJECTED", "ARCHIVED"))
      course("Hidden " + status, "A1", status);
    assertThat(catalog(Map.of()).content()).extracting("id").containsExactly(published);
  }

  @Test
  @DisplayName("UTC-CRS-003 level filter returns only that level")
  void filtersByLevel() {
    long a1 = course("One", "A1", "PUBLISHED");
    course("Two", "A2", "PUBLISHED");
    course("Three", "B1", "PUBLISHED");
    var page = catalog(Map.of("level", "A1"));
    assertThat(page.content()).extracting("id").containsExactly(a1);
    assertThat(page.content()).extracting("level").containsOnly("A1");
  }

  @Test
  @DisplayName("UTC-CRS-004 keyword search ignores case")
  void searchesCaseInsensitively() {
    long basics = course("Vietnamese Basics", "A1", "PUBLISHED");
    var page = content.list(Map.of("q", (token + " VIETNAMESE").toUpperCase()), false);
    assertThat(page.content()).extracting("id").containsExactly(basics);
  }

  @Test
  @DisplayName("UTC-CRS-005 unmatched keyword returns an empty page")
  void unmatchedKeywordReturnsEmptyPage() {
    var page = content.list(Map.of("q", "nonexistent-course-" + token), false);
    assertThat(page.content()).isEmpty();
    assertThat(page.totalElements()).isZero();
  }

  @Test
  @DisplayName("UTC-CRS-006 first page is limited to page size")
  void firstPageIsLimited() {
    for (int i = 0; i < 11; i++) course("Paged " + i, "A1", "PUBLISHED");
    var page = catalog(Map.of("page", "0", "size", "10"));
    assertThat(page.content()).hasSize(10);
    assertThat(page.totalElements()).isEqualTo(11);
  }

  @Test
  @DisplayName("UTC-CRS-007 second page contains the remaining course")
  void secondPageContainsRemainder() {
    for (int i = 0; i < 11; i++) course("Paged " + i, "A1", "PUBLISHED");
    var first = catalog(Map.of("page", "0", "size", "10"));
    var second = catalog(Map.of("page", "1", "size", "10"));
    assertThat(second.content()).hasSize(1);
    assertThat(first.content()).extracting("id")
        .doesNotContain(second.content().getFirst().get("id"));
  }

  @Test
  @DisplayName("UTC-CRS-008 invalid pagination is rejected")
  void rejectsInvalidPagination() {
    for (var params : List.of(Map.of("page", "-1"), Map.of("size", "0")))
      assertThatThrownBy(() -> content.list(params, false))
          .isInstanceOfSatisfying(ContentException.class,
              error -> assertThat(error.code).isEqualTo("VALIDATION_ERROR"));
  }

  @Test
  @DisplayName("UTC-CRS-009 sorting by name has a deterministic secondary key")
  void nameSortHasSecondaryKey() {
    ContentStore store = mock(ContentStore.class);
    when(store.count(anyString(), any(Object[].class))).thenReturn(0L);
    when(store.rows(anyString(), any(Object[].class))).thenReturn(List.of());
    new CourseContentService(store).list(Map.of("sort", "title,asc"), false);
    var sql = ArgumentCaptor.forClass(String.class);
    verify(store).rows(sql.capture(), any(Object[].class));
    String order = sql.getValue().substring(sql.getValue().lastIndexOf("ORDER BY"));
    assertThat(order).as("courses sharing a title need a unique tie-breaker").contains("c.id");
  }

  // ---- Course detail ----

  @Test
  @DisplayName("UTC-CRS-010 detail returns metadata and public modules")
  void detailReturnsMetadataAndPublicModules() {
    long course = course("Detail", "A1", "PUBLISHED");
    long visible = module(course, 1);
    long hidden = module(course, 2);
    db.update("UPDATE course_units SET status='DRAFT' WHERE id=?", hidden);
    var detail = content.detail(course, null, false);
    assertThat(detail).containsEntry("id", course).containsEntry("level", "A1")
        .containsEntry("title", token + " Detail").containsEntry("estimatedMinutes", 60);
    assertThat(modules(detail)).extracting("id").containsExactly(visible);
  }

  @Test
  @DisplayName("UTC-CRS-011 missing course is reported without writes")
  void missingCourseIsReported() {
    long before = db.count("SELECT count(*) FROM courses");
    assertThatThrownBy(() -> content.detail(missingId("courses"), learner, false))
        .isInstanceOfSatisfying(ContentException.class,
            error -> assertThat(error.status.value()).isEqualTo(404));
    assertThat(db.count("SELECT count(*) FROM courses")).isEqualTo(before);
  }

  @Test
  @DisplayName("UTC-CRS-012 learner cannot open an unpublished course")
  void draftDetailIsHidden() {
    long draft = course("Draft", "A1", "DRAFT");
    assertThatThrownBy(() -> content.detail(draft, learner, false))
        .isInstanceOfSatisfying(ContentException.class,
            error -> assertThat(error.code).isEqualTo("COURSE_NOT_PUBLISHED"));
  }

  @Test
  @DisplayName("UTC-CRS-013 course without modules returns an empty list")
  void emptyCourseHasEmptyModules() {
    long course = course("Empty", "A1", "PUBLISHED");
    var detail = content.detail(course, learner, false);
    assertThat(detail).containsEntry("id", course);
    assertThat(modules(detail)).isNotNull().isEmpty();
  }

  @Test
  @DisplayName("UTC-CRS-014 viewing detail does not enroll the learner")
  void viewingDetailDoesNotEnroll() {
    long course = course("View only", "A1", "PUBLISHED");
    var detail = content.detail(course, learner, false);
    assertThat(detail.get("enrollment")).isNull();
    assertThat(enrollmentCount(learner, course)).isZero();
  }

  @Test
  @DisplayName("UTC-CRS-015 null course ID is rejected")
  void nullCourseIdIsRejected() {
    assertThatThrownBy(() -> courses.course(null)).isInstanceOf(LearningException.class);
  }

  @Test
  @DisplayName("UTC-CRS-016 modules and lessons follow their configured order")
  void modulesAndLessonsAreOrdered() {
    long course = course("Ordered", "A1", "PUBLISHED");
    long later = module(course, 2);
    long earlier = module(course, 1);
    long second = lesson(course, earlier, 2);
    long first = lesson(course, earlier, 1);
    var modules = modules(content.detail(course, learner, false));
    assertThat(modules).extracting("id").containsExactly(earlier, later);
    assertThat(lessons(modules.getFirst())).extracting("id").containsExactly(first, second);
  }

  // ---- Enrollment ----

  @Test
  @DisplayName("UTC-CRS-017 enrolling creates exactly one NOT_STARTED enrollment")
  void enrollingCreatesOneEnrollment() {
    long course = course("Enroll", "A1", "PUBLISHED");
    assertThat(courses.enroll(learner, course).status().name()).isEqualTo("NOT_STARTED");
    assertThat(enrollmentCount(learner, course)).isEqualTo(1);
  }

  @Test
  @DisplayName("UTC-CRS-018 enrolling twice is idempotent")
  void enrollingTwiceIsIdempotent() {
    long course = course("Twice", "A1", "PUBLISHED");
    var first = courses.enroll(learner, course);
    assertThat(courses.enroll(learner, course).id()).isEqualTo(first.id());
    assertThat(enrollmentCount(learner, course)).isEqualTo(1);
  }

  @Test
  @DisplayName("UTC-CRS-019 enrolling in a missing course is rejected")
  void missingCourseCannotBeEnrolled() {
    long missing = missingId("courses");
    assertThatThrownBy(() -> courses.enroll(learner, missing))
        .isInstanceOfSatisfying(LearningException.class,
            error -> assertThat(error.kind()).isEqualTo(LearningException.Kind.NOT_FOUND));
    assertThat(enrollmentCount(learner, missing)).isZero();
  }

  @Test
  @DisplayName("UTC-CRS-020 enrolling in a draft course is rejected")
  void draftCourseCannotBeEnrolled() {
    long draft = course("Draft", "A1", "DRAFT");
    assertThatThrownBy(() -> courses.enroll(learner, draft)).isInstanceOf(LearningException.class);
    assertThat(enrollmentCount(learner, draft)).isZero();
  }

  @Test
  @DisplayName("UTC-CRS-021 missing user cannot enroll")
  void missingUserCannotEnroll() {
    long course = course("No user", "A1", "PUBLISHED");
    long missing = missingId("users");
    assertThatThrownBy(() -> courses.enroll(missing, course)).isInstanceOf(ContentException.class);
    assertThat(enrollmentCount(missing, course)).isZero();
  }

  @Test
  @DisplayName("UTC-CRS-022 enrollment status is present for an enrolled learner")
  void enrolledLearnerHasStatus() {
    long course = course("Status", "A1", "PUBLISHED");
    courses.enroll(learner, course);
    assertThat(courses.enrollmentStatus(learner, course)).isPresent();
  }

  @Test
  @DisplayName("UTC-CRS-023 enrollment status is empty for another learner")
  void unenrolledLearnerHasNoStatus() {
    long course = course("Status", "A1", "PUBLISHED");
    courses.enroll(user(null), course);
    assertThat(courses.enrollmentStatus(learner, course)).isEmpty();
  }

  @Test
  @DisplayName("UTC-CRS-024 enrolling does not complete any lesson")
  void enrollingStartsWithoutCompletedLessons() {
    long course = course("Fresh", "A1", "PUBLISHED");
    lesson(course, module(course, 1), 1);
    assertThat(courses.enroll(learner, course).progressPercentage()).isZero();
    assertThat(progress.courseProgress(learner, course)).containsEntry("completedLessons", 0L);
  }

  // UTC-CRS-025 is LearnerFeaturesIntegrationTests#concurrentEnrollmentsCreateOnlyOneRow.

  // ---- Learning path ----

  @Test
  @DisplayName("UTC-CRS-026 A1 placement recommends A1 and continues with A2")
  void recommendationStartsAtPlacementLevel() {
    unpublishAll();
    long a1 = course("Start", "A1", "PUBLISHED");
    course("Continue", "A2", "PUBLISHED");
    place(learner, "A1");
    var recommendation = paths.recommendation(learner);
    assertThat(recommendation).containsEntry("level", "A1").containsEntry("levelSource", "PLACEMENT");
    assertThat(path(recommendation)).extracting("id").containsExactly(a1);
    long a2Learner = user(null);
    place(a2Learner, "A2");
    assertThat(path(paths.recommendation(a2Learner))).extracting("level").containsExactly("A2");
  }

  @Test
  @DisplayName("UTC-CRS-027 unsupported A0 is never recommended")
  void unsupportedLevelIsNotRecommended() {
    unpublishAll();
    long a1 = course("Supported", "A1", "PUBLISHED");
    long a0 = course("Unsupported", "A0", "PUBLISHED");
    place(learner, "A1");
    assertThat(path(paths.recommendation(learner))).extracting("id")
        .contains(a1).doesNotContain(a0);
  }

  @Test
  @DisplayName("UTC-CRS-028 C1 placement never exceeds C1")
  void c1RecommendationStaysAtC1() {
    unpublishAll();
    long c1 = course("Advanced", "C1", "PUBLISHED");
    course("Mastery", "C2", "PUBLISHED");
    place(learner, "C1");
    assertThat(path(paths.recommendation(learner))).extracting("id").containsExactly(c1);
  }

  @Test
  @DisplayName("UTC-CRS-029 applying a path saves it once for the learner")
  void applyingPathSavesItOnce() {
    long course = course("Path", "A1", "PUBLISHED");
    paths.apply(learner, List.of(course));
    assertThat(pathRows(learner)).isEqualTo(1);
    assertThat(activeCourse(learner)).isEqualTo(course);
  }

  @Test
  @DisplayName("UTC-CRS-030 applying the same path again creates no duplicate")
  void reapplyingPathCreatesNoDuplicate() {
    long course = course("Path", "A1", "PUBLISHED");
    paths.apply(learner, List.of(course));
    paths.apply(learner, List.of(course));
    assertThat(pathRows(learner)).isEqualTo(1);
    assertThat(enrollmentCount(learner, course)).isEqualTo(1);
  }

  @Test
  @DisplayName("UTC-CRS-031 learner without a level is asked for placement")
  void missingPlacementRequiresLevel() {
    assertThat(paths.recommendation(learner)).containsEntry("requiresLevel", true)
        .containsEntry("recommendedCourse", null);
  }

  @Test
  @DisplayName("UTC-CRS-032 applying another learner's courses leaves their path untouched")
  void applyingDoesNotChangeAnotherLearnersPath() {
    long owner = user("A1");
    long first = course("Owner first", "A1", "PUBLISHED");
    long second = course("Owner second", "A1", "PUBLISHED");
    paths.apply(owner, List.of(first, second));
    long ownerCourse = activeCourse(owner);
    paths.apply(learner, List.of(second));
    assertThat(pathRows(owner)).isEqualTo(2);
    assertThat(activeCourse(owner)).isEqualTo(ownerCourse);
    assertThat(pathRows(learner)).isEqualTo(1);
  }

  @Test
  @DisplayName("UTC-CRS-033 changing the path keeps existing progress")
  void changingPathPreservesProgress() {
    long a1 = course("Old", "A1", "PUBLISHED");
    long a1Lesson = lesson(a1, module(a1, 1), 1);
    long a2 = course("New", "A2", "PUBLISHED");
    place(learner, "A1");
    paths.apply(learner, List.of(a1));
    complete(learner, a1, a1Lesson);
    place(learner, "A2");
    paths.apply(learner, List.of(a2));
    assertThat(activeCourse(learner)).isEqualTo(a2);
    assertThat(progress.courseProgress(learner, a1)).containsEntry("completedLessons", 1L);
  }

  // ---- Modules ----

  @Test
  @DisplayName("UTC-CRS-034 modules are returned in sequence")
  void modulesAreInSequence() {
    long course = course("Modules", "A1", "PUBLISHED");
    long m1 = module(course, 1);
    long m2 = module(course, 2);
    assertThat(modules(content.detail(course, learner, false))).extracting("id")
        .containsExactly(m1, m2);
  }

  @Test
  @DisplayName("UTC-CRS-035 module does not contain another course's lesson")
  void moduleExcludesForeignLessons() {
    long courseA = course("A", "A1", "PUBLISHED");
    long courseB = course("B", "A1", "PUBLISHED");
    long m1 = module(courseA, 1);
    long own = lesson(courseA, m1, 1);
    long foreign = lesson(courseB, module(courseB, 1), 1);
    assertThat(lessons(modules(content.detail(courseA, learner, false)).getFirst()))
        .extracting("id").containsExactly(own).doesNotContain(foreign);
  }

  @Test
  @DisplayName("UTC-CRS-036 empty course returns an empty module list")
  void emptyModuleListIsNotNull() {
    assertThat(modules(content.detail(course("Empty", "A1", "PUBLISHED"), null, false)))
        .isNotNull().isEmpty();
  }

  @Test
  @DisplayName("UTC-CRS-037 missing module is reported")
  void missingModuleIsReported() {
    long missing = missingId("course_units");
    assertThatThrownBy(() -> content.editModule(missing, new ContentRequests.Module("X", "X")))
        .isInstanceOfSatisfying(ContentException.class,
            error -> assertThat(error.status.value()).isEqualTo(404));
    assertThat(db.count("SELECT count(*) FROM course_units WHERE id=?", missing)).isZero();
  }

  @Test
  @DisplayName("UTC-CRS-038 module exposes its three available lessons")
  void moduleContainsThreeLessons() {
    long course = course("Three", "A1", "PUBLISHED");
    long module = module(course, 1);
    for (int i = 1; i <= 3; i++) lesson(course, module, i);
    assertThat(lessons(modules(content.detail(course, learner, false)).getFirst())).hasSize(3);
  }

  @Test
  @DisplayName("UTC-CRS-039 untouched module has no completed lessons")
  void untouchedModuleIsIncomplete() {
    long course = course("Untouched", "A1", "PUBLISHED");
    long module = module(course, 1);
    lesson(course, module, 1);
    lesson(course, module, 2);
    var roadmap = (List<Map<String, Object>>) paths.apply(learner, List.of(course)).get("roadmap");
    assertThat(lessons(roadmap.getFirst())).extracting("state").doesNotContain("COMPLETED");
    assertThat((Map<String, Object>) roadmap.getFirst().get("milestone"))
        .containsEntry("state", "LOCKED");
  }

  // ---- Final assessment ----

  @Test
  @DisplayName("UTC-CRS-040 final can start after all lessons are completed")
  void finalStartsAfterAllLessons() {
    var f = finalFixture(70, 100);
    f.lessons().forEach(lesson -> complete(learner, f.course(), lesson));
    assertThat(quizzes.start(learner, f.quiz())).containsEntry("status", "IN_PROGRESS");
  }

  @Test
  @DisplayName("UTC-CRS-041 final cannot start while a required lesson is incomplete")
  void finalIsBlockedWhileLessonIncomplete() {
    var f = finalFixture(70, 100);
    complete(learner, f.course(), f.lessons().getFirst());
    assertThatThrownBy(() -> quizzes.start(learner, f.quiz())).isInstanceOf(ContentException.class);
    assertThat(db.count("SELECT count(*) FROM quiz_attempts WHERE user_id=?", learner)).isZero();
  }

  @Test
  @DisplayName("a final placed inside the last lesson opens once the other lessons are completed")
  void finalInsideLastLessonDoesNotLockItself() {
    Final f = finalFixture(70, 70);
    long last = f.lessons().getLast();
    db.insert("INSERT INTO lesson_activities(lesson_id,activity_type,title,content_json,order_index,is_required,"
        + "status,quiz_id) VALUES(?,'QUIZ','Final','{}',99,true,'PUBLISHED',?)", last, f.quiz());
    assertThatThrownBy(() -> quizzes.start(learner, f.quiz())).hasMessageContaining("Complete every lesson");
    f.lessons().stream().filter(l -> l != last).forEach(l -> complete(learner, f.course(), l));
    assertThat(quizzes.start(learner, f.quiz())).containsEntry("status", "IN_PROGRESS");
  }

  @Test
  @DisplayName("an open final attempt can still be resumed after a lesson is added")
  void openFinalAttemptCanBeResumed() {
    var f = finalFixture(70, 100);
    f.lessons().forEach(lesson -> complete(learner, f.course(), lesson));
    var attempt = quizzes.start(learner, f.quiz());
    lesson(f.course(), module(f.course(), 2), 3);
    assertThat(quizzes.start(learner, f.quiz()).get("id")).isEqualTo(attempt.get("id"));
  }

  @Test
  @DisplayName("UTC-CRS-042 score 80 passes a 70 threshold")
  void score80Passes() {
    var f = finalFixture(70, 80);
    f.lessons().forEach(lesson -> complete(learner, f.course(), lesson));
    var result = submitFinal(f);
    assertThat(result).containsEntry("passed", true).containsEntry("status", "SUBMITTED");
    assertThat(result.get("percentage").toString()).isEqualTo("80.00");
  }

  @Test
  @DisplayName("UTC-CRS-043 score 69 fails and keeps the course incomplete")
  void score69Fails() {
    var f = finalFixture(70, 69);
    f.lessons().forEach(lesson -> complete(learner, f.course(), lesson));
    var result = submitFinal(f);
    assertThat(result.get("percentage").toString()).isEqualTo("69.00");
    assertThat(result).containsEntry("passed", false);
    assertThat(progress.courseProgress(learner, f.course()).get("status")).isNotEqualTo("COMPLETED");
  }

  @Test
  @DisplayName("UTC-CRS-044 score 70 passes at the threshold")
  void score70Passes() {
    var f = finalFixture(70, 70);
    f.lessons().forEach(lesson -> complete(learner, f.course(), lesson));
    var result = submitFinal(f);
    assertThat(result.get("percentage").toString()).isEqualTo("70.00");
    assertThat(result).containsEntry("passed", true);
  }

  @Test
  @DisplayName("UTC-CRS-045 course stays incomplete without the mandatory final")
  void courseNeedsMandatoryFinal() {
    var f = finalFixture(70, 100);
    f.lessons().forEach(lesson -> complete(learner, f.course(), lesson));
    progress.evaluateFinalAssessmentCompletion(learner, f.quiz());
    assertThat(progress.courseProgress(learner, f.course()).get("status")).isNotEqualTo("COMPLETED");
    assertThat(completionEvents(f.course())).isZero();
  }

  @Test
  @DisplayName("finishing lessons without activities does not complete a course whose final is not passed")
  void lessonsWithoutActivitiesStillNeedTheFinal() {
    var f = finalFixture(70, 100);
    f.lessons().forEach(lesson -> lessonService.complete(learner, lesson));
    assertThat(progress.courseProgress(learner, f.course()).get("status")).isNotEqualTo("COMPLETED");
    assertThat(completionEvents(f.course())).isZero();

    submitFinal(f);
    assertThat(progress.courseProgress(learner, f.course())).containsEntry("status", "COMPLETED");
    assertThat(completionEvents(f.course())).isEqualTo(1);

    // Reopening a lesson must not take the completion away.
    lessonService.start(learner, f.lessons().getFirst());
    assertThat(progress.courseProgress(learner, f.course())).containsEntry("status", "COMPLETED");
  }

  @Test
  @DisplayName("UTC-CRS-046 resubmitting a final grants nothing twice")
  void finalCannotBeSubmittedTwice() {
    var f = finalFixture(70, 100);
    f.lessons().forEach(lesson -> complete(learner, f.course(), lesson));
    long attempt = ((Number) submitFinal(f).get("id")).longValue();
    assertThatThrownBy(() -> quizzes.submit(learner, attempt))
        .isInstanceOfSatisfying(ContentException.class,
            error -> assertThat(error.code).isEqualTo("ATTEMPT_ALREADY_SUBMITTED"));
    assertThat(completionEvents(f.course())).isEqualTo(1);
  }

  // ---- Helpers ----

  private record Final(long course, List<Long> lessons, long quiz, long right, long wrong) {}

  /** Two-question course final where the first question is worth {@code firstPoints} of 100. */
  private Final finalFixture(int passingScore, int firstPoints) {
    long course = course("Final", "A1", "PUBLISHED");
    long module = module(course, 1);
    var lessons = List.of(lesson(course, module, 1), lesson(course, module, 2));
    long quiz = db.insert("INSERT INTO quizzes(title,quiz_type,course_id,passing_score,status)"
        + " VALUES('Final','COURSE',?,?,'PUBLISHED')", course, passingScore);
    long right = question(quiz, 1, firstPoints);
    long wrong = firstPoints == 100 ? 0 : question(quiz, 2, 100 - firstPoints);
    db.update("UPDATE courses SET final_assessment_quiz_id=? WHERE id=?", quiz, course);
    courses.enroll(learner, course);
    return new Final(course, lessons, quiz, right, wrong);
  }

  private Map<String, Object> submitFinal(Final f) {
    long attempt = ((Number) quizzes.start(learner, f.quiz()).get("id")).longValue();
    quizzes.save(learner, attempt, f.right(), answer("yes"));
    if (f.wrong() != 0) quizzes.save(learner, attempt, f.wrong(), answer("no"));
    return quizzes.submit(learner, attempt);
  }

  private long question(long quiz, int order, int points) {
    long question = db.insert("INSERT INTO questions(question_type,prompt,difficulty,status)"
        + " VALUES('MULTIPLE_CHOICE',?,'A1','PUBLISHED')", token + order);
    db.insert("INSERT INTO question_versions(question_id,version_number,question_type,prompt,"
            + "difficulty,correct_answer_json,options_snapshot_json) VALUES(?,1,'MULTIPLE_CHOICE',?,'A1',?,?)",
        question, token + order, "{\"optionIds\":[\"yes\"]}",
        "[{\"id\":\"yes\",\"text\":\"Yes\"},{\"id\":\"no\",\"text\":\"No\"}]");
    db.update("INSERT INTO quiz_questions(quiz_id,question_id,order_index,points) VALUES(?,?,?,?)",
        quiz, question, order, points);
    return question;
  }

  private JsonNode answer(String option) {
    return db.json("{\"optionIds\":[\"" + option + "\"]}");
  }

  private com.sep490.backend.modules.learning.shared.dto.PageResponse<Map<String, Object>> catalog(
      Map<String, String> extra) {
    var params = new java.util.HashMap<>(extra);
    params.put("q", token);
    return content.list(params, false);
  }

  private void unpublishAll() {
    db.update("UPDATE courses SET status='DRAFT' WHERE status='PUBLISHED'");
  }

  private void place(long user, String level) {
    paths.updatePreferences(user,
        new LearningPathRequests.Preferences(level, "PLACEMENT", null, null, null));
  }

  private static List<Map<String, Object>> path(Map<String, Object> recommendation) {
    return (List<Map<String, Object>>) recommendation.get("recommendedPath");
  }

  private static List<Map<String, Object>> modules(Map<String, Object> detail) {
    return (List<Map<String, Object>>) detail.get("modules");
  }

  private static List<Map<String, Object>> lessons(Map<String, Object> module) {
    return (List<Map<String, Object>>) module.get("lessons");
  }

  private long completionEvents(long course) {
    return db.count("SELECT count(*) FROM learning_events WHERE user_id=? AND entity_id=?"
        + " AND event_type='COURSE_COMPLETED'", learner, course);
  }

  private long enrollmentCount(long user, long course) {
    return db.count("SELECT count(*) FROM enrollments WHERE user_id=? AND course_id=?", user, course);
  }

  private long pathRows(long user) {
    return db.count("SELECT count(*) FROM learning_path_courses WHERE user_id=?", user);
  }

  private long activeCourse(long user) {
    return db.count("SELECT active_course_id FROM learning_path_preferences WHERE user_id=?", user);
  }

  private long missingId(String table) {
    return db.count("SELECT COALESCE(MAX(id),0)+1000000 FROM " + table);
  }

  private long user(String level) {
    return db.insert("INSERT INTO users(email,password_hash,enabled,target_level) VALUES(?,'test',true,?)",
        UUID.randomUUID() + "@course-case.test", level);
  }

  private long course(String title, String level, String status) {
    String code = "case-" + UUID.randomUUID();
    return db.insert("INSERT INTO courses(code,slug,title,description,level,estimated_duration,status)"
        + " VALUES(?,?,?,'Description',?,60,?)", code, code, token + " " + title, level, status);
  }

  private long module(long course, int order) {
    return db.insert("INSERT INTO course_units(course_id,code,title_en,title_vi,description_en,"
            + "description_vi,sort_order,status) VALUES(?,?,'Stage','Giai đoạn','','',?,'PUBLISHED')",
        course, "M-" + UUID.randomUUID(), order);
  }

  private long lesson(long course, long module, int order) {
    return db.insert("INSERT INTO lessons(course_id,unit_id,code,title,description,lesson_order,"
            + "unit_sort_order,content,estimated_duration,published)"
            + " VALUES(?,?,?,'Lesson','Description',?,?,'{}',10,true)",
        course, module, "L-" + UUID.randomUUID(), order, order);
  }

  private void complete(long user, long course, long lesson) {
    long enrollment = db.count("SELECT id FROM enrollments WHERE user_id=? AND course_id=?", user, course);
    db.insert("INSERT INTO lesson_progress(enrollment_id,lesson_id,status,started_at,completed_at,"
        + "progress_percent) VALUES(?,?,'COMPLETED',CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,100)",
        enrollment, lesson);
  }
}
