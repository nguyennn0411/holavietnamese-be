package com.sep490.backend.modules.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * Email cần gửi mã (quên mật khẩu / gửi lại mã xác minh).
 */
@Getter
@Setter
public class ForgotPasswordInitiateRequest {
    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không đúng định dạng")
    private String email;
}
