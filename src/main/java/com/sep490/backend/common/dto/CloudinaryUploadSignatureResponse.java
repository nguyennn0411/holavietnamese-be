package com.sep490.backend.common.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

/**
 * Chữ ký để FE tải file trực tiếp lên Cloudinary.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CloudinaryUploadSignatureResponse {
    String cloudName;
    String apiKey;
    String uploadUrl;
    String folder;
    String publicId;
    Long timestamp;
    String signature;
}
