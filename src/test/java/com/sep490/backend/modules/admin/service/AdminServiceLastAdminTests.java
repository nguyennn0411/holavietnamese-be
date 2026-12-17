package com.sep490.backend.modules.admin.service;

import com.sep490.backend.common.audit.AuditLogPort;
import com.sep490.backend.common.exception.AppException;
import com.sep490.backend.common.exception.ErrorCode;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.modules.auth.entity.User;
import com.sep490.backend.modules.auth.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * UTC-ADM-003: Kiểm thử bảo vệ quản trị viên cuối cùng còn hoạt động.
 * Loại kiểm thử: Unit Test với repository và audit giả lập.
 * Bao gồm khóa admin cuối, khóa admin khi còn người khác và khóa học viên.
 */
@ExtendWith(MockitoExtension.class)
class AdminServiceLastAdminTests {

    @Mock UserRepository userRepository;
    @Mock AuditLogPort auditLogPort;
    @Mock NotificationPort notifications;
    @InjectMocks AdminService adminService;

    // Trường hợp: Vô hiệu hóa tài khoản ADMIN duy nhất còn ACTIVE.
    // Mong đợi: Báo LAST_ACTIVE_ADMIN, giữ ACTIVE, không lưu hoặc ghi audit.
    @Test
    void lastActiveAdminCannotBeDeactivated() {
        User admin = user(1L, "ADMIN");
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(userRepository.findActiveAdminsForUpdate()).thenReturn(List.of(admin));

        assertThatThrownBy(() -> adminService.toggleUserStatus(1L, "INACTIVE"))
                .isInstanceOf(AppException.class)
                .extracting(e -> ((AppException) e).getErrorCode())
                .isEqualTo(ErrorCode.LAST_ACTIVE_ADMIN);

        assertThat(admin.getStatus()).isEqualTo("ACTIVE");
        verify(userRepository, never()).save(any());
        verify(auditLogPort, never()).record(any(), any(), any(), any());
    }

    // Trường hợp: Vô hiệu hóa admin ID 1 khi admin ID 2 vẫn ACTIVE.
    // Mong đợi: ID 1 chuyển INACTIVE và được lưu.
    @Test
    void adminCanBeDeactivatedWhileAnotherAdminStaysActive() {
        User admin = user(1L, "ADMIN");
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(userRepository.findActiveAdminsForUpdate()).thenReturn(List.of(admin, user(2L, "ADMIN")));

        adminService.toggleUserStatus(1L, "INACTIVE");

        assertThat(admin.getStatus()).isEqualTo("INACTIVE");
        verify(userRepository).save(admin);
    }

    // Trường hợp: Vô hiệu hóa tài khoản LEARNER ID 5.
    // Mong đợi: Chuyển INACTIVE mà không kiểm tra danh sách admin.
    @Test
    void learnerDeactivationDoesNotCheckAdmins() {
        User learner = user(5L, "LEARNER");
        when(userRepository.findById(5L)).thenReturn(Optional.of(learner));

        adminService.toggleUserStatus(5L, "INACTIVE");

        assertThat(learner.getStatus()).isEqualTo("INACTIVE");
        verify(userRepository, never()).findActiveAdminsForUpdate();
    }

    private User user(Long id, String role) {
        User user = new User();
        user.setId(id);
        user.setUsername("user" + id);
        user.setEmail("user" + id + "@example.com");
        user.setEnabled(true);
        user.setStatus("ACTIVE");
        user.setRole(role);
        return user;
    }
}
