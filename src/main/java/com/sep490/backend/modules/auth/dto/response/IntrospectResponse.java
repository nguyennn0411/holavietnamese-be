package com.sep490.backend.modules.auth.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

/**
 * Kết quả kiểm tra token (còn hợp lệ hay không).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class IntrospectResponse {
    boolean valid;
}
