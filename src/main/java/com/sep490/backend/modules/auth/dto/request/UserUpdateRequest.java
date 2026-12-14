package com.sep490.backend.modules.auth.dto.request;

import lombok.*;
import lombok.experimental.FieldDefaults;

/**
 * Dữ liệu cập nhật hồ sơ.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserUpdateRequest extends RoleMutationProtectedRequest {
    String fullName;
    String phoneNumber;
    String avatarUrl;
    String country;
    String nativeLanguage;
    String learningGoal;
    String targetLevel;
}
