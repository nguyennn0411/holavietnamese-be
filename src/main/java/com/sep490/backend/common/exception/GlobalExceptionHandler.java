package com.sep490.backend.common.exception;

import com.sep490.backend.common.dto.ApiResponse;
import com.sep490.backend.common.logging.RequestCorrelationFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Bắt mọi exception ném ra từ controller và đổi thành ApiResponse lỗi gửi về FE
 * (người dùng thấy thông báo, không lộ stack trace, SQL hay thông tin nhạy cảm).
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    public record ContentError(String code, String message, int status) {}

    @ExceptionHandler(com.sep490.backend.common.exception.ContentException.class)
    ResponseEntity<ContentError> content(com.sep490.backend.common.exception.ContentException e) {
        RequestCorrelationFilter.populateUserIdFromSecurityContext();
        log.warn("Lỗi nội dung [errorCode={}]: {}", e.code, e.getMessage());
        return ResponseEntity.status(e.status).body(new ContentError(e.code, e.getMessage(), e.status.value()));
    }

    /** Lỗi học tập (LearningException) → 404/409/403/400 kèm thông báo. */
    @ExceptionHandler(LearningException.class)
    public ResponseEntity<?> handleLearningException(LearningException e) {
        RequestCorrelationFilter.populateUserIdFromSecurityContext();
        HttpStatus status = switch (e.kind()) {
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case CONFLICT -> HttpStatus.CONFLICT;
            case FORBIDDEN -> HttpStatus.FORBIDDEN;
            case INVALID -> HttpStatus.BAD_REQUEST;
        };
        String errorCode = e.code() != null ? e.code() : "LEARNING_" + e.kind().name();
        log.warn("Lỗi nghiệp vụ học tập [errorCode={}, status={}]: {}", errorCode, status.value(), e.getMessage());
        if (e.code() != null) {
            return ResponseEntity.status(status)
                    .body(new ContentError(e.code(), e.getMessage(), status.value()));
        }
        return ResponseEntity.status(status)
                .body(ApiResponse.<Void>builder()
                        .code(status.value())
                        .errorCode(errorCode)
                        .message(e.getMessage())
                        .requestId(RequestCorrelationFilter.currentRequestId())
                        .build());
    }

    /** Vi phạm ràng buộc CSDL (trùng dữ liệu…). */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataIntegrityViolation(DataIntegrityViolationException e) {
        RequestCorrelationFilter.populateUserIdFromSecurityContext();
        ErrorCode errorCode = ErrorCode.DATABASE_CONSTRAINT_VIOLATION;
        Throwable root = rootCause(e);
        log.warn("Xung đột ràng buộc dữ liệu [errorCode={}]: {}", errorCode.name(), root.getMessage());
        return ResponseEntity.status(errorCode.getStatusCode())
                .body(ApiResponse.<Void>builder()
                        .code(HttpStatus.CONFLICT.value())
                        .errorCode(errorCode.name())
                        .message("This record already exists or conflicts with related data. Refresh and try again.")
                        .requestId(RequestCorrelationFilter.currentRequestId())
                        .build());
    }

    /** Lỗi kết nối hoặc truy vấn CSDL khác. */
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataAccessException(DataAccessException e) {
        RequestCorrelationFilter.populateUserIdFromSecurityContext();
        ErrorCode errorCode = ErrorCode.DATABASE_CONNECTION_FAILED;
        Throwable root = rootCause(e);
        log.error("Lỗi truy cập CSDL [errorCode={}]: {}", errorCode.name(), root.getMessage(), e);
        return ResponseEntity.status(errorCode.getStatusCode())
                .body(ApiResponse.<Void>builder()
                        .code(errorCode.getCode())
                        .errorCode(errorCode.name())
                        .message(errorCode.getMessage())
                        .requestId(RequestCorrelationFilter.currentRequestId())
                        .build());
    }

    // --- Auth & General Exception Handlers ---

    /** Request sai định dạng (JSON hỏng, thiếu tham số). */
    @ExceptionHandler({org.springframework.http.converter.HttpMessageNotReadableException.class,
            org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class,
            java.time.format.DateTimeParseException.class})
    public ResponseEntity<ApiResponse<Void>> handleMalformedRequest(Exception exception) {
        RequestCorrelationFilter.populateUserIdFromSecurityContext();
        log.warn("Request sai định dạng [errorCode=VALIDATION_FAILED]: {}", exception.getMessage());
        return ResponseEntity.badRequest()
                .body(ApiResponse.<Void>builder()
                        .code(400)
                        .errorCode(ErrorCode.VALIDATION_FAILED.name())
                        .message("Dữ liệu yêu cầu không đúng định dạng")
                        .requestId(RequestCorrelationFilter.currentRequestId())
                        .build());
    }

    /** Chưa đăng nhập / token không hợp lệ → 401. */
    @ExceptionHandler(org.springframework.security.core.AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthentication(
            org.springframework.security.core.AuthenticationException exception) {
        RequestCorrelationFilter.populateUserIdFromSecurityContext();
        ErrorCode errorCode = ErrorCode.UNAUTHENTICATED;
        String msg = exception.getMessage();
        if (msg != null && (msg.contains("JWT_EXPIRED") || msg.toLowerCase().contains("expired"))) {
            errorCode = ErrorCode.JWT_EXPIRED;
        } else if (msg != null && msg.contains("JWT_INVALID")) {
            errorCode = ErrorCode.JWT_INVALID;
        }
        log.warn("Lỗi xác thực [errorCode={}]: {}", errorCode.name(), msg);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.<Void>builder()
                        .code(errorCode.getCode())
                        .errorCode(errorCode.name())
                        .message(errorCode.getMessage())
                        .requestId(RequestCorrelationFilter.currentRequestId())
                        .build());
    }

    /** Không đủ quyền → 403. */
    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(
            org.springframework.security.access.AccessDeniedException exception) {
        RequestCorrelationFilter.populateUserIdFromSecurityContext();
        ErrorCode errorCode = ErrorCode.ACCESS_DENIED;
        log.warn("Từ chối truy cập [errorCode={}]: {}", errorCode.name(), exception.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.<Void>builder()
                        .code(ErrorCode.UNAUTHORIZED.getCode())
                        .errorCode(errorCode.name())
                        .message(errorCode.getMessage())
                        .requestId(RequestCorrelationFilter.currentRequestId())
                        .build());
    }

    /** Lỗi nghiệp vụ AppException. */
    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiResponse<Void>> handleAppException(AppException exception) {
        RequestCorrelationFilter.populateUserIdFromSecurityContext();
        ErrorCode errorCode = exception.getErrorCode();
        log.warn("Lỗi nghiệp vụ [errorCode={}, status={}]: {}",
                errorCode.name(), errorCode.getStatusCode().value(), errorCode.getMessage());
        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .code(errorCode.getCode())
                .errorCode(errorCode.name())
                .message(errorCode.getMessage())
                .requestId(RequestCorrelationFilter.currentRequestId())
                .build();
        return ResponseEntity.status(errorCode.getStatusCode()).body(response);
    }

    /** Dữ liệu không qua kiểm tra (@Valid). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(
            MethodArgumentNotValidException exception) {
        RequestCorrelationFilter.populateUserIdFromSecurityContext();
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError err : exception.getBindingResult().getFieldErrors()) {
            fieldErrors.putIfAbsent(err.getField(), err.getDefaultMessage() != null ? err.getDefaultMessage() : "Dữ liệu không hợp lệ");
        }
        FieldError fieldError = exception.getBindingResult().getFieldError();
        String message = fieldError != null && fieldError.getDefaultMessage() != null
                ? fieldError.getDefaultMessage()
                : "Dữ liệu không hợp lệ";
        log.warn("Lỗi validation [errorCode=VALIDATION_FAILED]: {}", fieldErrors);
        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .code(ErrorCode.VALIDATION_FAILED.getCode())
                .errorCode(ErrorCode.VALIDATION_FAILED.name())
                .message(message)
                .fieldErrors(fieldErrors.isEmpty() ? null : fieldErrors)
                .requestId(RequestCorrelationFilter.currentRequestId())
                .build();
        return ResponseEntity.badRequest().body(response);
    }

    /** Lỗi có sẵn HTTP status. */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiResponse<Void>> handleResponseStatusException(
            ResponseStatusException exception) {
        RequestCorrelationFilter.populateUserIdFromSecurityContext();
        String message = exception.getReason() != null
                ? exception.getReason()
                : exception.getMessage();
        int status = exception.getStatusCode().value();
        log.warn("ResponseStatusException [status={}]: {}", status, message);
        return ResponseEntity.status(exception.getStatusCode())
                .body(ApiResponse.<Void>builder()
                        .code(status)
                        .errorCode("HTTP_" + status)
                        .message(message)
                        .requestId(RequestCorrelationFilter.currentRequestId())
                        .build());
    }

    /** Đường dẫn không tồn tại → 404. */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNoResourceFound(NoResourceFoundException exception) {
        RequestCorrelationFilter.populateUserIdFromSecurityContext();
        log.debug("Endpoint không tồn tại: {}", exception.getResourcePath());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.<Void>builder()
                        .code(HttpStatus.NOT_FOUND.value())
                        .errorCode("NOT_FOUND")
                        .message("API endpoint not found.")
                        .requestId(RequestCorrelationFilter.currentRequestId())
                        .build());
    }

    /** Tránh cố serialize JSON vào SSE stream (text/event-stream). */
    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<Void> handleNotAcceptable(
            HttpMediaTypeNotAcceptableException exception, HttpServletRequest request, HttpServletResponse response) {
        RequestCorrelationFilter.populateUserIdFromSecurityContext();
        if (isSseRequest(request, response)) {
            log.debug("Không thể thương lượng media type trên SSE stream: {}", exception.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).build();
        }
        log.warn("Media type không được hỗ trợ: {}", exception.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).build();
    }

    /** Client ngắt kết nối giữa chừng (SSE) — bỏ qua. */
    @ExceptionHandler(AsyncRequestNotUsableException.class)
    public ResponseEntity<Void> handleClientDisconnected(AsyncRequestNotUsableException exception) {
        log.debug("Client đã ngắt request bất đồng bộ: {}", exception.getMessage());
        return null;
    }

    /** Lỗi không lường trước → 500, ghi log đầy đủ ở server và không rò rỉ chi tiết nội bộ về FE. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnhandledException(
            Exception exception, HttpServletRequest request, HttpServletResponse response) {
        RequestCorrelationFilter.populateUserIdFromSecurityContext();
        if (isStreamingOrCommitted(response) || isSseRequest(request, response)) {
            if (isClientAbort(exception)) {
                log.debug("Client ngắt kết nối streaming [errorCode=SSE_CONNECTION_CLOSED]: {}", exception.getMessage());
            } else {
                log.warn("Lỗi trên SSE/response đã commit [errorCode=SSE_CONNECTION_FAILED]: {}", exception.getMessage());
            }
            return null;
        }

        log.error("Lỗi hệ thống chưa được xử lý [errorCode=INTERNAL_SERVER_ERROR]", exception);
        ErrorCode errorCode = ErrorCode.INTERNAL_SERVER_ERROR;
        ApiResponse<Void> body = ApiResponse.<Void>builder()
                .code(errorCode.getCode())
                .errorCode(errorCode.name())
                .message(errorCode.getMessage())
                .requestId(RequestCorrelationFilter.currentRequestId())
                .build();
        return ResponseEntity.status(errorCode.getStatusCode()).body(body);
    }

    private static Throwable rootCause(Throwable throwable) {
        Throwable root = throwable;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        return root;
    }

    private boolean isSseRequest(HttpServletRequest request, HttpServletResponse response) {
        if (response != null && response.getContentType() != null
                && response.getContentType().startsWith(MediaType.TEXT_EVENT_STREAM_VALUE)) {
            return true;
        }
        if (request == null) return false;
        String accept = request.getHeader("Accept");
        String uri = request.getRequestURI();
        return (accept != null && accept.contains(MediaType.TEXT_EVENT_STREAM_VALUE))
                || (uri != null && uri.endsWith("/notifications/stream"));
    }

    private boolean isStreamingOrCommitted(HttpServletResponse response) {
        if (response == null) return false;
        String contentType = response.getContentType();
        return response.isCommitted()
                || (contentType != null && contentType.startsWith(MediaType.TEXT_EVENT_STREAM_VALUE));
    }

    private boolean isClientAbort(Throwable exception) {
        for (Throwable current = exception; current != null; current = current.getCause()) {
            if (current instanceof IOException) return true;
            if (current.getCause() == current) break;
        }
        return false;
    }
}
