/**
 * Nghiệp vụ duyệt khóa học: quyền xem/sửa, gửi duyệt, duyệt, yêu cầu sửa, kiểm tra đủ điều kiện.
 */
package com.sep490.backend.modules.learning.authoring.service;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;



import com.sep490.backend.common.security.LearnerPrincipal;
import com.sep490.backend.common.exception.ContentException;
import com.sep490.backend.common.notification.NotificationEventCode;
import com.sep490.backend.common.notification.NotificationMessage;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.common.notification.NotificationType;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Ownership and approval workflow for courses authored by content creators. */
@Service
@RequiredArgsConstructor
public class CourseReviewService {
  private final ContentStore db;
  private final CourseContentService courses;
  private final NotificationPort notifications;

  /** Có phải admin không. */
  public boolean isAdmin(LearnerPrincipal actor) {
    return actor != null && "ADMIN".equals(actor.role());
  }

  /** Kiểm tra quyền xem. */
  public void assertCanView(long courseId, LearnerPrincipal actor) {
    Map<String,Object> course=db.one("SELECT created_by,status FROM courses WHERE id=?",courseId);
    if ("PUBLISHED".equals(course.get("status"))) return;
    if(!isAdmin(actor) && (actor==null || course.get("createdBy")==null
        || ContentStore.id(course,"createdBy")!=actor.id()))
      throw ContentException.forbidden("COURSE_NOT_OWNED","You can only view courses assigned to you.");
  }

  /** Kiểm tra quyền sửa. */
  public void assertCanEdit(long courseId, LearnerPrincipal actor) {
    Map<String,Object> course=db.one("SELECT c.created_by,c.submitted_by,c.status,u.role AS author_role FROM courses c LEFT JOIN users u ON u.id=c.created_by WHERE c.id=?",courseId);
    if(isAdmin(actor)) {
      if(isCreatorCourse(course))
        throw ContentException.forbidden("COURSE_REVIEW_ONLY","Review content creator courses without editing their content.");
      return;
    }
    if(actor==null || course.get("createdBy")==null || ContentStore.id(course,"createdBy")!=actor.id())
      throw ContentException.forbidden("COURSE_NOT_OWNED","You can only edit courses created by you.");
    String status=course.get("status").toString();
    if(!status.equals("DRAFT")&&!status.equals("REJECTED"))
      throw ContentException.conflict("COURSE_NOT_EDITABLE","Only draft or rejected courses can be edited.");
  }

  /** Kiểm tra được đổi trạng thái không. */
  public void assertCanChangeStatus(long courseId, String status) {
    Map<String,Object> course=db.one("SELECT c.submitted_by,u.role AS author_role FROM courses c LEFT JOIN users u ON u.id=c.created_by WHERE c.id=?",courseId);
    if(isCreatorCourse(course) && ("REVIEW".equals(status) || "PUBLISHED".equals(status)))
      throw ContentException.conflict("COURSE_REVIEW_REQUIRED","Content manager courses must use the submit and review workflow.");
  }

  private boolean isCreatorCourse(Map<String,Object> course) {
    return course.get("submittedBy") != null || "CONTENT_CREATOR".equals(course.get("authorRole"));
  }

  /** Tìm khóa học chứa chương / bài / hoạt động. */
  public long courseForModule(long moduleId) {
    return ContentStore.id(db.one("SELECT course_id FROM course_units WHERE id=?",moduleId),"courseId");
  }

  public long courseForLesson(long lessonId) {
    return ContentStore.id(db.one("SELECT course_id FROM lessons WHERE id=?",lessonId),"courseId");
  }

  public long courseForActivity(long activityId) {
    return ContentStore.id(db.one("SELECT l.course_id FROM lesson_activities a JOIN lessons l ON l.id=a.lesson_id WHERE a.id=?",activityId),"courseId");
  }

