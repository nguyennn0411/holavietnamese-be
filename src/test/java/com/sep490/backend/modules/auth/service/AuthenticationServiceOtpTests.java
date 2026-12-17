package com.sep490.backend.modules.auth.service;

import com.sep490.backend.modules.auth.dto.request.AuthenticationRequest;
import com.sep490.backend.modules.auth.entity.User;
import com.sep490.backend.common.exception.AppException;
import com.sep490.backend.common.exception.ErrorCode;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.modules.auth.repository.RoleRepository;
import com.sep490.backend.modules.auth.repository.UserRepository;
import com.sep490.backend.common.maintenance.SystemMaintenanceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Kiểm thử OTP xác minh email và giới hạn trả OTP qua API.
 * Loại kiểm thử: Unit Test với repository, mã hóa và email giả lập.
 * Bao gồm tạo/xác minh mã, hết hạn, chặn đăng nhập và bảo vệ môi trường production.
 */
@ExtendWith(MockitoExtension.class)
class AuthenticationServiceOtpTests {

    @Mock UserRepository userRepository;
    @Mock RoleRepository roleRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock EmailService emailService;
    @Mock NotificationPort notifications;
    @Mock SystemMaintenanceService maintenance;

    AuthenticationService service;

    @BeforeEach
    void setUp() {
        service = new AuthenticationService(
                userRepository, roleRepository, passwordEncoder, emailService, notifications, maintenance);
    }

    // Trường hợp: Gửi OTP xác minh khi email chưa được cấu hình.
    // Mong đợi: Tạo mã sáu chữ số, lưu mã/hạn dùng và trả mã cho môi trường phù hợp.
    @Test
    void registrationCreatesSixDigitOtpAndReturnsItOnlyWhenMailIsDisabled() {
        User user = pendingUser();
        when(emailService.sendRegistrationVerificationOtp(eq(user.getEmail()), anyString(), eq(10L)))
                .thenReturn(false);
        when(emailService.isConfigured()).thenReturn(false);

        String otp = service.sendRegistrationVerificationOtp(user);

        assertThat(otp).matches("\\d{6}");
        assertThat(user.getEmailVerificationToken()).isEqualTo(otp);
        assertThat(user.getVerificationTokenExpiry()).isAfter(LocalDateTime.now());
        verify(userRepository).save(user);
    }

    // Trường hợp: Xác minh bằng mã còn hạn với email viết hoa và có khoảng trắng.
    // Mong đợi: Đánh dấu email đã xác minh, xóa mã và hạn dùng rồi lưu User.
    @Test
    void validOtpVerifiesEmailAndClearsOtp() {
        User user = pendingUser();
        user.setEmailVerificationToken("123456");
        user.setVerificationTokenExpiry(LocalDateTime.now().plusMinutes(5));
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        service.verifyRegistrationOtp("  LEARNER@EXAMPLE.COM ", "123456");

        assertThat(user.getEmailVerified()).isTrue();
        assertThat(user.getEmailVerificationToken()).isNull();
        assertThat(user.getVerificationTokenExpiry()).isNull();
        verify(userRepository).save(user);
    }

