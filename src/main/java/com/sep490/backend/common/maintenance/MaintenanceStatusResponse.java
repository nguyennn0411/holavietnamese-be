package com.sep490.backend.common.maintenance;

import lombok.Builder;
import lombok.Getter;

/**
 * Trạng thái bảo trì trả về FE (bật/tắt, thông báo).
 */
@Getter
@Builder
public class MaintenanceStatusResponse {
    private boolean maintenanceMode;
    private String maintenanceNotice;
}
