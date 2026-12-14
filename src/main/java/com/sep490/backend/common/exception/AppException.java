package com.sep490.backend.common.exception;

import lombok.Getter;

/**
 * Lỗi nghiệp vụ chung, mang theo ErrorCode (mã lỗi + HTTP status).
 */
@Getter
public class AppException extends RuntimeException {

    private final ErrorCode errorCode;

    public AppException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }
}