  /** Gửi duyệt. */
  @Transactional
  public void submit(long courseId, LearnerPrincipal actor) {
    courses.lock(courseId);
    assertCanEdit(courseId,actor);
    if(isAdmin(actor)) throw ContentException.forbidden("CONTENT_CREATOR_REQUIRED","Only a content creator account can submit a course for review.");
    var issues = readiness(courseId);
    if (!issues.isEmpty()) throw ContentException.invalid(String.join(" ", issues));
    var drafts = db.rows("SELECT id FROM lessons WHERE course_id=? AND published=false"
        + " AND COALESCE(publication_status,'DRAFT')='DRAFT' ORDER BY id", courseId);
    for (var draft : drafts) {
      courses.lessonStatus(ContentStore.id(draft,"id"), "PUBLISHED");
    }
    db.update("UPDATE courses SET status='REVIEW',submitted_by=?,submitted_at=CURRENT_TIMESTAMP,"
        +" reviewed_by=NULL,reviewed_at=NULL,review_note=NULL,updated_at=CURRENT_TIMESTAMP WHERE id=?",
        actor.id(),courseId);
    var course = db.one("SELECT title FROM courses WHERE id=?", courseId);
    notifications.sendToRole("ADMIN", NotificationMessage.mandatory(
        "Khóa học mới đang chờ duyệt",
        "Khóa học \"" + course.get("title") + "\" vừa được gửi để phê duyệt.",
        NotificationType.CONTENT_REVIEW,
        "/admin/courses/" + courseId).withEnglish(
        "New course awaiting review",
        "The course \"" + course.get("title") + "\" was submitted for approval.")
        .withEvent(NotificationEventCode.CONTENT_REVIEW_SUBMITTED));
  }

  /** Duyệt. */
  @Transactional
  public void review(long courseId, String decision, String note, LearnerPrincipal actor) {
    if(!isAdmin(actor)) throw ContentException.forbidden("ADMIN_REQUIRED","Only an administrator can review courses.");
    var course=db.one("SELECT status,title,COALESCE(submitted_by,created_by) AS recipient_id"
        + " FROM courses WHERE id=? FOR UPDATE",courseId);
    if(!"REVIEW".equals(course.get("status")))
      throw ContentException.conflict("COURSE_NOT_IN_REVIEW","Only courses waiting for review can be approved or rejected.");
    if("APPROVE".equals(decision)) {
      var issues = readiness(courseId);
      if (!issues.isEmpty()) throw ContentException.invalid(String.join(" ", issues));
      courses.status(courseId,"PUBLISHED");
    } else if("REJECT".equals(decision)) {
      if(note==null||note.isBlank()) throw ContentException.invalid("A rejection reason is required.");
      db.update("UPDATE courses SET status='REJECTED',updated_at=CURRENT_TIMESTAMP WHERE id=?",courseId);
    } else throw ContentException.invalid("Decision must be APPROVE or REJECT.");
    db.update("UPDATE courses SET reviewed_by=?,reviewed_at=CURRENT_TIMESTAMP,review_note=?,updated_at=CURRENT_TIMESTAMP WHERE id=?",
        actor.id(),note==null?null:note.trim(),courseId);
    if (course.get("recipientId") != null) {
      boolean approved = "APPROVE".equals(decision);
      String detail = approved
          ? "Khóa học \"" + course.get("title") + "\" đã được phê duyệt và xuất bản."
          : "Khóa học \"" + course.get("title") + "\" cần chỉnh sửa."
              + (note == null || note.isBlank() ? "" : " Phản hồi: " + note.trim());
      String detailEn = approved
          ? "The course \"" + course.get("title") + "\" was approved and published."
          : "The course \"" + course.get("title") + "\" needs changes."
              + (note == null || note.isBlank() ? "" : " Feedback: " + note.trim());
      notifications.send(ContentStore.id(course,"recipientId"), NotificationMessage.mandatory(
          approved ? "Khóa học đã được phê duyệt" : "Khóa học cần chỉnh sửa",
          detail,
          NotificationType.CONTENT_REVIEW,
          "/content/courses/" + courseId).withEnglish(
          approved ? "Course approved" : "Course needs changes",
          detailEn)
          .withEvent(NotificationEventCode.CONTENT_REVIEW_DECISION));
    }
  }

