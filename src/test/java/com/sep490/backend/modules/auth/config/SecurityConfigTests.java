
package com.sep490.backend.modules.auth.config;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Kiểm thử quy tắc phân quyền namespace trong cấu hình bảo mật.
 * Loại kiểm thử: kiểm tra tĩnh source code.
 * Bao gồm tách API quản trị khỏi API dành cho người tạo nội dung.
 */
class SecurityConfigTests {

    // Trường hợp: Đọc cấu hình quyền của /api/content/** và /api/admin/**.
    // Mong đợi: Content chỉ dùng CONTENT_CREATOR, admin chỉ dùng ADMIN;
    // không cho phép cả hai vai trò chung trên namespace admin.
    @Test
    void backendSecurityKeepsAdminAndContentNamespacesExclusive()
            throws Exception {

        Path path = Path.of(
                "src/main/java/com/sep490/backend/modules/auth/config/SecurityConfig.java"
        );

        String security = Files.readString(path);

        assertThat(security)
                .contains(
                        "requestMatchers(\"/api/content/**\").hasRole(\"CONTENT_CREATOR\")"
                )
                .contains(
                        "requestMatchers(\"/api/admin/**\").hasRole(\"ADMIN\")"
                )
                .doesNotContain(
                        "requestMatchers(\"/api/admin/**\").hasAnyRole(\"ADMIN\", \"CONTENT_CREATOR\")"
                );
    }
}
