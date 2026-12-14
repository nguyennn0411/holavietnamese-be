package com.sep490.backend.modules.admin.cms.dto.request;

import jakarta.validation.constraints.NotNull;

/**
 * Dữ liệu bật/tắt.
 */
public record SiteEnabledRequest(
        @NotNull(message = "Enabled is required")
        Boolean enabled
) {
}