    // Trường hợp: Xác minh bằng OTP đã quá hạn một giây.
    // Mong đợi: Báo mã lỗi INVALID_OTP.
    @Test
    void expiredOtpIsRejected() {
        User user = pendingUser();
        user.setEmailVerificationToken("123456");
        user.setVerificationTokenExpiry(LocalDateTime.now().minusSeconds(1));
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> service.verifyRegistrationOtp(user.getEmail(), "123456"))
                .isInstanceOf(AppException.class)
                .extracting(error -> ((AppException) error).getErrorCode())
                .isEqualTo(ErrorCode.INVALID_OTP);
    }

    // Trường hợp: Đăng nhập đúng mật khẩu nhưng email đăng ký chưa xác minh.
    // Mong đợi: Báo EMAIL_NOT_VERIFIED.
    @Test
    void loginIsBlockedUntilRegistrationEmailIsVerified() {
        User user = pendingUser();
        user.setPasswordHash("encoded");
        user.setEmailVerificationToken("123456");
        when(userRepository.findActiveByUsernameWithRoles(anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Password123", "encoded")).thenReturn(true);

        AuthenticationRequest request = new AuthenticationRequest();
        request.setUsername(user.getEmail());
        request.setPassword("Password123");

        assertThatThrownBy(() -> service.authenticate(request))
                .isInstanceOf(AppException.class)
                .extracting(error -> ((AppException) error).getErrorCode())
                .isEqualTo(ErrorCode.EMAIL_NOT_VERIFIED);
    }

    // Trường hợp: SMTP tắt/lỗi trong các cấu hình origin production, cờ dev tắt,
    // profile prod, APP_FRONTEND_URL HTTPS hoặc cookie secure.
    // Mong đợi: Không trả OTP qua response; khi SMTP đã cấu hình nhưng gửi lỗi,
    // báo MAIL_DELIVERY_FAILED thay vì lộ mã.
    @Test
    void productionFrontendOriginAndDisabledFallbackFlagNeverExposeOtpInResponses() {
        User user = pendingUser();
        when(emailService.isConfigured()).thenReturn(false);
        when(emailService.sendRegistrationVerificationOtp(eq(user.getEmail()), anyString(), eq(10L)))
                .thenReturn(false);
        when(emailService.sendPasswordResetOtp(eq(user.getEmail()), anyString(), eq(15L)))
                .thenReturn(false);
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        ReflectionTestUtils.setField(service, "frontendOrigin", "https://holavietnamese.online");
        assertThat(service.sendRegistrationVerificationOtp(user)).isNull();
        assertThat(service.resendVerificationEmail(user.getEmail())).isNull();
        assertThat(service.initiateForgotPassword(user.getEmail())).isNull();

        ReflectionTestUtils.setField(service, "frontendOrigin", "http://localhost:5173");
        ReflectionTestUtils.setField(service, "devOtpResponseEnabled", false);
        assertThat(service.sendRegistrationVerificationOtp(user)).isNull();
        assertThat(service.initiateForgotPassword(user.getEmail())).isNull();

        ReflectionTestUtils.setField(service, "devOtpResponseEnabled", true);
        MockEnvironment prodEnv = new MockEnvironment();
        prodEnv.setActiveProfiles("prod");
        ReflectionTestUtils.setField(service, "springEnvironment", prodEnv);
        assertThat(service.sendRegistrationVerificationOtp(user)).isNull();
        assertThat(service.initiateForgotPassword(user.getEmail())).isNull();

        // APP_FRONTEND_URL pointing to HTTPS production blocks OTP fallback even on default profile
        ReflectionTestUtils.setField(service, "springEnvironment", null);
        ReflectionTestUtils.setField(service, "appFrontendUrl", "https://holavietnamese.online");
        assertThat(service.sendRegistrationVerificationOtp(user)).isNull();
        assertThat(service.initiateForgotPassword(user.getEmail())).isNull();

        // SESSION_COOKIE_SECURE=true (VPS HTTPS) blocks OTP fallback even if origin defaulted to localhost
        ReflectionTestUtils.setField(service, "appFrontendUrl", "");
        ReflectionTestUtils.setField(service, "sessionCookieSecure", true);
        assertThat(service.sendRegistrationVerificationOtp(user)).isNull();
        assertThat(service.initiateForgotPassword(user.getEmail())).isNull();

        // Configured SMTP failure throws MAIL_DELIVERY_FAILED instead of falling back to JSON OTP
        ReflectionTestUtils.setField(service, "sessionCookieSecure", false);
        when(emailService.isConfigured()).thenReturn(true);
        assertThatThrownBy(() -> service.sendRegistrationVerificationOtp(user))
                .isInstanceOf(AppException.class)
                .extracting(error -> ((AppException) error).getErrorCode())
                .isEqualTo(ErrorCode.MAIL_DELIVERY_FAILED);
        assertThatThrownBy(() -> service.initiateForgotPassword(user.getEmail()))
                .isInstanceOf(AppException.class)
                .extracting(error -> ((AppException) error).getErrorCode())
                .isEqualTo(ErrorCode.MAIL_DELIVERY_FAILED);
    }

    private User pendingUser() {
        User user = new User();
        user.setEmail("learner@example.com");
        user.setUsername("learner");
        user.setEnabled(true);
        user.setStatus("ACTIVE");
        user.setEmailVerified(false);
        return user;
    }
}
