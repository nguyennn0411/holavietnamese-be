package com.sep490.backend.modules.auth.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Kiểm thử luồng đăng ký, xác minh OTP và dùng token trên các API học viên.
 * Loại kiểm thử: Integration Test qua HTTP và database.
 * Bao gồm quyền sau xác minh, tài khoản cũ và tách dữ liệu tiến độ giữa học viên.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthenticationIntegrationTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired ContentStore db;
    @Autowired PasswordEncoder passwords;
    @Autowired jakarta.persistence.EntityManager entities;

    // Trường hợp: Đăng ký tài khoản mới, thử đăng nhập trước/sau OTP, cập nhật mục tiêu,
    // ghi danh khóa, xem tiến độ rồi đăng xuất.
    // Mong đợi: Trước OTP nhận 403 mã 1012; sau đó API hồ sơ/học tập đúng ID,
    // học viên không vào admin và token hết hiệu lực sau đăng xuất.
    @Test void registrationOtpConnectsProfileCourseAndOverviewAfterVerification() throws Exception {
        String username = "learner" + UUID.randomUUID().toString().replace("-", "");
        String email = username + "@test.local";
        var response = mvc.perform(post("/api/auth/register").contentType("application/json")
            .content(json.writeValueAsString(Map.of("username", username, "email", email, "password", "Test-pass123"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.emailVerified").value(false))
            .andExpect(jsonPath("$.result.token").doesNotExist())
            .andExpect(jsonPath("$.result.verificationOtp").isString())
            .andReturn().getResponse().getContentAsString();
        var result=json.readTree(response).path("result");
        long id=result.path("id").asLong();
        String otp=result.path("verificationOtp").asText();

        mvc.perform(post("/api/auth/token").contentType("application/json")
            .content(json.writeValueAsString(Map.of("username", email, "password", "Test-pass123"))))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value(1012));

        mvc.perform(post("/api/auth/verify-email/otp").contentType("application/json")
            .content(json.writeValueAsString(Map.of("email", email, "otp", otp))))
            .andExpect(status().isOk());

        String bearer=login(email);
        mvc.perform(get("/api/me/session").header("Authorization",bearer))
            .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id));
        mvc.perform(get("/api/users/me").header("Authorization",bearer))
            .andExpect(status().isOk()).andExpect(jsonPath("$.result.id").value(id));
        mvc.perform(put("/api/users/settings").header("Authorization",bearer)
            .contentType("application/json").content("{\"dailyLearningGoalMinutes\":25}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.result.id").value(id));
        mvc.perform(get("/api/users/progress/summary").header("Authorization",bearer))
            .andExpect(status().isOk()).andExpect(jsonPath("$.result.dailyGoalMinutes").value(25));
        mvc.perform(get("/api/users/notifications").header("Authorization",bearer)).andExpect(status().isOk());
        mvc.perform(get("/api/users/achievements").header("Authorization",bearer)).andExpect(status().isOk());
        long course=db.insert("INSERT INTO courses(title,description,level,estimated_duration,status) VALUES('JWT Course','Test','A1',10,'PUBLISHED')");
        mvc.perform(post("/api/courses/"+course+"/enroll").header("Authorization",bearer))
            .andExpect(status().is2xxSuccessful());
        mvc.perform(get("/api/users/progress").header("Authorization",bearer))
            .andExpect(status().isOk()).andExpect(jsonPath("$.result.enrolledCourses[0].id").value(course))
            .andExpect(jsonPath("$.result.quizHistory").isEmpty());
        mvc.perform(get("/api/admin/courses").header("Authorization",bearer)).andExpect(status().isForbidden());
        mvc.perform(post("/api/auth/logout").header("Authorization",bearer)).andExpect(status().isOk());
        mvc.perform(get("/api/me/courses").header("Authorization",bearer)).andExpect(status().isUnauthorized());
    }

    // Trường hợp: Tài khoản ADMIN kiểu cũ đăng nhập, dùng API admin rồi bị vô hiệu hóa.
    // Mong đợi: Giữ nguyên ID/quyền admin trước khi khóa; token bị từ chối sau khi khóa.
    @Test void legacyAccountLoginKeepsOriginalIdAndAdminRights() throws Exception {
        String email=UUID.randomUUID()+"@test.local";
        long id=db.insert("INSERT INTO users(email,password_hash,enabled,role) VALUES(?,?,true,'ADMIN')",email,passwords.encode("Test-pass123"));
        String bearer=login(email);
        mvc.perform(get("/api/me/session").header("Authorization",bearer))
            .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id)).andExpect(jsonPath("$.role").value("ADMIN"));
        mvc.perform(get("/api/admin/courses").header("Authorization",bearer)).andExpect(status().isOk());
        mvc.perform(get("/api/admin/users/"+id).header("Authorization",bearer))
            .andExpect(status().isOk()).andExpect(jsonPath("$.result.id").value(id));
        db.update("UPDATE users SET enabled=false WHERE id=?",id);
        entities.clear();
        mvc.perform(get("/api/me/courses").header("Authorization",bearer)).andExpect(status().isUnauthorized());
    }

    // Trường hợp: Học viên mới chưa ghi danh xem tiến độ, khách không đăng nhập cũng gọi API.
    // Mong đợi: Học viên thấy danh sách rỗng và 0 bài hoàn thành; khách nhận 401.
    @Test void overviewDoesNotExposeOtherLearnersRecords() throws Exception {
        String email=UUID.randomUUID()+"@test.local";
        db.insert("INSERT INTO users(email,password_hash,enabled) VALUES(?,?,true)",email,passwords.encode("Test-pass123"));
        mvc.perform(get("/api/users/progress").header("Authorization",login(email)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.result.enrolledCourses").isEmpty())
            .andExpect(jsonPath("$.result.completedLessons").value(0));
        mvc.perform(get("/api/users/progress")).andExpect(status().isUnauthorized());
    }

    private String login(String email) throws Exception {
        var response=mvc.perform(post("/api/auth/token").contentType("application/json")
            .content(json.writeValueAsString(Map.of("username",email,"password","Test-pass123"))))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer "+json.readTree(response).path("result").path("token").asText();
    }
}
