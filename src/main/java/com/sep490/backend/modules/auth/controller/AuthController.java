package com.sep490.backend.modules.auth.controller;

import com.nimbusds.jose.JOSEException;
import com.sep490.backend.modules.auth.dto.request.AuthenticationRequest;
import com.sep490.backend.modules.auth.dto.request.ForgotPasswordInitiateRequest;
import com.sep490.backend.modules.auth.dto.request.GoogleLoginRequest;
import com.sep490.backend.modules.auth.dto.request.IntrospectRequest;
import com.sep490.backend.modules.auth.dto.request.LogoutRequest;
import com.sep490.backend.modules.auth.dto.request.RefreshRequest;
import com.sep490.backend.modules.auth.dto.request.ResetPasswordRequest;
import com.sep490.backend.modules.auth.dto.request.UserRegisterRequest;
import com.sep490.backend.modules.auth.dto.request.VerifyOtpRequest;
import com.sep490.backend.common.dto.ApiResponse;
import com.sep490.backend.modules.auth.dto.response.AuthenticationResponse;
import com.sep490.backend.modules.auth.dto.response.IntrospectResponse;
import com.sep490.backend.modules.auth.dto.response.UserResponse;
import com.sep490.backend.modules.auth.service.AuthenticationService;
import com.sep490.backend.modules.auth.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;

/**
 * API xác thực (/auth): đăng ký, đăng nhập, Google, xác minh email, quên mật khẩu,
 * kiểm tra/làm mới token, đăng xuất.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class AuthController {

    AuthenticationService authenticationService;
    UserService userService;

    /** Đăng ký tài khoản. */
    @PostMapping("/register")
    public ApiResponse<UserResponse> register(
            @Valid @RequestBody UserRegisterRequest request) {
        UserResponse result = userService.register(request);
        return ApiResponse.<UserResponse>builder()
                .code(1000)
                .result(result)
                .message("Đăng ký thành công. Vui lòng kiểm tra email để lấy mã OTP")
                .build();
    }

    /** Đăng nhập bằng email/mật khẩu. */
    @PostMapping("/token")
    public ApiResponse<AuthenticationResponse> authenticate(
            @Valid @RequestBody AuthenticationRequest request) {
        var result = authenticationService.authenticate(request);
        return ApiResponse.<AuthenticationResponse>builder()
                .result(result)
                .message("Đăng nhập thành công")
                .build();
    }

    /** Đăng nhập bằng Google. */
    @PostMapping("/google")
    public ApiResponse<AuthenticationResponse> authenticateGoogle(
            @Valid @RequestBody GoogleLoginRequest request) {
        var result = authenticationService.authenticateGoogle(request);
        return ApiResponse.<AuthenticationResponse>builder()
                .code(1000)
                .result(result)
                .message("Đăng nhập Google thành công")
                .build();
    }

    /** Xác minh email bằng liên kết. */
    @GetMapping("/verify-email")
    public ApiResponse<Void> verifyEmail(@RequestParam("token") String token) {
        authenticationService.verifyEmail(token);
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Xác minh email thành công")
                .build();
    }

    /** Xác minh email bằng mã OTP. */
    @PostMapping("/verify-email/otp")
    public ApiResponse<Void> verifyEmailOtp(@Valid @RequestBody VerifyOtpRequest request) {
        authenticationService.verifyRegistrationOtp(request.getEmail(), request.getOtp());
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Xác minh email thành công")
                .build();
    }

    /** Gửi lại mã xác minh. */
    @PostMapping("/verify-email/resend")
    public ApiResponse<String> resendVerifyEmail(@Valid @RequestBody ForgotPasswordInitiateRequest request) {
        String otp = authenticationService.resendVerificationEmail(request.getEmail());
        return ApiResponse.<String>builder()
                .code(1000)
                .result(otp)
                .message("Nếu email chưa được xác minh, mã OTP mới đã được gửi")
                .build();
    }

    /** Quên mật khẩu: gửi mã OTP. */
    @PostMapping("/forgot-password/initiate")
    public ApiResponse<String> initiateForgotPassword(@Valid @RequestBody ForgotPasswordInitiateRequest request) {
        String otp = authenticationService.initiateForgotPassword(request.getEmail());
        return ApiResponse.<String>builder()
                .code(1000)
                .result(otp)
                .message("Đã gửi mã OTP khôi phục mật khẩu đến email")
                .build();
    }

    /** Quên mật khẩu: kiểm tra mã OTP. */
    @PostMapping("/forgot-password/verify-otp")
    public ApiResponse<Boolean> verifyForgotPasswordOtp(@Valid @RequestBody VerifyOtpRequest request) {
        boolean valid = authenticationService.verifyForgotPasswordOtp(request.getEmail(), request.getOtp());
        return ApiResponse.<Boolean>builder()
                .code(1000)
                .result(valid)
                .message(valid ? "Mã OTP hợp lệ" : "Mã OTP không hợp lệ hoặc đã hết hạn")
                .build();
    }

    /** Đặt lại mật khẩu. */
    @PostMapping("/forgot-password/reset-password")
    public ApiResponse<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authenticationService.resetPasswordWithOtp(request);
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đặt lại mật khẩu thành công")
                .build();
    }

    /** Kiểm tra token còn hợp lệ. */
    @PostMapping("/introspect")
    public ApiResponse<IntrospectResponse> introspect(
            @Valid @RequestBody IntrospectRequest request) throws ParseException, JOSEException {
        var result = authenticationService.introspect(request);
        return ApiResponse.<IntrospectResponse>builder().result(result).build();
    }

    /** Làm mới token. */
    @PostMapping("/refresh")
    public ApiResponse<AuthenticationResponse> refreshToken(
            @Valid @RequestBody RefreshRequest request) throws ParseException, JOSEException {
        var result = authenticationService.refreshToken(request);
        return ApiResponse.<AuthenticationResponse>builder()
                .result(result)
                .message("Làm mới token thành công")
                .build();
    }

    /** Đăng xuất (vô hiệu token). */
    @PostMapping("/logout")
    public ApiResponse<Void> logout(
            @RequestBody(required = false) LogoutRequest request,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            HttpServletRequest httpServletRequest) {

        String token = null;
        if (request != null && request.getToken() != null && !request.getToken().isBlank()) {
            token = request.getToken();
        } else if (authHeader != null && !authHeader.isBlank()) {
            token = authHeader;
        }

        if (token != null) {
            authenticationService.logout(token);
        }

        return ApiResponse.<Void>builder()
                .message("Đăng xuất thành công")
                .build();
    }
}
