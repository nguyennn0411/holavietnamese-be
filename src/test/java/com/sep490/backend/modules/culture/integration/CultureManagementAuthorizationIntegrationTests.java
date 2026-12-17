package com.sep490.backend.modules.culture.integration;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.common.security.LearnerPrincipal;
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
 * Kiểm thử phân quyền API biên tập và duyệt bài văn hóa trong Spring context.
 * Loại kiểm thử: Integration Test qua MockMvc.
 * Bao gồm vai trò người tạo nội dung, admin và học viên trong quy trình xuất bản.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CultureManagementAuthorizationIntegrationTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    // Trường hợp: Admin thử tạo/gửi duyệt, học viên vào API nội dung;
    // người tạo bài tạo nháp, gửi duyệt rồi thử tự phê duyệt, admin phê duyệt.
    // Mong đợi: Các hành động trái quyền trả 403; bài chuyển DRAFT,
    // IN_REVIEW rồi PUBLISHED qua đúng vai trò.
    @Test
    void creatorAuthorsAndSubmitsWhileAdminAloneReviews() throws Exception {
        LearnerPrincipal creator = principal(101L, "creator@test", "CONTENT_CREATOR");
        LearnerPrincipal admin = principal(102L, "admin@test", "ADMIN");
        LearnerPrincipal learner = principal(103L, "learner@test", "LEARNER");

        mvc.perform(post("/api/admin/culture/articles")
                        .with(actor(admin)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(articleJson()))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/content/culture/articles").with(actor(learner)))
                .andExpect(status().isForbidden());

        String body = mvc.perform(post("/api/content/culture/articles")
                        .with(actor(creator)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(articleJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.status").value("DRAFT"))
                .andReturn().getResponse().getContentAsString();
        String id = json.readTree(body).path("result").path("id").asText();

        mvc.perform(post("/api/admin/culture/articles/" + id + "/submit-review")
                        .with(actor(admin)).with(csrf()))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/content/culture/articles/" + id + "/submit-review")
                        .with(actor(creator)).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.status").value("IN_REVIEW"));
        mvc.perform(post("/api/content/culture/articles/" + id + "/review")
                        .with(actor(creator)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"decision\":\"APPROVE\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/admin/culture/articles/" + id + "/review")
                        .with(actor(admin)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"decision\":\"APPROVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.status").value("PUBLISHED"));
    }

    private static String articleJson() {
        return "{\"title\":\"Văn hóa Hà Nội\",\"recommendedLevel\":\"A2\","
                + "\"topic\":\"CULTURE\",\"status\":\"DRAFT\"}";
    }

    private static LearnerPrincipal principal(long id, String email, String role) {
        return new LearnerPrincipal(id, email, "", true, role);
    }

    private static RequestPostProcessor actor(LearnerPrincipal principal) {
        return authentication(new UsernamePasswordAuthenticationToken(
                principal, "n/a", principal.getAuthorities()));
    }
}
