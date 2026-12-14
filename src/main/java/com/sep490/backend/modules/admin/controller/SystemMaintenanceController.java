package com.sep490.backend.modules.admin.controller;

import com.sep490.backend.common.dto.ApiResponse;
import com.sep490.backend.common.maintenance.MaintenanceStatusResponse;
import com.sep490.backend.common.maintenance.SystemMaintenanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API công khai: trạng thái bảo trì.
 */
@RestController
@RequestMapping("/api/system")
@RequiredArgsConstructor
public class SystemMaintenanceController {
    private final SystemMaintenanceService maintenance;

    /** Lấy trạng thái bảo trì. */
    @GetMapping("/maintenance")
    public ApiResponse<MaintenanceStatusResponse> status() {
        return ApiResponse.<MaintenanceStatusResponse>builder().result(maintenance.status()).build();
    }
}
