package com.sep490.backend.modules.learning.authoring.service;
import com.sep490.backend.modules.learning.authoring.dto.ContentRequests;
import com.sep490.backend.modules.learning.path.service.LearningPathService;
import com.sep490.backend.modules.learning.shared.util.ContentList;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import com.sep490.backend.modules.learning.shared.dto.PageResponse;



import static com.sep490.backend.modules.learning.shared.util.ContentRules.*;
import static com.sep490.backend.modules.learning.shared.repository.ContentStore.*;

import com.sep490.backend.common.exception.ContentException;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Nghiệp vụ nội dung khóa học: khóa học, chương, bài học (đọc và soạn).
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CourseContentService {
  private final ContentStore db;

  /** Danh sách khóa học. */
  public PageResponse<Map<String, Object>> list(Map<String, String> p, boolean admin) {
    return listForEditor(p, null, admin);
  }

  /** Danh sách cho người soạn. */
  public PageResponse<Map<String, Object>> listForEditor(
      Map<String, String> p, Long author, boolean admin) {
    boolean includeDraftContent = admin || author != null;
    return ContentList.query(
        db,
        "SELECT c.*, c.estimated_duration AS estimated_minutes, (SELECT count(*) FROM course_units"
            + " m WHERE m.course_id=c.id"
            + (includeDraftContent ? "" : " AND m.status='PUBLISHED'")
            + ") AS module_count, (SELECT count(*) FROM lessons l WHERE l.course_id=c.id"
            + (includeDraftContent ? "" : " AND l.published=true")
            + ") AS lesson_count,"
            + " (SELECT er.status FROM course_edit_requests er WHERE er.course_id=c.id ORDER BY er.id DESC LIMIT 1) AS edit_request_status,"
            + " (SELECT er.requested_at FROM course_edit_requests er WHERE er.course_id=c.id ORDER BY er.id DESC LIMIT 1) AS edit_requested_at",
        "FROM courses c",
        admin ? "1=1" : author == null ? "c.status='PUBLISHED'" : "((c.created_by=" + author + " AND c.status<>'ARCHIVED') OR c.status='PUBLISHED')",
        "c.title,c.title_vi,c.description,c.description_vi",
        Map.of("level", "c.level", "status", "c.status", "editRequestStatus",
            "(SELECT er.status FROM course_edit_requests er WHERE er.course_id=c.id ORDER BY er.id DESC LIMIT 1)"),
        Map.of("id", "c.id", "title", "c.title", "updatedAt", "c.updated_at"),
        p);
  }

  /** Chi tiết khóa học (kèm tiến độ người học). */
  public Map<String, Object> detail(long courseId, Long user, boolean admin) {
    var c =
        db.one(
            "SELECT *, estimated_duration AS estimated_minutes FROM courses WHERE id=?", courseId);
    if (!admin && !"PUBLISHED".equals(c.get("status"))) {
      if (!"ARCHIVED".equals(c.get("status"))
          || user == null
          || db.count(
                  "SELECT count(*) FROM enrollments WHERE course_id=? AND user_id=? AND status NOT"
                      + " IN ('CANCELLED','DROPPED')",
                  courseId,
                  user)
              == 0) throw ContentException.missing("COURSE_NOT_PUBLISHED");
    }
    var modules =
        db.rows(
            "SELECT id,course_id,title_en AS title,title_vi,description_en AS description,description_vi,sort_order AS"
                + " order_index,status,updated_at FROM course_units WHERE course_id=?"
                + (admin ? "" : " AND status='PUBLISHED'")
                + " ORDER BY sort_order,id",
            courseId);
    for (var m : modules) m.put("lessons", lessonRows(courseId, id(m, "id"), user, admin));
    // Imported/legacy ungrouped lessons remain visible without duplicating them into a new table.
    var ungrouped = lessonRows(courseId, null, user, admin);
    if (!ungrouped.isEmpty()) {
      var m = new LinkedHashMap<String, Object>();
      m.put("id", 0);
      m.put("title", "Lessons");
      m.put("titleEn", "Lessons");
      m.put("titleVi", "Bài học");
      m.put("lessons", ungrouped);
      modules.add(m);
    }
    c.put("modules", modules);
    c.put(
        "totalLessons",
        db.count("SELECT count(*) FROM lessons WHERE course_id=? AND published=true", courseId));
    c.put("moduleCount", modules.size());
    var editRequests = db.rows(
        "SELECT er.id,er.status,er.reason,er.requested_at,er.review_note,er.reviewed_at,"
            + " requester.email AS requested_by_email,reviewer.email AS reviewed_by_email"
            + " FROM course_edit_requests er JOIN users requester ON requester.id=er.requested_by"
            + " LEFT JOIN users reviewer ON reviewer.id=er.reviewed_by"
            + " WHERE er.course_id=? ORDER BY er.id DESC LIMIT 1",
        courseId);
    if (!editRequests.isEmpty()) {
      var editRequest = editRequests.getFirst();
      c.put("editRequestId", editRequest.get("id"));
      c.put("editRequestStatus", editRequest.get("status"));
      c.put("editRequestReason", editRequest.get("reason"));
      c.put("editRequestedAt", editRequest.get("requestedAt"));
      c.put("editRequestReviewNote", editRequest.get("reviewNote"));
      c.put("editRequestReviewedAt", editRequest.get("reviewedAt"));
      c.put("editRequestedByEmail", editRequest.get("requestedByEmail"));
      c.put("editRequestReviewedByEmail", editRequest.get("reviewedByEmail"));
    }
    if (user != null) {
      var es =
          db.rows(
              "SELECT * FROM enrollments WHERE user_id=? AND course_id=? AND status NOT IN"
                  + " ('CANCELLED','DROPPED')",
              user,
              courseId);
      c.put("enrollment", es.isEmpty() ? null : es.getFirst());
      if (!admin) {
        var blockerId = blockingPathCourse(user, courseId);
        c.put("pathLocked", blockerId.isPresent());
        if (blockerId.isPresent()) {
          var blockerRows = db.rows("SELECT id, title, title_vi FROM courses WHERE id=?", blockerId.get());
          if (!blockerRows.isEmpty()) {
            var blocker = blockerRows.getFirst();
            c.put("unlockAfterCourseId", blocker.get("id"));
            c.put("unlockAfterTitle", blocker.get("title"));
            c.put("unlockAfterTitleVi", blocker.get("titleVi"));
          }
        }
      }
    }
    return c;
  }

  private List<Map<String, Object>> lessonRows(long c, Long module, Long user, boolean admin) {
    List<Object> args = new ArrayList<>();
    args.add(c);
    if (module != null) args.add(module);
    var rows =
        db.rows(
            "SELECT id,course_id,unit_id AS"
                + " module_id,code,slug,title,title_vi,description,description_vi,lesson_type,estimated_duration AS"
                + " estimated_minutes,unit_sort_order AS order_index,publication_status AS"
                + " status,published FROM lessons WHERE course_id=? AND unit_id "
                + (module == null ? "IS NULL" : "=?")
                + (admin ? "" : " AND published=true")
                + " ORDER BY unit_sort_order,lesson_order,id",
            args.toArray());
    for (var l : rows) {
      long lid = id(l, "id");
      l.put("isLocked", !admin && locked(user, lid));
      var states =
          user == null
              ? List.<Map<String, Object>>of()
              : db.rows(
                  "SELECT p.status,p.progress_percent FROM lesson_progress p JOIN enrollments e ON"
                      + " e.id=p.enrollment_id WHERE e.user_id=? AND p.lesson_id=?",
                  user,
                  lid);
      l.put("learningStatus", states.isEmpty() ? "NOT_STARTED" : states.getFirst().get("status"));
    }
    return rows;
  }

  /** Bài học có đang bị khóa với người học không. */
  public boolean locked(Long user, long lesson) {
    if (user == null) return true;

    var targets =
        db.rows(
            "SELECT course_id,lesson_order FROM lessons WHERE id=? AND published=true", lesson);
    if (targets.isEmpty()) return true;

    var target = targets.getFirst();
    long course = id(target, "courseId");
    int lessonOrder = ((Number) target.get("lessonOrder")).intValue();

    // Courses on the learner's path are learned one by one.
    if (blockingPathCourse(user, course).isPresent()) return true;

    return db.count(
            "SELECT count(*) FROM lessons previous WHERE previous.course_id=?"
                + " AND previous.published=true AND previous.lesson_order<?"
                + " AND NOT EXISTS(SELECT 1 FROM lesson_progress progress"
                + " JOIN enrollments enrollment ON enrollment.id=progress.enrollment_id"
                + " WHERE enrollment.user_id=? AND enrollment.course_id=?"
                + " AND enrollment.status NOT IN ('CANCELLED','DROPPED')"
                + " AND progress.lesson_id=previous.id AND progress.status='COMPLETED')",
            course,
            lessonOrder,
            user,
            course)
        > 0;
  }

  /**
   * Courses on a learner's learning path are learned in order: a course opens once every earlier
   * course on the path is completed. Returns the first earlier course that is not completed yet,
   * or empty when the course is open (or not on the path at all).
   */
  public Optional<Long> blockingPathCourse(Long user, long course) {
    if (user == null) return Optional.empty();
    var pathCourses = db.rows(
        "SELECT c.id, c.code, c.slug, c.title, c.title_vi, c.level, p.position"
            + " FROM learning_path_courses p JOIN courses c ON c.id=p.course_id"
            + " WHERE p.user_id=? AND c.status='PUBLISHED' ORDER BY p.position",
        user);
    if (pathCourses.isEmpty()) return Optional.empty();
    var orderedPath = LearningPathService.sortCoursesInCurriculumOrder(pathCourses);
    int targetIndex = -1;
    for (int i = 0; i < orderedPath.size(); i++) {
      if (id(orderedPath.get(i), "id") == course) {
        targetIndex = i;
        break;
      }
    }
    if (targetIndex <= 0) return Optional.empty();
    for (int i = 0; i < targetIndex; i++) {
      long earlierCourse = id(orderedPath.get(i), "id");
      if (!pathCourseCompleted(user, earlierCourse)) return Optional.of(earlierCourse);
    }
    return Optional.empty();
  }

  /** Same lesson's course check as {@link #blockingPathCourse}, starting from a lesson. */
  public Optional<Long> blockingPathCourseForLesson(Long user, long lesson) {
    var rows = db.rows("SELECT course_id FROM lessons WHERE id=?", lesson);
    return rows.isEmpty() ? Optional.empty() : blockingPathCourse(user, id(rows.getFirst(), "courseId"));
  }

  /**
   * Completed for the path: every published lesson done and the final assessment passed (when the
   * course has one). A course without published lessons never blocks the next one.
   */
  boolean pathCourseCompleted(long user, long course) {
    long total = db.count("SELECT count(*) FROM lessons WHERE course_id=? AND published=true", course);
    if (total == 0) return true;
    long done = db.count("SELECT count(DISTINCT p.lesson_id) FROM lesson_progress p"
        + " JOIN lessons l ON l.id=p.lesson_id JOIN enrollments e ON e.id=p.enrollment_id"
        + " WHERE e.user_id=? AND e.course_id=? AND e.status NOT IN ('CANCELLED','DROPPED')"
        + " AND p.status='COMPLETED' AND l.published=true", user, course);
    if (done < total) return false;
    var quiz = db.rows("SELECT q.id FROM courses c"
        + " JOIN quizzes q ON (q.id=c.final_assessment_quiz_id OR (q.course_id=c.id AND q.quiz_type='COURSE'))"
        + " WHERE c.id=? AND q.status='PUBLISHED'"
        + " ORDER BY CASE WHEN q.id=c.final_assessment_quiz_id THEN 0 ELSE 1 END, q.id LIMIT 1", course);
    return quiz.isEmpty() || db.count("SELECT count(*) FROM quiz_attempts WHERE user_id=? AND quiz_id=?"
        + " AND status='SUBMITTED' AND passed=true", user, id(quiz.getFirst(), "id")) > 0;
  }

  /** Tạo khóa học. */
  @Transactional
  public long create(ContentRequests.Course r, long author) {
    validate(r);
    long course = db.insert(
        "INSERT INTO"
            + " courses(code,slug,title,description,level,thumbnail_url,estimated_duration,learning_outcomes,is_free,is_required,status,created_by)"
            + " VALUES(?,?,?,?,?,?,?,?,?,?,'DRAFT',?)",
        r.code(),
        r.slug(),
        r.title(),
        r.description(),
        r.level(),
        r.thumbnailUrl(),
        r.estimatedMinutes(),
        r.learningOutcomes(),
        r.isFree(),
        r.isRequired(),
        author);
    bilingualCourse(course, r);
    return course;
  }

  /** Sửa khóa học. */
  @Transactional
  public void edit(long id, ContentRequests.Course r) {
    lock(id);
    validate(r);
    db.update(
        "UPDATE courses SET"
            + " code=?,slug=?,title=?,description=?,level=?,thumbnail_url=?,estimated_duration=?,learning_outcomes=?,is_free=?,is_required=?,updated_at=CURRENT_TIMESTAMP"
            + " WHERE id=?",
        r.code(),
        r.slug(),
        r.title(),
        r.description(),
        r.level(),
        r.thumbnailUrl(),
        r.estimatedMinutes(),
        r.learningOutcomes(),
        r.isFree(),
        r.isRequired(),
        id);
    bilingualCourse(id, r);
  }

  private void bilingualCourse(long id, ContentRequests.Course r) {
    db.update("UPDATE courses SET title_vi=COALESCE(?,title_vi),description_vi=COALESCE(?,description_vi) WHERE id=?", r.titleVi(),r.descriptionVi(),id);
  }

  private void validate(ContentRequests.Course r) {
    member(r.level(), LEVELS);
    url(r.thumbnailUrl());
  }

  /** Khóa dòng khóa học (tránh sửa đồng thời). */
  public void lock(long id) {
    db.one("SELECT id FROM courses WHERE id=? FOR UPDATE", id);
  }

  /** Đổi trạng thái. */
  @Transactional
  public void status(long id, String status) {
    lock(id);
    member(status, STATUSES);
    if (status.equals("PUBLISHED")
        && db.count("SELECT count(*) FROM lessons WHERE course_id=? AND published=true", id) == 0)
      throw ContentException.invalid("Publish at least one lesson before the course.");
    db.update("UPDATE courses SET status=?,updated_at=CURRENT_TIMESTAMP WHERE id=?", status, id);
  }

  /** Gắn bài kiểm tra cuối khóa. */
  @Transactional
  public void setFinalAssessment(long courseId, long quizId) {
    lock(courseId);
    var quiz = db.one("SELECT course_id,quiz_type FROM quizzes WHERE id=?", quizId);
    if (quiz.get("courseId") == null || id(quiz, "courseId") != courseId
        || !"COURSE".equals(quiz.get("quizType")))
      throw ContentException.invalid("Final assessment must be a course quiz from this course.");
    db.update("UPDATE courses SET final_assessment_quiz_id=?,updated_at=CURRENT_TIMESTAMP WHERE id=?", quizId, courseId);
  }

  /** --- Chương --- */
  @Transactional
  public long addModule(long course, ContentRequests.Module r) {
    lock(course);
    long order =
        db.count(
            "SELECT COALESCE(MAX(sort_order),0)+1 FROM course_units WHERE course_id=?", course);
    return db.insert(
        "INSERT INTO"
            + " course_units(course_id,code,title_en,title_vi,description_en,description_vi,sort_order,status)"
            + " VALUES(?,?,?,?,?,?,?,'PUBLISHED')",
        course,
        "MOD-" + UUID.randomUUID(),
        r.title(),
        Objects.toString(r.titleVi(), ""),
        Objects.toString(r.description(), ""),
        Objects.toString(r.descriptionVi(), ""),
        order);
  }

  @Transactional
  public void editModule(long module, ContentRequests.Module r) {
    var m = db.one("SELECT * FROM course_units WHERE id=?", module);
    lock(id(m, "courseId"));
    db.update(
        "UPDATE course_units SET"
            + " title_en=?,title_vi=COALESCE(?,title_vi),description_en=?,description_vi=COALESCE(?,description_vi),updated_at=CURRENT_TIMESTAMP WHERE id=?",
        r.title(),
        r.titleVi(),
        Objects.toString(r.description(), ""),
        r.descriptionVi(),
        module);
  }

  @Transactional
  public void deleteModule(long module) {
    var m = db.one("SELECT * FROM course_units WHERE id=?", module);
    lock(id(m, "courseId"));
    if (db.count("SELECT count(*) FROM lessons WHERE unit_id=?", module) > 0)
      throw ContentException.invalid(
          "Only empty modules can be deleted. Archive lessons to retain history.");
    db.update("DELETE FROM course_units WHERE id=?", module);
  }

  @Transactional
  public void reorderModules(long course, List<Long> ids) {
    lock(course);
    exactOrder(
        ids,
        db.rows("SELECT id FROM course_units WHERE course_id=?", course).stream()
            .map(r -> id(r, "id"))
            .toList());
    for (int i = 0; i < ids.size(); i++)
      db.update(
          "UPDATE course_units SET sort_order=?,updated_at=CURRENT_TIMESTAMP WHERE id=?",
          i + 1,
          ids.get(i));
  }

  /** --- Bài học --- */
  public PageResponse<Map<String, Object>> lessons(Map<String, String> p) {
    return lessonsForEditor(p, null, true);
  }

  public PageResponse<Map<String, Object>> lessonsForEditor(
      Map<String, String> p, Long author, boolean admin) {
    return ContentList.query(
        db,
        "SELECT l.*,l.unit_id AS module_id,l.estimated_duration AS estimated_minutes,c.title AS"
            + " course_title,m.title_en AS module_title,(SELECT count(*) FROM lesson_activities a"
            + " WHERE a.lesson_id=l.id) AS activity_count",
        "FROM lessons l JOIN courses c ON c.id=l.course_id LEFT JOIN course_units m ON"
            + " m.id=l.unit_id",
        admin || author == null ? "1=1" : "c.created_by=" + author,
        "l.title,l.description",
        Map.of(
            "courseId",
            "l.course_id",
            "moduleId",
            "l.unit_id",
            "lessonType",
            "l.lesson_type",
            "status",
            "l.publication_status"),
        Map.of("id", "l.id", "title", "l.title", "updatedAt", "l.updated_at"),
        p);
  }

  @Transactional
  public long addLesson(long module, ContentRequests.Lesson r) {
    var m = db.one("SELECT * FROM course_units WHERE id=?", module);
    long course = id(m, "courseId");
    lock(course);
    member(r.lessonType(), LESSON_TYPES);
    long order =
        db.count("SELECT COALESCE(MAX(lesson_order),0)+1 FROM lessons WHERE course_id=?", course);
    long unitOrder =
        db.count("SELECT COALESCE(MAX(unit_sort_order),0)+1 FROM lessons WHERE unit_id=?", module);
    long lesson =
        db.insert(
            "INSERT INTO"
                + " lessons(course_id,unit_id,unit_sort_order,code,slug,title,description,lesson_type,estimated_duration,lesson_order,content,published,publication_status)"
                + " VALUES(?,?,?,?,?,?,?,?,?,?,'',false,'DRAFT')",
            course,
            module,
            unitOrder,
            r.code(),
            r.slug(),
            r.title(),
            r.description(),
            r.lessonType(),
            r.estimatedMinutes(),
            order);
    db.update("UPDATE lessons SET learning_objective=?,title_vi=COALESCE(?,title_vi),description_vi=COALESCE(?,description_vi),learning_objective_vi=COALESCE(?,learning_objective_vi) WHERE id=?",
        r.learningObjective(),r.titleVi(),r.descriptionVi(),r.learningObjectiveVi(),lesson);
    prerequisites(lesson, course, r.prerequisiteIds());
    return lesson;
  }

  @Transactional
  public void editLesson(long lesson, ContentRequests.Lesson r) {
    var l = db.one("SELECT * FROM lessons WHERE id=?", lesson);
    long course = id(l, "courseId");
    lock(course);
    member(r.lessonType(), LESSON_TYPES);
    db.update(
        "UPDATE lessons SET"
            + " code=?,slug=?,title=?,description=?,lesson_type=?,estimated_duration=?,updated_at=CURRENT_TIMESTAMP"
            + " WHERE id=?",
        r.code(),
        r.slug(),
        r.title(),
        r.description(),
        r.lessonType(),
        r.estimatedMinutes(),
        lesson);
    db.update("UPDATE lessons SET learning_objective=?,title_vi=COALESCE(?,title_vi),description_vi=COALESCE(?,description_vi),learning_objective_vi=COALESCE(?,learning_objective_vi) WHERE id=?",
        r.learningObjective(),r.titleVi(),r.descriptionVi(),r.learningObjectiveVi(),lesson);
    prerequisites(lesson, course, r.prerequisiteIds());
  }

  private void prerequisites(long lesson, long course, List<Long> required) {
    var ids = required == null ? List.<Long>of() : required;
    if (new HashSet<>(ids).size() != ids.size() || ids.contains(lesson))
      throw ContentException.invalid("Invalid or duplicate prerequisite.");
    for (Long prerequisite : ids) {
      if (prerequisite == null
          || db.count(
                  "SELECT count(*) FROM lessons WHERE id=? AND course_id=?", prerequisite, course)
              != 1) throw ContentException.invalid("Prerequisites must belong to this course.");
      Set<Long> seen = new HashSet<>();
      Deque<Long> queue = new ArrayDeque<>();
      queue.add(prerequisite);
      while (!queue.isEmpty()) {
        long next = queue.remove();
        if (next == lesson) throw ContentException.invalid("Circular lesson prerequisite.");
        if (seen.add(next))
          for (var row :
              db.rows(
                  "SELECT prerequisite_lesson_id FROM lesson_prerequisites WHERE lesson_id=?",
                  next)) queue.add(id(row, "prerequisiteLessonId"));
      }
    }
    db.update("DELETE FROM lesson_prerequisites WHERE lesson_id=?", lesson);
    for (long p : ids) db.update("INSERT INTO lesson_prerequisites VALUES(?,?)", lesson, p);
  }

  @Transactional
  public void lessonStatus(long lesson, String status) {
    var l = db.one("SELECT * FROM lessons WHERE id=?", lesson);
    lock(id(l, "courseId"));
    member(status, Set.of("DRAFT", "PUBLISHED", "ARCHIVED"));
    if (status.equals("PUBLISHED")) {
      if (db.count(
              "SELECT count(*) FROM lesson_activities WHERE lesson_id=? AND status='PUBLISHED' AND"
                  + " is_required=true",
              lesson)
          == 0) throw ContentException.invalid("Publish at least one required activity first.");
      if (db.count(
              "SELECT count(*) FROM lesson_activities a LEFT JOIN quizzes q ON q.id=a.quiz_id WHERE"
                  + " a.lesson_id=? AND a.status='PUBLISHED' AND a.activity_type='QUIZ' AND (q.id"
                  + " IS NULL OR q.status<>'PUBLISHED')",
              lesson)
          > 0) throw ContentException.invalid("Publish attached quizzes first.");
    }
    db.update(
        "UPDATE lessons SET publication_status=?,published=?,updated_at=CURRENT_TIMESTAMP WHERE"
            + " id=?",
        status,
        status.equals("PUBLISHED"),
        lesson);
  }

  @Transactional
  public void reorderLessons(long module, List<Long> ids) {
    var m = db.one("SELECT * FROM course_units WHERE id=?", module);
    long course = id(m, "courseId");
    lock(course);
    exactOrder(
        ids,
        db.rows("SELECT id FROM lessons WHERE unit_id=?", module).stream()
            .map(r -> id(r, "id"))
            .toList());
    for (int i = 0; i < ids.size(); i++)
      db.update("UPDATE lessons SET unit_sort_order=? WHERE id=?", i + 1, ids.get(i));
    // Retain the legacy course-global order consumed by progress/import APIs.
    var all =
        db.rows(
            "SELECT l.id FROM lessons l LEFT JOIN course_units m ON l.unit_id=m.id WHERE"
                + " l.course_id=? ORDER BY m.sort_order,l.unit_sort_order,l.id",
            course);
    db.update("UPDATE lessons SET lesson_order=-lesson_order-1000000 WHERE course_id=?", course);
    for (int i = 0; i < all.size(); i++)
      db.update("UPDATE lessons SET lesson_order=? WHERE id=?", i + 1, id(all.get(i), "id"));
  }
}
