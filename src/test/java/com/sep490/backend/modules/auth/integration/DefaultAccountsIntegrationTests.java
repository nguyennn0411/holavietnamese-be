package com.sep490.backend.modules.auth.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Kiểm thử tài khoản mặc định trên database MySQL kiểm thử khi được bật bằng biến môi trường.
 * Loại kiểm thử: Integration Test qua API.
 * Bao gồm đăng nhập theo vai trò và quyền admin cấp vai trò người tạo nội dung.
 */
@SpringBootTest(properties = "app.account.seed.enabled=true")
@AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named = "RUN_MYSQL_TESTS", matches = "true")
class DefaultAccountsIntegrationTests {
    private static final String DEFAULT_PASSWORD = "123456";

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired ContentStore db;
    @Autowired PasswordEncoder passwords;

    // Trường hợp: Đăng nhập các tài khoản learner, content và admin được seed.
    // Mong đợi: Mỗi tài khoản nhận đúng vai trò; content không vào API admin,
    // admin không vào API dành cho người tạo nội dung.
    @Test
    void seededAccountsAuthenticateWithTheirOwnRoles() throws Exception {
        String learner = token("learner", DEFAULT_PASSWORD);
        mvc.perform(get("/api/me/session").header("Authorization", learner))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("LEARNER"));

        String content = token("content", DEFAULT_PASSWORD);
        mvc.perform(get("/api/me/session").header("Authorization", content))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("CONTENT_CREATOR"));
        mvc.perform(get("/api/content/courses").header("Authorization", content))
                .andExpect(status().isOk());
        mvc.perform(get("/api/admin/users").header("Authorization", content))
                .andExpect(status().isForbidden());

        String admin = token("admin", DEFAULT_PASSWORD);
        mvc.perform(get("/api/me/session").header("Authorization", admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));
        mvc.perform(get("/api/admin/courses").header("Authorization", admin))
                .andExpect(status().isOk());
        mvc.perform(get("/api/content/courses").header("Authorization", admin))
                .andExpect(status().isForbidden());
    }

    // Trường hợp: Admin đổi tài khoản LEARNER mới sang CONTENT_CREATOR.
    // Mong đợi: API trả 200 và lần đăng nhập sau nhận vai trò mới.
    @Test
    void adminCanAssignContentRole() throws Exception {
        String name = "new-manager-" + UUID.randomUUID();
        long id = db.insert(
                "INSERT INTO users(email,username,password_hash,enabled,status,role) "
                        + "VALUES(?,?,?,true,'ACTIVE','LEARNER')",
                name + "@example.com", name, passwords.encode("Test-pass123"));

        mvc.perform(put("/api/admin/users/" + id + "/role")
                        .header("Authorization", token("admin", DEFAULT_PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"CONTENT_CREATOR\"}"))
                .andExpect(status().isOk());

        String content = token(name, "Test-pass123");
        mvc.perform(get("/api/me/session").header("Authorization", content))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("CONTENT_CREATOR"));
    }

    private String token(String username, String password) throws Exception {
        String body = json.writeValueAsString(Map.of("username", username, "password", password));
        String response = mvc.perform(post("/api/auth/token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + json.readTree(response).path("result").path("token").asText();
    }
}
