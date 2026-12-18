package com.sep490.backend.modules.learning.authoring.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sep490.backend.common.exception.ContentException;
import com.sep490.backend.common.notification.NotificationMessage;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.common.security.LearnerPrincipal;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * Kiểm thử duyệt và xin sửa khóa học của người tạo nội dung.
 * Loại kiểm thử: Unit Test với ContentStore và thông báo giả lập.
 * Bao gồm quyền sở hữu, phê duyệt/từ chối, đường dẫn thông báo và điều kiện xuất bản.
 */
class CourseReviewServiceTests {
  private ContentStore db;
  private CourseContentService courses;
  private NotificationPort notifications;
  private CourseReviewService service;

  private final LearnerPrincipal manager = actor(31L, "CONTENT_CREATOR");
  private final LearnerPrincipal otherManager = actor(32L, "CONTENT_CREATOR");
  private final LearnerPrincipal admin = actor(1L, "ADMIN");

  @BeforeEach
  void setUp() {
    db = mock(ContentStore.class);
    courses = mock(CourseContentService.class);
    notifications = mock(NotificationPort.class);
    service = new CourseReviewService(db, courses, notifications);
  }

  // Trường hợp: Chủ khóa PUBLISHED ID 9 xin sửa với lý do có khoảng trắng dư.
  // Mong đợi: Lưu lý do đã trim và gửi thông báo bắt buộc cho admin.
  @Test
  void ownerCanRequestEditingForPublishedCourseAndAdminIsNotified() {
    when(db.one(
            "SELECT id,title,status,created_by FROM courses WHERE id=? FOR UPDATE", 9L))
        .thenReturn(Map.of("id", 9L, "title", "Vietnamese A1", "status", "PUBLISHED", "createdBy", 31L));
    when(db.count(
            "SELECT count(*) FROM course_edit_requests WHERE course_id=? AND status='PENDING'", 9L))
        .thenReturn(0L);

    service.requestEdit(9L, "  Update lesson images  ", manager);

    verify(db).insert(
        "INSERT INTO course_edit_requests(course_id,requested_by,reason) VALUES(?,?,?)",
        9L,
        31L,
        "Update lesson images");
    var message = ArgumentCaptor.forClass(NotificationMessage.class);
    verify(notifications).sendToRole(eq("ADMIN"), message.capture());
    assertThat(message.getValue().message()).contains("Vietnamese A1", "Update lesson images");
    assertThat(message.getValue().mandatory()).isTrue();
  }

  // Trường hợp: Người khác xin sửa, chủ khóa xin sửa bản DRAFT hoặc gửi yêu cầu trùng.
  // Mong đợi: Báo COURSE_NOT_OWNED, COURSE_NOT_PUBLISHED, EDIT_REQUEST_PENDING tương ứng.
  @Test
  void editRequestRejectsNonOwnerNonPublishedAndDuplicateRequests() {
    when(db.one(
            "SELECT id,title,status,created_by FROM courses WHERE id=? FOR UPDATE", 9L))
        .thenReturn(Map.of("id", 9L, "title", "Course", "status", "PUBLISHED", "createdBy", 31L));
    assertCode(() -> service.requestEdit(9L, "Reason", otherManager), "COURSE_NOT_OWNED");

    when(db.one(
            "SELECT id,title,status,created_by FROM courses WHERE id=? FOR UPDATE", 10L))
        .thenReturn(Map.of("id", 10L, "title", "Course", "status", "DRAFT", "createdBy", 31L));
    assertCode(() -> service.requestEdit(10L, "Reason", manager), "COURSE_NOT_PUBLISHED");

    when(db.count(
            "SELECT count(*) FROM course_edit_requests WHERE course_id=? AND status='PENDING'", 9L))
        .thenReturn(1L);
    assertCode(() -> service.requestEdit(9L, "Reason", manager), "EDIT_REQUEST_PENDING");
  }

  // Trường hợp: Admin phê duyệt yêu cầu sửa ID 88 của khóa đã xuất bản.
  // Mong đợi: Ghi APPROVED và ghi chú đã trim, mở khóa về DRAFT,
  // gửi thông báo có link khu vực biên tập cho người yêu cầu.
  @Test
  void adminApprovalOpensPublishedCourseForEditingAndNotifiesRequester() {
    when(db.one("SELECT id,title,status FROM courses WHERE id=? FOR UPDATE", 9L))
        .thenReturn(Map.of("id", 9L, "title", "Vietnamese A1", "status", "PUBLISHED"));
    when(db.one(
            "SELECT id,requested_by,reason FROM course_edit_requests"
                + " WHERE course_id=? AND status='PENDING' ORDER BY id DESC LIMIT 1 FOR UPDATE",
            9L))
        .thenReturn(Map.of("id", 88L, "requestedBy", 31L, "reason", "Update"));

    service.reviewEditRequest(9L, "APPROVE", "  Approved  ", admin);

    verify(db).update(
        "UPDATE course_edit_requests SET status=?,reviewed_by=?,review_note=?,"
            + " reviewed_at=CURRENT_TIMESTAMP WHERE id=?",
        "APPROVED",
        1L,
        "Approved",
        88L);
    verify(courses).status(9L, "DRAFT");
    var message = ArgumentCaptor.forClass(NotificationMessage.class);
    verify(notifications).send(eq(31L), message.capture());
    assertThat(message.getValue().title()).contains("mở quyền chỉnh sửa");
    assertThat(message.getValue().linkUrl()).isEqualTo("/content/courses/9");
  }

