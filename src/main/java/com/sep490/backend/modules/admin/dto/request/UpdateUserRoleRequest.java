/**
 * Dữ liệu đổi vai trò người dùng (từ chối trường lạ).
 */
package com.sep490.backend.modules.admin.dto.request;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

/**
 * Standard role-change contract for CONTENT_CREATOR and LEARNER roles.
 */
@Getter
@Setter
public class UpdateUserRoleRequest {

    @NotBlank(message = "role is required.")
    @Pattern(regexp = "LEARNER|CONTENT_CREATOR", message = "role must be CONTENT_CREATOR or LEARNER.")
    private String role;

    /** Báo lỗi khi có trường không mong đợi. */
    @JsonAnySetter
    public void rejectUnexpectedField(String name, Object value) {
        throw new IllegalArgumentException("Only the role field is accepted.");
    }
}
