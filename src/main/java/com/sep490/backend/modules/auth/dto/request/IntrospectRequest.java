package com.sep490.backend.modules.auth.dto.request;

import lombok.*;
import lombok.experimental.FieldDefaults;

/**
 * Token cần kiểm tra.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class IntrospectRequest {
    String token;
}
