package com.sep490.backend.modules.learning.authoring.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.common.security.LearnerPrincipal;
import com.sep490.backend.modules.learning.authoring.service.CourseContentService;
import com.sep490.backend.modules.learning.authoring.service.CourseReviewService;
import com.sep490.backend.modules.learning.authoring.dto.ContentRequests;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

/**
 * Kiểm thử quy trình tạo, gửi duyệt và xuất bản khóa học qua API/database.
 * Loại kiểm thử: Integration Test. Bao gồm quyền chủ sở hữu/admin,
 * điều kiện nội dung, xin sửa bản đã xuất bản và audit thao tác.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CourseReviewWorkflowIntegrationTests {
  private static final String ADMIN_API = "/api/admin";
  private static final String CONTENT_API = "/api/content";
  @Autowired MockMvc mvc;
  @Autowired ObjectMapper json;
  @Autowired ContentStore db;
  @Autowired CourseContentService courses;
  @Autowired CourseReviewService workflow;

  long managerId, otherManagerId, adminId;
  LearnerPrincipal manager, otherManager, admin, learner;

  @BeforeEach
  void setup() {
    managerId=user("manager","CONTENT_CREATOR"); otherManagerId=user("other-manager","CONTENT_CREATOR"); adminId=user("review-admin","ADMIN");
    manager=new LearnerPrincipal(managerId,"manager@test","",true,"CONTENT_CREATOR");
    otherManager=new LearnerPrincipal(otherManagerId,"other@test","",true,"CONTENT_CREATOR");
    admin=new LearnerPrincipal(adminId,"admin@test","",true,"ADMIN");
    learner=new LearnerPrincipal(user("learner","LEARNER"),"learner@test","",true,"LEARNER");
  }

  // Trường hợp: Người tạo lập khóa nháp, thêm module/bài, hoàn thiện quiz rồi gửi duyệt;
  // người khác, học viên và admin thử các thao tác ngoài quyền.
  // Mong đợi: Bản thiếu nội dung không gửi được; chỉ chủ khóa gửi REVIEW,
  // chỉ admin phê duyệt và khóa chỉ công khai sau khi PUBLISHED.
  @Test
  void managerOwnsDraftAndAdminAloneCanApproveIt() throws Exception {
    long course=createCourse(manager,"review-flow");
    assertThat(db.one("SELECT status,created_by FROM courses WHERE id=?",course))
        .containsEntry("status","DRAFT").containsEntry("createdBy",managerId);
    mvc.perform(get("/api/courses/"+course)).andExpect(status().isNotFound());
    mvc.perform(patch("/api/admin/courses/"+course+"/status").with(actor(admin)).with(csrf())
        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"REVIEW\"}"))
        .andExpect(status().isConflict());

    mvc.perform(get(CONTENT_API+"/courses/"+course).with(actor(otherManager)))
        .andExpect(status().isForbidden());
    mvc.perform(get(ADMIN_API+"/courses").with(actor(manager)))
        .andExpect(status().isForbidden());
    mvc.perform(get(CONTENT_API+"/courses").with(actor(manager)))
        .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].id").value(course));
    mvc.perform(get(CONTENT_API+"/courses").with(actor(learner)))
        .andExpect(status().isForbidden());

    long module=json.readTree(mvc.perform(post(CONTENT_API+"/courses/"+course+"/modules")
        .with(actor(manager)).with(csrf()).contentType(MediaType.APPLICATION_JSON)
        .content("{\"titleEn\":\"Module\",\"titleVi\":\"Học phần\",\"descriptionEn\":\"Description\"}"))
        .andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).path("id").asLong();
    long lesson=json.readTree(mvc.perform(post(CONTENT_API+"/modules/"+module+"/lessons")
        .with(actor(manager)).with(csrf()).contentType(MediaType.APPLICATION_JSON)
        .content("{\"code\":\"L1\",\"slug\":\"lesson-one\",\"titleEn\":\"Lesson one\",\"descriptionEn\":\"Description\",\"lessonType\":\"NORMAL\",\"estimatedMinutes\":10,\"prerequisiteIds\":[]}"))
        .andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).path("id").asLong();
    mvc.perform(post(CONTENT_API+"/courses/"+course+"/submit").with(actor(manager)).with(csrf()))
        .andExpect(status().isBadRequest());
    assertThat(db.one("SELECT publication_status,published FROM lessons WHERE id=?",lesson))
        .containsEntry("publicationStatus","DRAFT").containsEntry("published",false);
    finishCourse(course,lesson);

    mvc.perform(patch(CONTENT_API+"/lessons/"+lesson+"/status")
        .with(actor(manager)).with(csrf()).contentType(MediaType.APPLICATION_JSON)
        .content("{\"status\":\"PUBLISHED\"}"))
        .andExpect(status().isConflict());
    mvc.perform(get(CONTENT_API+"/lessons").param("status","DRAFT").with(actor(manager)))
        .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].id").value(lesson));

    mvc.perform(post(CONTENT_API+"/courses/"+course+"/submit").with(actor(manager)).with(csrf()))
        .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("REVIEW"));
    assertThat(db.one("SELECT publication_status,published FROM lessons WHERE id=?",lesson))
        .containsEntry("publicationStatus","PUBLISHED").containsEntry("published",true);
    mvc.perform(get("/api/courses/"+course)).andExpect(status().isNotFound());
    mvc.perform(post(CONTENT_API+"/courses/"+course+"/review").with(actor(manager)).with(csrf())
        .contentType(MediaType.APPLICATION_JSON).content("{\"decision\":\"APPROVE\"}"))
        .andExpect(status().isForbidden());
    mvc.perform(put(CONTENT_API+"/courses/"+course).with(actor(manager)).with(csrf())
        .contentType(MediaType.APPLICATION_JSON).content(courseJson("review-flow")))
        .andExpect(status().isConflict());
    mvc.perform(patch(CONTENT_API+"/courses/"+course+"/status").with(actor(manager)).with(csrf())
        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"PUBLISHED\"}"))
        .andExpect(status().isForbidden());
    mvc.perform(patch("/api/admin/courses/"+course+"/status").with(actor(admin)).with(csrf())
        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"PUBLISHED\"}"))
        .andExpect(status().isConflict());
    mvc.perform(put("/api/admin/courses/"+course).with(actor(admin)).with(csrf())
        .contentType(MediaType.APPLICATION_JSON).content(courseJson("review-flow")))
        .andExpect(status().isForbidden());

    mvc.perform(post("/api/admin/courses/"+course+"/review").with(actor(admin)).with(csrf())
        .contentType(MediaType.APPLICATION_JSON).content("{\"decision\":\"APPROVE\",\"note\":\"Nội dung đạt yêu cầu.\"}"))
        .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PUBLISHED"))
        .andExpect(jsonPath("$.reviewNote").value("Nội dung đạt yêu cầu."));
    mvc.perform(get("/api/courses/"+course)).andExpect(status().isOk());
  }

  // Trường hợp: Admin thử tạo khóa/sửa câu hỏi, người tạo nội dung tạo và sửa câu hỏi.
  // Mong đợi: Admin nhận 403 ở API biên tập; người tạo nhận 200.
  @Test
  void contentManagerAuthorsCourseContentWhileAdminRemainsReviewOnly() throws Exception {
    mvc.perform(post("/api/admin/courses").with(actor(admin)).with(csrf())
        .contentType(MediaType.APPLICATION_JSON).content(courseJson("admin-must-not-author")))
        .andExpect(status().isForbidden());

    String questionBody = "{\"questionType\":\"MULTIPLE_CHOICE\",\"promptEn\":\"Choose hello\","
        + "\"difficulty\":\"EASY\",\"status\":\"PUBLISHED\","
        + "\"options\":[{\"id\":\"a\",\"text\":\"Hello\"},{\"id\":\"b\",\"text\":\"Goodbye\"}],"
        + "\"correctAnswerJson\":{\"optionIds\":[\"a\"]}}";
    long question = json.readTree(mvc.perform(post(CONTENT_API+"/questions")
        .with(actor(manager)).with(csrf()).contentType(MediaType.APPLICATION_JSON)
        .content(questionBody)).andExpect(status().isOk()).andReturn()
        .getResponse().getContentAsString()).path("id").asLong();

    mvc.perform(put("/api/admin/questions/" + question).with(actor(admin)).with(csrf())
        .contentType(MediaType.APPLICATION_JSON).content(questionBody))
        .andExpect(status().isForbidden());
    mvc.perform(put(CONTENT_API+"/questions/" + question).with(actor(manager)).with(csrf())
        .contentType(MediaType.APPLICATION_JSON).content(questionBody))
        .andExpect(status().isOk());
  }

  // Trường hợp: Người tạo xem catalog có nháp của mình và khóa xuất bản của admin.
  // Mong đợi: Đọc được cả hai nhưng sửa khóa của admin nhận 403.
  @Test
  void managerCanSeePublishedCatalogCoursesWithoutEditingThem() throws Exception {
    long ownDraft=courses.create(request("own-draft"),managerId);
    long published=courses.create(request("published-catalog"),adminId);
    db.update("UPDATE courses SET status='PUBLISHED' WHERE id=?",published);

    mvc.perform(get(CONTENT_API+"/courses").with(actor(manager)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[?(@.id == "+ownDraft+")]").exists())
        .andExpect(jsonPath("$.content[?(@.id == "+published+")]").exists());
    mvc.perform(get(CONTENT_API+"/courses/"+published).with(actor(manager)))
        .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(published));
    mvc.perform(put(CONTENT_API+"/courses/"+published).with(actor(manager)).with(csrf())
        .contentType(MediaType.APPLICATION_JSON).content(courseJson("published-catalog")))
        .andExpect(status().isForbidden());
  }

  // Trường hợp: Admin từ chối khóa sau khi gửi duyệt; chủ khóa sửa rồi xóa khóa.
  // Mong đợi: Khóa REJECTED ẩn với công khai, vẫn sửa được và xóa chuyển ARCHIVED.
  @Test
  void rejectionReturnsCourseForEditingAndDeleteArchivesIt() throws Exception {
    long course=courses.create(request("rejected-flow"),managerId);
    long module=courses.addModule(course,new ContentRequests.Module("Module","Description"));
    long lesson=courses.addLesson(module,new ContentRequests.Lesson("L2","lesson-two","Lesson two","Description","NORMAL",10,List.of()));
    finishCourse(course,lesson);
    workflow.submit(course,manager);
    workflow.review(course,"REJECT","Bổ sung mục tiêu học tập.",admin);
    assertThat(db.one("SELECT status,review_note FROM courses WHERE id=?",course))
        .containsEntry("status","REJECTED").containsEntry("reviewNote","Bổ sung mục tiêu học tập.");
    mvc.perform(get("/api/courses/"+course)).andExpect(status().isNotFound());

    mvc.perform(put(CONTENT_API+"/courses/"+course).with(actor(manager)).with(csrf())
        .contentType(MediaType.APPLICATION_JSON).content(courseJson("rejected-flow")))
        .andExpect(status().isOk());
    mvc.perform(delete(CONTENT_API+"/courses/"+course).with(actor(manager)).with(csrf()))
        .andExpect(status().isOk());
    assertThat(db.one("SELECT status FROM courses WHERE id=?",course)).containsEntry("status","ARCHIVED");
  }

  // Trường hợp: Chủ khóa PUBLISHED xin sửa, người khác xin sửa và chủ gửi yêu cầu lặp;
  // admin phê duyệt yêu cầu hợp lệ.
  // Mong đợi: Chặn sửa trực tiếp/người khác/yêu cầu lặp; khóa giữ công khai khi chờ,
  // sau phê duyệt về DRAFT và chủ khóa mới sửa được.
  @Test
  void publishedCourseRequiresAdminApprovalBeforeManagerCanEditAgain() throws Exception {
    long course=courses.create(request("published-edit-flow"),managerId);
    long module=courses.addModule(course,new ContentRequests.Module("Module","Description"));
    long lesson=courses.addLesson(module,new ContentRequests.Lesson("L3","lesson-three","Lesson three","Description","NORMAL",10,List.of()));
    finishCourse(course,lesson);
    workflow.submit(course,manager);
    workflow.review(course,"APPROVE","Ready to publish.",admin);

    mvc.perform(put(CONTENT_API+"/courses/"+course).with(actor(manager)).with(csrf())
        .contentType(MediaType.APPLICATION_JSON).content(courseJson("published-edit-flow")))
        .andExpect(status().isConflict());
    mvc.perform(post(CONTENT_API+"/courses/"+course+"/edit-request").with(actor(otherManager)).with(csrf())
        .contentType(MediaType.APPLICATION_JSON).content("{\"reason\":\"Update lesson content\"}"))
        .andExpect(status().isForbidden());

    mvc.perform(post(CONTENT_API+"/courses/"+course+"/edit-request").with(actor(manager)).with(csrf())
        .contentType(MediaType.APPLICATION_JSON).content("{\"reason\":\"Update lesson content and final quiz\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("PUBLISHED"))
        .andExpect(jsonPath("$.editRequestStatus").value("PENDING"));
    mvc.perform(get("/api/courses/"+course)).andExpect(status().isOk());
    mvc.perform(post(CONTENT_API+"/courses/"+course+"/edit-request").with(actor(manager)).with(csrf())
        .contentType(MediaType.APPLICATION_JSON).content("{\"reason\":\"Duplicate request\"}"))
        .andExpect(status().isConflict());
    mvc.perform(post(CONTENT_API+"/courses/"+course+"/edit-request/review").with(actor(manager)).with(csrf())
        .contentType(MediaType.APPLICATION_JSON).content("{\"decision\":\"APPROVE\"}"))
        .andExpect(status().isForbidden());

    mvc.perform(post("/api/admin/courses/"+course+"/edit-request/review").with(actor(admin)).with(csrf())
        .contentType(MediaType.APPLICATION_JSON).content("{\"decision\":\"APPROVE\",\"note\":\"Approved for revision.\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("DRAFT"))
        .andExpect(jsonPath("$.editRequestStatus").value("APPROVED"));
    mvc.perform(get("/api/courses/"+course)).andExpect(status().isNotFound());
    mvc.perform(put(CONTENT_API+"/courses/"+course).with(actor(manager)).with(csrf())
        .contentType(MediaType.APPLICATION_JSON).content(courseJson("published-edit-flow")))
        .andExpect(status().isOk());
  }

  // Trường hợp: Người tạo tạo rồi cập nhật khóa học thành công.
  // Mong đợi: Database và API audit ghi đúng actor, CREATE_COURSE/UPDATE_COURSE,
  // đường dẫn, thời điểm và trạng thái SUCCESS.
  @Test
  void successfulCourseChangesRecordActorActionAndTime() throws Exception {
    long course = createCourse(manager, "audited-course");

    assertThat(db.one(
        "SELECT admin_username,action,target,created_at FROM audit_logs"
            + " WHERE action='CREATE_COURSE' ORDER BY id DESC LIMIT 1"))
        .containsEntry("adminUsername", "manager@test")
        .containsEntry("action", "CREATE_COURSE")
        .containsEntry("target", "/api/content/courses")
        .containsKey("createdAt");

    mvc.perform(put(CONTENT_API+"/courses/" + course).with(actor(manager)).with(csrf())
            .contentType(MediaType.APPLICATION_JSON).content(courseJson("audited-course")))
        .andExpect(status().isOk());

    assertThat(db.one(
        "SELECT admin_username,action,target,created_at FROM audit_logs"
            + " WHERE action='UPDATE_COURSE' ORDER BY id DESC LIMIT 1"))
        .containsEntry("adminUsername", "manager@test")
        .containsEntry("action", "UPDATE_COURSE")
        .containsEntry("target", "/api/content/courses/" + course)
        .containsKey("createdAt");

    var auditResponse = mvc.perform(get("/api/admin/audit-logs").with(actor(admin)))
        .andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();
    var entries = json.readTree(auditResponse).path("result");
    var matchingAudit = java.util.stream.StreamSupport.stream(entries.spliterator(), false)
        .filter(entry -> "UPDATE_COURSE".equals(entry.path("action").asText()))
        .filter(entry -> "manager@test".equals(entry.path("adminUsername").asText()))
        .filter(entry -> ("/api/content/courses/" + course).equals(entry.path("target").asText()))
        .findFirst();
    assertThat(matchingAudit).isPresent();
    assertThat(matchingAudit.orElseThrow().path("createdAt").asText()).isNotBlank();
    assertThat(matchingAudit.orElseThrow().path("status").asText()).isEqualTo("SUCCESS");
  }

  private long createCourse(LearnerPrincipal actor,String slug) throws Exception {
    return json.readTree(mvc.perform(post(CONTENT_API+"/courses").with(actor(actor)).with(csrf())
        .contentType(MediaType.APPLICATION_JSON).content(courseJson(slug)))
        .andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).path("id").asLong();
  }

  private void finishCourse(long course, long lesson) throws Exception {
    mvc.perform(post(CONTENT_API+"/lessons/"+lesson+"/activities")
        .with(actor(manager)).with(csrf()).contentType(MediaType.APPLICATION_JSON)
        .content("{\"activityType\":\"TEXT\",\"titleEn\":\"Read\",\"contentJson\":{\"body\":\"Hello\"},\"isRequired\":true,\"maxScore\":0,\"status\":\"PUBLISHED\",\"grammarTopicIds\":[]}"))
        .andExpect(status().isOk());
    long question=json.readTree(mvc.perform(post(CONTENT_API+"/questions")
        .with(actor(manager)).with(csrf()).contentType(MediaType.APPLICATION_JSON)
        .content("{\"questionType\":\"MULTIPLE_CHOICE\",\"promptEn\":\"Choose hello\",\"difficulty\":\"EASY\",\"status\":\"PUBLISHED\",\"options\":[{\"id\":\"a\",\"text\":\"Hello\"},{\"id\":\"b\",\"text\":\"Goodbye\"}],\"correctAnswerJson\":{\"optionIds\":[\"a\"]}}"))
        .andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).path("id").asLong();
    long lessonQuiz=quiz(course,lesson,"LESSON",question);
    mvc.perform(post(CONTENT_API+"/lessons/"+lesson+"/activities")
        .with(actor(manager)).with(csrf()).contentType(MediaType.APPLICATION_JSON)
        .content("{\"activityType\":\"QUIZ\",\"titleEn\":\"Lesson quiz\",\"contentJson\":{},\"isRequired\":true,\"maxScore\":0,\"status\":\"PUBLISHED\",\"quizId\":"+lessonQuiz+",\"grammarTopicIds\":[]}"))
        .andExpect(status().isOk());
    long finalQuiz=quiz(course,lesson,"COURSE",question);
    mvc.perform(post(CONTENT_API+"/lessons/"+lesson+"/activities")
        .with(actor(manager)).with(csrf()).contentType(MediaType.APPLICATION_JSON)
        .content("{\"activityType\":\"QUIZ\",\"titleEn\":\"Final quiz\",\"contentJson\":{},\"isRequired\":true,\"maxScore\":0,\"status\":\"PUBLISHED\",\"quizId\":"+finalQuiz+",\"grammarTopicIds\":[]}"))
        .andExpect(status().isOk());
    mvc.perform(patch(CONTENT_API+"/courses/"+course+"/final-assessment")
        .with(actor(manager)).with(csrf()).contentType(MediaType.APPLICATION_JSON)
        .content("{\"quizId\":"+finalQuiz+"}"))
        .andExpect(status().isOk());
    mvc.perform(get(CONTENT_API+"/courses/"+course+"/readiness").with(actor(manager)))
        .andExpect(status().isOk()).andExpect(jsonPath("$.ready").value(true));
  }

  private long quiz(long course, Long lesson, String type, long question) throws Exception {
    String body="{\"titleEn\":\""+type+" quiz\",\"quizType\":\""+type+"\",\"courseId\":"+course+
        ",\"lessonId\":"+(lesson==null?"null":lesson)+",\"passingScore\":70}";
    long quiz=json.readTree(mvc.perform(post(CONTENT_API+"/quizzes")
        .with(actor(manager)).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body))
        .andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).path("id").asLong();
    mvc.perform(post(CONTENT_API+"/quizzes/"+quiz+"/questions")
        .with(actor(manager)).with(csrf()).contentType(MediaType.APPLICATION_JSON)
        .content("{\"questionId\":"+question+",\"points\":1}"))
        .andExpect(status().isOk());
    mvc.perform(patch(CONTENT_API+"/quizzes/"+quiz+"/status")
        .with(actor(manager)).with(csrf()).contentType(MediaType.APPLICATION_JSON)
        .content("{\"status\":\"PUBLISHED\"}"))
        .andExpect(status().isOk());
    return quiz;
  }

  private String courseJson(String slug) throws Exception { return json.writeValueAsString(request(slug)); }
  private RequestPostProcessor actor(LearnerPrincipal principal) {
    return authentication(new UsernamePasswordAuthenticationToken(principal,null,principal.getAuthorities()));
  }
  private ContentRequests.Course request(String slug) {
    return new ContentRequests.Course("CODE-"+slug,slug,"Course "+slug,"Description","A1",null,60,"Outcome",true,"Khóa học","Mô tả");
  }
  private long user(String name, String role) {
    return db.insert("INSERT INTO users(email,username,password_hash,enabled,status,role) VALUES(?,?,?,true,'ACTIVE',?)",
        name+UUID.randomUUID()+"@test",name+UUID.randomUUID(),"test",role);
  }
}
