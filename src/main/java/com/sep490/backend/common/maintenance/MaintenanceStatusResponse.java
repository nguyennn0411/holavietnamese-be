package com.sep490.backend.common.maintenance;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class MaintenanceStatusResponse {
    private boolean maintenanceMode;
    private String maintenanceNotice;
}
