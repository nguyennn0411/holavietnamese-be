package com.sep490.backend.modules.auth.entity;

import static org.assertj.core.api.Assertions.assertThat;

import com.sep490.backend.common.security.LearnerPrincipal;
import org.junit.jupiter.api.Test;

/**
 * Kiểm thử chuẩn hóa vai trò tài khoản người tạo nội dung.
 * Loại kiểm thử: Unit Test. Bao gồm tên vai trò hiện hành
 * và ánh xạ tên vai trò cũ khi đọc dữ liệu lưu trữ.
 */
class AccountRoleTests {

    // Trường hợp: Dùng vai trò CONTENT_CREATOR cho tài khoản biên tập.
    // Mong đợi: Vai trò được chấp nhận và principal có ROLE_CONTENT_CREATOR,
    // không dùng quyền ROLE_CONTENT cũ.
    @Test
    void contentCreatorIsTheCanonicalAuthoringRole() {
        assertThat(AccountRole.requireDefined("CONTENT_CREATOR")).isEqualTo("CONTENT_CREATOR");
        assertThat(AccountRole.isAssignableByAdmin("CONTENT_CREATOR")).isTrue();
        assertThat(new LearnerPrincipal(1L, "creator@test.local", "", true, "CONTENT_CREATOR")
                .getAuthorities())
                .extracting(Object::toString)
                .contains("ROLE_CONTENT_CREATOR")
                .doesNotContain("ROLE_CONTENT");
    }

    // Trường hợp: Đọc vai trò cũ CONTENT hoặc CONTENT_MANAGER từ database.
    // Mong đợi: Cả hai được chuẩn hóa thành CONTENT_CREATOR.
    @Test
    void legacyContentNamesNormalizeWithoutLosingExistingAccounts() {
        assertThat(AccountRole.normalizeStored("CONTENT")).isEqualTo("CONTENT_CREATOR");
        assertThat(AccountRole.normalizeStored("CONTENT_MANAGER")).isEqualTo("CONTENT_CREATOR");
    }
}
