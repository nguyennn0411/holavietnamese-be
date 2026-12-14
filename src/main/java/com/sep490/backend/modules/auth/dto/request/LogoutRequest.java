package com.sep490.backend.modules.auth.dto.request;

import lombok.*;
import lombok.experimental.FieldDefaults;

/**
 * Token cần vô hiệu khi đăng xuất.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LogoutRequest {
    String token;
}
