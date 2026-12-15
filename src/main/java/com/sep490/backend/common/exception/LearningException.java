package com.sep490.backend.common.exception;

/**
 * Lỗi nghiệp vụ học tập; Kind quyết định HTTP status trả về cho người dùng.
 */
public class LearningException extends RuntimeException {
    public enum Kind { NOT_FOUND, CONFLICT, FORBIDDEN, INVALID }
    private final Kind kind;
    private final String code;
    public LearningException(Kind kind, String message) { this(kind, null, message); }
    public LearningException(Kind kind, String code, String message) { super(message); this.kind = kind; this.code = code; }
    public Kind kind() { return kind; }
    public String code() { return code; }
    public static LearningException notFound(String item) { return new LearningException(Kind.NOT_FOUND, item + " was not found."); }
}
