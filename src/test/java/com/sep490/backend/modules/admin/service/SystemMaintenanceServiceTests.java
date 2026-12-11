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

class SystemMaintenanceServiceTests {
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

    @Test
    void publicStatusOnlyReturnsNoticeWhileMaintenanceIsEnabled() {
        var service = enabledService("Bảo trì có kế hoạch");

        assertThat(service.status().isMaintenanceMode()).isTrue();
        assertThat(service.status().getMaintenanceNotice()).isEqualTo("Bảo trì có kế hoạch");
    }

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