  // Trường hợp: Admin từ chối bản chờ duyệt rồi chủ khóa xin sửa bản đã xuất bản.
  // Mong đợi: Thông báo cho tác giả trỏ /content/courses/9;
  // thông báo cho admin trỏ /admin/courses/9?step=publish.
  @Test
  void courseReviewAndEditRequestRouteAdminToAdminAndCreatorToContentWorkspace() {
    when(db.one("SELECT status,title,COALESCE(submitted_by,created_by) AS recipient_id FROM courses WHERE id=? FOR UPDATE", 9L))
        .thenReturn(Map.of("status", "REVIEW", "title", "Vietnamese A1", "recipientId", 31L));
    service.review(9L, "REJECT", "Needs clearer audio examples.", admin);

    var creatorMessage = ArgumentCaptor.forClass(NotificationMessage.class);
    verify(notifications).send(eq(31L), creatorMessage.capture());
    assertThat(creatorMessage.getValue().linkUrl()).isEqualTo("/content/courses/9");

    when(db.one("SELECT id,title,status,created_by FROM courses WHERE id=? FOR UPDATE", 9L))
        .thenReturn(Map.of("id", 9L, "title", "Vietnamese A1", "status", "PUBLISHED", "createdBy", 31L));
    when(db.count("SELECT count(*) FROM course_edit_requests WHERE course_id=? AND status='PENDING'", 9L))
        .thenReturn(0L);
    service.requestEdit(9L, "Update quiz", manager);

    var adminMessage = ArgumentCaptor.forClass(NotificationMessage.class);
    verify(notifications).sendToRole(eq("ADMIN"), adminMessage.capture());
    assertThat(adminMessage.getValue().linkUrl()).isEqualTo("/admin/courses/9?step=publish");
  }

  // Trường hợp: Admin từ chối yêu cầu sửa với lý do rỗng rồi lý do hợp lệ.
  // Mong đợi: Lý do rỗng ném ContentException; từ chối hợp lệ ghi REJECTED
  // và khóa học vẫn PUBLISHED.
  @Test
  void rejectingEditRequestRequiresReasonAndKeepsCoursePublished() {
    when(db.one("SELECT id,title,status FROM courses WHERE id=? FOR UPDATE", 9L))
        .thenReturn(Map.of("id", 9L, "title", "Vietnamese A1", "status", "PUBLISHED"));
    when(db.one(
            "SELECT id,requested_by,reason FROM course_edit_requests"
                + " WHERE course_id=? AND status='PENDING' ORDER BY id DESC LIMIT 1 FOR UPDATE",
            9L))
        .thenReturn(Map.of("id", 88L, "requestedBy", 31L, "reason", "Update"));

    assertThatThrownBy(() -> service.reviewEditRequest(9L, "REJECT", " ", admin))
        .isInstanceOf(ContentException.class)
        .hasMessageContaining("reason is required");
    verify(courses, never()).status(any(Long.class), anyString());

    service.reviewEditRequest(9L, "REJECT", "Not necessary", admin);
    verify(db).update(
        anyString(), eq("REJECTED"), eq(1L), eq("Not necessary"), eq(88L));
    verify(courses, never()).status(9L, "DRAFT");
  }

  // Trường hợp: Người tạo sửa nháp của mình, nháp người khác và khóa đã xuất bản.
  // Mong đợi: Chỉ nháp thuộc mình được phép; hai trường hợp kia báo mã quyền/trạng thái.
  @Test
  void managerCanOnlyEditOwnedDraftOrRejectedCourse() {
    String sql = "SELECT c.created_by,c.submitted_by,c.status,u.role AS author_role FROM courses c"
        + " LEFT JOIN users u ON u.id=c.created_by WHERE c.id=?";
    when(db.one(sql, 9L))
        .thenReturn(Map.of("createdBy", 31L, "status", "DRAFT", "authorRole", "CONTENT_CREATOR"));
    service.assertCanEdit(9L, manager);

    when(db.one(sql, 10L))
        .thenReturn(Map.of("createdBy", 32L, "status", "DRAFT", "authorRole", "CONTENT_CREATOR"));
    assertCode(() -> service.assertCanEdit(10L, manager), "COURSE_NOT_OWNED");

    when(db.one(sql, 11L))
        .thenReturn(Map.of("createdBy", 31L, "status", "PUBLISHED", "authorRole", "CONTENT_CREATOR"));
    assertCode(() -> service.assertCanEdit(11L, manager), "COURSE_NOT_EDITABLE");
  }

  // Trường hợp: Khóa DRAFT thiếu module, bài học, hoạt động và quiz đủ điều kiện.
  // Mong đợi: readiness trả đủ tám yêu cầu xuất bản còn thiếu.
  @Test
  void readinessReportsEveryMissingPublicationRequirement() {
    when(db.one("SELECT status FROM courses WHERE id=?", 9L)).thenReturn(Map.of("status", "DRAFT"));
    when(db.count(anyString(), any(Object[].class)))
        .thenReturn(0L, 0L, 1L, 1L, 1L, 1L, 1L, 1L);

    assertThat(service.readiness(9L))
        .containsExactly(
            "Add at least one module.",
            "Add at least one lesson.",
            "Every module needs a lesson.",
            "Restore archived lessons to draft before submitting.",
            "Every lesson needs a published required learning activity.",
            "Every lesson needs a published quiz activity.",
            "Publish all quizzes linked to published activities.",
            "Set a published final course quiz and attach it to a lesson.");
  }

  private static LearnerPrincipal actor(long id, String role) {
    return new LearnerPrincipal(id, role.toLowerCase() + "@test.local", "", true, role);
  }

  private static void assertCode(Runnable action, String code) {
    assertThatThrownBy(action::run)
        .isInstanceOfSatisfying(ContentException.class, error -> assertThat(error.code).isEqualTo(code));
  }
}
