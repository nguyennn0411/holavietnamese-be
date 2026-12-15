package com.sep490.backend.common.exception;

import com.sep490.backend.common.dto.ApiResponse;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;

/**
 * Bắt mọi exception ném ra từ controller và đổi thành ApiResponse lỗi gửi về FE
 * (người dùng thấy thông báo, không lộ stack trace).
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    public record ContentError(String code, String message, int status) {}
    @ExceptionHandler(com.sep490.backend.common.exception.ContentException.class)
    ResponseEntity<ContentError> content(com.sep490.backend.common.exception.ContentException e) {
        return ResponseEntity.status(e.status).body(new ContentError(e.code,e.getMessage(),e.status.value()));
    }

    /** Lỗi học tập (LearningException) → 404/409/403/400 kèm thông báo. */
    @ExceptionHandler(LearningException.class)
    public ResponseEntity<?> handleLearningException(LearningException e) {
        HttpStatus status = switch (e.kind()) {
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case CONFLICT -> HttpStatus.CONFLICT;
            case FORBIDDEN -> HttpStatus.FORBIDDEN;
            case INVALID -> HttpStatus.BAD_REQUEST;
        };
        if (e.code() != null) {
            return ResponseEntity.status(status)
                    .body(new ContentError(e.code(), e.getMessage(), status.value()));
        }
        return ResponseEntity.status(status)
                .body(ApiResponse.error(status.value(), e.getMessage()));
    }

    /** Vi phạm ràng buộc CSDL (trùng dữ liệu…). */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataIntegrityViolation(DataIntegrityViolationException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiResponse.error(409, "This record already exists or conflicts with related data. Refresh and try again."));
    }

    // --- Auth & General Exception Handlers ---

    /** Request sai định dạng (JSON hỏng, thiếu tham số). */
    @ExceptionHandler({org.springframework.http.converter.HttpMessageNotReadableException.class,
            org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class, java.time.format.DateTimeParseException.class})
    public ResponseEntity<ApiResponse<Void>> handleMalformedRequest(Exception exception) {
        return ResponseEntity.badRequest()
                .body(ApiResponse.error(400, "Dữ liệu yêu cầu không đúng định dạng"));
    }

    /** Chưa đăng nhập / token không hợp lệ → 401. */
    @ExceptionHandler(org.springframework.security.core.AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthentication(
            org.springframework.security.core.AuthenticationException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error(ErrorCode.UNAUTHENTICATED.getCode(),
                        ErrorCode.UNAUTHENTICATED.getMessage()));
    }

    /** Không đủ quyền → 403. */
    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(
            org.springframework.security.access.AccessDeniedException exception) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error(ErrorCode.UNAUTHORIZED.getCode(),
                        ErrorCode.UNAUTHORIZED.getMessage()));
    }

    /** Lỗi nghiệp vụ AppException. */
    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiResponse<Void>> handleAppException(AppException exception) {
        ErrorCode errorCode = exception.getErrorCode();
        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .code(errorCode.getCode())
                .message(errorCode.getMessage())
                .build();
        return ResponseEntity.status(errorCode.getStatusCode()).body(response);
    }

    /** Dữ liệu không qua kiểm tra (@Valid). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(
            MethodArgumentNotValidException exception) {
        FieldError fieldError = exception.getBindingResult().getFieldError();
        String message = fieldError != null && fieldError.getDefaultMessage() != null
                ? fieldError.getDefaultMessage()
                : "Dữ liệu không hợp lệ";
        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .code(9998)
                .message(message)
                .build();
        return ResponseEntity.badRequest().body(response);
    }

    /** Lỗi có sẵn HTTP status. */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiResponse<Void>> handleResponseStatusException(
            ResponseStatusException exception) {
        String message = exception.getReason() != null
                ? exception.getReason()
                : exception.getMessage();
        return ResponseEntity.status(exception.getStatusCode())
                .body(ApiResponse.error(exception.getStatusCode().value(), message));
    }

    /** Đường dẫn không tồn tại → 404. */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNoResourceFound(NoResourceFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(HttpStatus.NOT_FOUND.value(), "API endpoint not found."));
    }

    /** Client ngắt kết nối giữa chừng (SSE) — bỏ qua. */
    @ExceptionHandler(AsyncRequestNotUsableException.class)
    public ResponseEntity<Void> handleClientDisconnected(AsyncRequestNotUsableException exception) {
        log.debug("Client đã ngắt request bất đồng bộ: {}", exception.getMessage());
        return null;
    }

    /** Lỗi không lường trước → 500, chỉ ghi log ở server. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnhandledException(
            Exception exception, HttpServletResponse response) {
        if (isStreamingOrCommitted(response)) {
            if (isClientAbort(exception)) {
                log.debug("Client ngắt streaming: {}", exception.getMessage());
            } else {
                log.error("Lỗi trên response đã commit, không thể trả body", exception);
            }
            return null;
        }

        log.error("Unhandled exception", exception);
        Throwable root = exception;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        String detail = root.getMessage();
        String message = (detail != null && !detail.isBlank())
                ? ErrorCode.UNCATEGORIZED_EXCEPTION.getMessage() + ": " + detail
                : ErrorCode.UNCATEGORIZED_EXCEPTION.getMessage();

        ApiResponse<Void> body = ApiResponse.<Void>builder()
                .code(ErrorCode.UNCATEGORIZED_EXCEPTION.getCode())
                .message(message)
                .build();
        return ResponseEntity.status(ErrorCode.UNCATEGORIZED_EXCEPTION.getStatusCode()).body(body);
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