  /** Yêu cầu sửa. */
  @Transactional
  public void requestEdit(long courseId, String reason, LearnerPrincipal actor) {
    if (isAdmin(actor))
      throw ContentException.forbidden("CONTENT_CREATOR_REQUIRED", "Only a content creator account can request course editing.");
    var course = db.one("SELECT id,title,status,created_by FROM courses WHERE id=? FOR UPDATE", courseId);
    if (actor == null || course.get("createdBy") == null
        || ContentStore.id(course, "createdBy") != actor.id())
      throw ContentException.forbidden("COURSE_NOT_OWNED", "You can only request editing for courses created by you.");
    if (!"PUBLISHED".equals(course.get("status")))
      throw ContentException.conflict("COURSE_NOT_PUBLISHED", "Only published courses require an edit request.");
    if (db.count("SELECT count(*) FROM course_edit_requests WHERE course_id=? AND status='PENDING'", courseId) > 0)
      throw ContentException.conflict("EDIT_REQUEST_PENDING", "An edit request is already waiting for review.");
    db.insert("INSERT INTO course_edit_requests(course_id,requested_by,reason) VALUES(?,?,?)",
        courseId, actor.id(), reason.trim());
    notifications.sendToRole("ADMIN", NotificationMessage.mandatory(
        "Yêu cầu chỉnh sửa khóa học đã xuất bản",
        "Content Creator yêu cầu mở chỉnh sửa khóa học \"" + course.get("title") + "\". Lý do: " + reason.trim(),
        NotificationType.CONTENT_REVIEW,
        "/admin/courses/" + courseId + "?step=publish").withEnglish(
        "Edit request for a published course",
        "A Content Creator asked to edit the course \"" + course.get("title") + "\". Reason: " + reason.trim())
        .withEvent(NotificationEventCode.CONTENT_REVIEW_EDIT_REQUEST));
  }

  /** Duyệt yêu cầu sửa. */
  @Transactional
  public void reviewEditRequest(long courseId, String decision, String note, LearnerPrincipal actor) {
    if (!isAdmin(actor))
      throw ContentException.forbidden("ADMIN_REQUIRED", "Only an administrator can review course edit requests.");
    var course = db.one("SELECT id,title,status FROM courses WHERE id=? FOR UPDATE", courseId);
    var request = db.one("SELECT id,requested_by,reason FROM course_edit_requests"
        + " WHERE course_id=? AND status='PENDING' ORDER BY id DESC LIMIT 1 FOR UPDATE", courseId);
    if (!"PUBLISHED".equals(course.get("status")))
      throw ContentException.conflict("COURSE_NOT_PUBLISHED", "The course is no longer published.");
    if ("REJECT".equals(decision) && (note == null || note.isBlank()))
      throw ContentException.invalid("A rejection reason is required.");
    if (!"APPROVE".equals(decision) && !"REJECT".equals(decision))
      throw ContentException.invalid("Decision must be APPROVE or REJECT.");

    boolean approved = "APPROVE".equals(decision);
    db.update("UPDATE course_edit_requests SET status=?,reviewed_by=?,review_note=?,"
            + " reviewed_at=CURRENT_TIMESTAMP WHERE id=?",
        approved ? "APPROVED" : "REJECTED", actor.id(), note == null ? null : note.trim(),
        ContentStore.id(request, "id"));
    if (approved) courses.status(courseId, "DRAFT");

    String detail = approved
        ? "Yêu cầu chỉnh sửa khóa học \"" + course.get("title") + "\" đã được duyệt. Bạn có thể bắt đầu chỉnh sửa và gửi kiểm duyệt lại khi hoàn tất."
        : "Yêu cầu chỉnh sửa khóa học \"" + course.get("title") + "\" đã bị từ chối. Phản hồi: " + note.trim();
    String detailEn = approved
        ? "Your edit request for the course \"" + course.get("title") + "\" was approved. You can start editing and resubmit it for review when you are done."
        : "Your edit request for the course \"" + course.get("title") + "\" was rejected. Feedback: " + note.trim();
    notifications.send(ContentStore.id(request, "requestedBy"), NotificationMessage.mandatory(
        approved ? "Đã mở quyền chỉnh sửa khóa học" : "Yêu cầu chỉnh sửa bị từ chối",
        detail,
        NotificationType.CONTENT_REVIEW,
        "/content/courses/" + courseId).withEnglish(
        approved ? "Course editing unlocked" : "Edit request rejected",
        detailEn)
        .withEvent(NotificationEventCode.CONTENT_REVIEW_EDIT_DECISION));
  }

