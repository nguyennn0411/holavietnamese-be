package com.sep490.backend.modules.admin.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.sep490.backend.common.exception.AppException;
import com.sep490.backend.common.exception.ErrorCode;
import com.sep490.backend.common.maintenance.SystemMaintenanceService;
import com.sep490.backend.common.maintenance.MaintenanceSettingReader;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * Kiểm thử chế độ bảo trì hệ thống và quyền truy cập theo vai trò.
 * Loại kiểm thử: Unit Test với nguồn cấu hình giả lập.
 * Bao gồm quyền admin/người tạo nội dung, thông báo công khai và tắt bảo trì.
 */
class SystemMaintenanceServiceTests {
    // Trường hợp: Bật bảo trì và kiểm tra ADMIN, CONTENT_CREATOR, LEARNER.
    // Mong đợi: Hai vai trò đầu được phép; LEARNER bị chặn bằng SYSTEM_MAINTENANCE.
    @Test
    void maintenanceAllowsOnlyAdminAndContentCreatorRoles() {
        var service = enabledService("Đang nâng cấp");

        assertThat(service.isAllowedRole("ADMIN")).isTrue();
        assertThat(service.isAllowedRole("ROLE_CONTENT_CREATOR")).isTrue();
        assertThat(service.isAllowedRole("LEARNER")).isFalse();
        service.requireAllowedRole("ADMIN");
        service.requireAllowedRole("CONTENT_CREATOR");
        assertThatThrownBy(() -> service.requireAllowedRole("LEARNER"))
                .isInstanceOfSatisfying(AppException.class,
                        error -> assertThat(error.getErrorCode()).isEqualTo(ErrorCode.SYSTEM_MAINTENANCE));
    }

    // Trường hợp: Bật bảo trì với thông báo “Bảo trì có kế hoạch”.
    // Mong đợi: API trạng thái cho biết đang bảo trì và trả đúng thông báo.
    @Test
    void publicStatusOnlyReturnsNoticeWhileMaintenanceIsEnabled() {
        var service = enabledService("Bảo trì có kế hoạch");

        assertThat(service.status().isMaintenanceMode()).isTrue();
        assertThat(service.status().getMaintenanceNotice()).isEqualTo("Bảo trì có kế hoạch");
    }

    // Trường hợp: Tắt bảo trì dù cấu hình còn lưu thông báo cũ.
    // Mong đợi: LEARNER được truy cập, trạng thái false và không lộ thông báo cũ.
    @Test
    void disabledMaintenanceDoesNotBlockLearner() {
        var repository = mock(MaintenanceSettingReader.class);
        when(repository.findValue(SystemMaintenanceService.MODE_KEY)).thenReturn(Optional.of("false"));
        when(repository.findValue(SystemMaintenanceService.NOTICE_KEY)).thenReturn(Optional.of("ẩn"));
        var service = new SystemMaintenanceService(repository);

        service.requireAllowedRole("LEARNER");
        assertThat(service.status().isMaintenanceMode()).isFalse();
        assertThat(service.status().getMaintenanceNotice()).isNull();
    }

    private static SystemMaintenanceService enabledService(String notice) {
        var repository = mock(MaintenanceSettingReader.class);
        when(repository.findValue(SystemMaintenanceService.MODE_KEY)).thenReturn(Optional.of("true"));
        when(repository.findValue(SystemMaintenanceService.NOTICE_KEY)).thenReturn(Optional.of(notice));
        return new SystemMaintenanceService(repository);
    }
}
