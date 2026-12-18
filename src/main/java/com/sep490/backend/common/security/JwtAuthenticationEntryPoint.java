/**
 * Trả lỗi 401 dạng ApiResponse khi request chưa đăng nhập hoặc token sai.
 */
package com.sep490.backend.common.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.common.dto.ApiResponse;
import com.sep490.backend.common.exception.ErrorCode;
import com.sep490.backend.common.logging.RequestCorrelationFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.web.AuthenticationEntryPoint;

import java.io.IOException;

/**
 * Xử lý khi người dùng chưa xác thực (thiếu token hoặc token hết hạn/không hợp lệ).
 * Trả về HTTP 401 với body JSON chuẩn ApiResponse.
 */
@Slf4j
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /** Ghi phản hồi lỗi 401. */
    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException) throws IOException {

        ErrorCode errorCode = resolveErrorCode(authException);
        String requestId = RequestCorrelationFilter.currentRequestId();
        log.warn("Xác thực thất bại [errorCode={}]: {}", errorCode.name(),
                authException != null ? authException.getMessage() : "unauthenticated");

        response.setStatus(errorCode.getStatusCode().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        ApiResponse<?> apiResponse = ApiResponse.builder()
                .code(errorCode.getCode())
                .errorCode(errorCode.name())
                .message(errorCode.getMessage())
                .requestId(requestId)
                .build();

        response.getWriter().write(objectMapper.writeValueAsString(apiResponse));
        response.flushBuffer();
    }

    private static ErrorCode resolveErrorCode(AuthenticationException authException) {
        if (authException == null) {
            return ErrorCode.UNAUTHENTICATED;
        }
        String msg = authException.getMessage();
        if (msg != null) {
            if (msg.contains("JWT_EXPIRED") || msg.toLowerCase().contains("expired")) {
                return ErrorCode.JWT_EXPIRED;
            }
            if (msg.contains("JWT_INVALID")) {
                return ErrorCode.JWT_INVALID;
            }
        }
        if (authException instanceof InvalidBearerTokenException) {
            return ErrorCode.JWT_INVALID;
        }
        return ErrorCode.UNAUTHENTICATED;
    }
}