  /** Danh sách thiếu sót trước khi gửi duyệt. */
  public List<String> readiness(long courseId) {
    Object status = db.one("SELECT status FROM courses WHERE id=?", courseId).get("status");
    boolean editable = "DRAFT".equals(status) || "REJECTED".equals(status);
    List<String> issues = new ArrayList<>();
    if (db.count("SELECT count(*) FROM course_units WHERE course_id=?", courseId) == 0)
      issues.add("Add at least one module.");
    if (db.count("SELECT count(*) FROM lessons WHERE course_id=?", courseId) == 0)
      issues.add("Add at least one lesson.");
    if (db.count("SELECT count(*) FROM course_units m WHERE m.course_id=? AND NOT EXISTS"
        + " (SELECT 1 FROM lessons l WHERE l.unit_id=m.id)", courseId) > 0)
      issues.add("Every module needs a lesson.");
    String unpublishedLessons = "SELECT count(*) FROM lessons WHERE course_id=? AND published=false";
    if (editable) {
      if (db.count(unpublishedLessons + " AND COALESCE(publication_status,'DRAFT')<>'DRAFT'", courseId) > 0)
        issues.add("Restore archived lessons to draft before submitting.");
    } else if (db.count(unpublishedLessons, courseId) > 0) {
      issues.add("Publish every lesson before approving.");
    }
    if (db.count("SELECT count(*) FROM lessons l WHERE l.course_id=? AND NOT EXISTS"
        + " (SELECT 1 FROM lesson_activities a WHERE a.lesson_id=l.id AND a.status='PUBLISHED'"
        + " AND a.is_required=true AND a.activity_type<>'QUIZ')", courseId) > 0)
      issues.add("Every lesson needs a published required learning activity.");
    if (db.count("SELECT count(*) FROM lessons l WHERE l.course_id=? AND NOT EXISTS"
        + " (SELECT 1 FROM lesson_activities a JOIN quizzes q ON q.id=a.quiz_id"
        + " WHERE a.lesson_id=l.id AND a.activity_type='QUIZ' AND a.status='PUBLISHED'"
        + " AND q.status='PUBLISHED' AND q.lesson_id=l.id"
        + " AND EXISTS (SELECT 1 FROM quiz_questions qq WHERE qq.quiz_id=q.id)"
        + " AND NOT EXISTS (SELECT 1 FROM quiz_questions qq JOIN questions x"
        + " ON x.id=qq.question_id WHERE qq.quiz_id=q.id AND x.status<>'PUBLISHED'))", courseId) > 0)
      issues.add("Every lesson needs a published quiz activity.");
    if (db.count("SELECT count(*) FROM lessons l JOIN lesson_activities a ON a.lesson_id=l.id"
        + " LEFT JOIN quizzes q ON q.id=a.quiz_id WHERE l.course_id=? AND a.status='PUBLISHED'"
        + " AND a.activity_type='QUIZ' AND (q.id IS NULL OR q.status<>'PUBLISHED')", courseId) > 0)
      issues.add("Publish all quizzes linked to published activities.");
    if (db.count("SELECT count(*) FROM courses c LEFT JOIN quizzes q"
        + " ON q.id=c.final_assessment_quiz_id WHERE c.id=? AND"
        + " (q.id IS NULL OR q.status<>'PUBLISHED' OR q.quiz_type<>'COURSE'"
        + " OR q.course_id<>c.id OR NOT EXISTS (SELECT 1 FROM quiz_questions qq"
        + " WHERE qq.quiz_id=q.id) OR EXISTS (SELECT 1 FROM quiz_questions qq JOIN questions x"
        + " ON x.id=qq.question_id WHERE qq.quiz_id=q.id AND x.status<>'PUBLISHED')"
        + " OR NOT EXISTS (SELECT 1 FROM lesson_activities a JOIN lessons l ON l.id=a.lesson_id"
        + " WHERE a.quiz_id=q.id AND a.activity_type='QUIZ' AND a.status='PUBLISHED'"
        + " AND l.course_id=c.id AND ((l.published=true AND l.publication_status='PUBLISHED')"
        // submit() publishes draft lessons after this check.
        + (editable ? " OR (l.published=false AND COALESCE(l.publication_status,'DRAFT')='DRAFT')" : "")
        + ")"
        + " AND (q.lesson_id IS NULL OR q.lesson_id=l.id)))", courseId) > 0)
      issues.add("Set a published final course quiz and attach it to a lesson.");
    return issues;
  }
}
