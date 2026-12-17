package com.sep490.backend.modules.auth.service;

import com.sep490.backend.common.maintenance.SystemMaintenanceService;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.modules.auth.entity.User;
import com.sep490.backend.modules.auth.repository.RoleRepository;
import com.sep490.backend.modules.auth.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * UTC-NOT-008 / ITC-NOT-010: Kiểm thử đóng luồng SSE thông báo khi đăng xuất.
 * Loại kiểm thử: Unit Test với repository và hub giả lập.
 * Bao gồm token hợp lệ và token không hợp lệ.
 */
@ExtendWith(MockitoExtension.class)
class AuthenticationLogoutStreamTests {

    @Mock UserRepository userRepository;
    @Mock RoleRepository roleRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock EmailService emailService;
    @Mock NotificationPort notifications;
    @Mock SystemMaintenanceService maintenance;
    @Mock NotificationStreamHub streamHub;

    AuthenticationService service;

    @BeforeEach
    void setUp() {
        service = new AuthenticationService(
                userRepository, roleRepository, passwordEncoder, emailService, notifications, maintenance);
        ReflectionTestUtils.setField(service, "SIGNER_KEY", "x".repeat(64));
        ReflectionTestUtils.setField(service, "VALID_DURATION", 3_600_000L);
        ReflectionTestUtils.setField(service, "REFRESHABLE_DURATION", 7_200_000L);
        ReflectionTestUtils.setField(service, "notificationStreamHub", streamHub);
    }

    // Trường hợp: Học viên ID 42 đăng xuất bằng Bearer token hợp lệ.
    // Mong đợi: Hub ngắt toàn bộ luồng thông báo của ID 42.
    @Test
    void logoutClosesTheUsersNotificationStreams() {
        User user = learner();
        when(userRepository.findActiveByUsernameWithRoles("learner")).thenReturn(Optional.of(user));
        String token = service.generateToken(user);

        service.logout("Bearer " + token);

        verify(streamHub).disconnect(42L);
    }

    // Trường hợp: Đăng xuất bằng chuỗi không phải JWT hợp lệ.
    // Mong đợi: Không tác động đến hub luồng thông báo.
    @Test
    void invalidTokenDoesNotTouchStreams() {
        service.logout("not-a-jwt");

        verifyNoInteractions(streamHub);
    }

    private User learner() {
        User user = new User();
        user.setId(42L);
        user.setUsername("learner");
        user.setEmail("learner@example.com");
        user.setEnabled(true);
        user.setStatus("ACTIVE");
        return user;
    }
}
