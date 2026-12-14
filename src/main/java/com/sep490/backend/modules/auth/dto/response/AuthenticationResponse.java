package com.sep490.backend.modules.auth.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Set;

/**
 * Kết quả đăng nhập (token, thông tin người dùng).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AuthenticationResponse {
    String token;
    boolean authenticated;
    Long userId;
    String username;
    String fullName;
    String role;
    Set<String> permissions;
}
