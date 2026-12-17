package com.sep490.backend.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

/**
 * Danh sách mã lỗi của hệ thống (mã, thông báo, HTTP status).
 */
@Getter
public enum ErrorCode {
    // === General ===
    UNCATEGORIZED_EXCEPTION(9999, "Lỗi hệ thống, vui lòng thử lại sau", HttpStatus.INTERNAL_SERVER_ERROR),
    INTERNAL_SERVER_ERROR(9999, "Lỗi hệ thống, vui lòng thử lại sau", HttpStatus.INTERNAL_SERVER_ERROR),
    VALIDATION_FAILED(9998, "Dữ liệu không hợp lệ", HttpStatus.BAD_REQUEST),
    DATABASE_CONNECTION_FAILED(9001, "Không thể kết nối cơ sở dữ liệu, vui lòng thử lại sau", HttpStatus.SERVICE_UNAVAILABLE),
    DATABASE_CONSTRAINT_VIOLATION(9002, "Dữ liệu bị trùng lặp hoặc xung đột với bản ghi liên quan", HttpStatus.CONFLICT),
    EXTERNAL_SERVICE_UNAVAILABLE(9003, "Dịch vụ bên ngoài tạm thời không khả dụng, vui lòng thử lại sau", HttpStatus.SERVICE_UNAVAILABLE),

    // === Auth (1xxx) ===
    UNAUTHENTICATED(1001, "Chưa đăng nhập hoặc phiên đăng nhập không hợp lệ", HttpStatus.UNAUTHORIZED),
    INVALID_CREDENTIALS(1016, "Tài khoản hoặc mật khẩu không đúng", HttpStatus.UNAUTHORIZED),
    JWT_EXPIRED(1017, "Phiên đăng nhập đã hết hạn, vui lòng làm mới hoặc đăng nhập lại", HttpStatus.UNAUTHORIZED),
    JWT_INVALID(1018, "Token xác thực không hợp lệ", HttpStatus.UNAUTHORIZED),
    REFRESH_TOKEN_EXPIRED(1019, "Phiên làm mới đã hết hạn, vui lòng đăng nhập lại", HttpStatus.UNAUTHORIZED),
    TOKEN_REFRESH_FAILED(1020, "Không thể làm mới phiên đăng nhập", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED(1002, "Bạn không có quyền truy cập", HttpStatus.FORBIDDEN),
    ACCESS_DENIED(1022, "Bạn không có quyền truy cập", HttpStatus.FORBIDDEN),
    USER_NOT_EXISTED(1003, "Người dùng không tồn tại", HttpStatus.NOT_FOUND),
    USER_DEACTIVATED(1004, "Tài khoản đã bị vô hiệu hóa", HttpStatus.FORBIDDEN),
    ACCOUNT_DISABLED(1021, "Tài khoản đã bị vô hiệu hóa", HttpStatus.FORBIDDEN),
    USERNAME_EXISTED(1005, "Tên đăng nhập đã được sử dụng", HttpStatus.CONFLICT),
    EMAIL_EXISTED(1006, "Email đã được sử dụng", HttpStatus.CONFLICT),
    INVALID_PASSWORD_LENGTH(1007, "Mật khẩu phải từ 8 đến 128 ký tự", HttpStatus.BAD_REQUEST),
    INVALID_PASSWORD_FORMAT(1008, "Mật khẩu không hợp lệ", HttpStatus.BAD_REQUEST),
    PASSWORD_CONTAINS_USER_INFO(1013, "Mật khẩu không được chứa tên đăng nhập hoặc email", HttpStatus.BAD_REQUEST),
    LAST_ACTIVE_ADMIN(1015, "Không thể vô hiệu hóa quản trị viên đang hoạt động cuối cùng", HttpStatus.BAD_REQUEST),
    PASSWORD_TOO_COMMON(1014, "Mật khẩu quá phổ biến hoặc dễ đoán. Vui lòng chọn mật khẩu an toàn hơn", HttpStatus.BAD_REQUEST),
    ROLE_NOT_FOUND(1009, "Vai trò không tồn tại trong hệ thống", HttpStatus.BAD_REQUEST),
    INVALID_FULL_NAME(1010, "Họ và tên không hợp lệ", HttpStatus.BAD_REQUEST),
    INVALID_EMAIL(1011, "Email không hợp lệ", HttpStatus.BAD_REQUEST),
    EMAIL_NOT_VERIFIED(1012, "Email chưa được xác minh", HttpStatus.FORBIDDEN),
    INVALID_GOOGLE_TOKEN(1001, "Google token không hợp lệ hoặc đã hết hạn", HttpStatus.UNAUTHORIZED),

    // === OTP / Forgot Password (2xxx) ===
    TOO_MANY_OTP_REQUESTS(2001, "Quá nhiều yêu cầu OTP. Vui lòng thử lại sau.", HttpStatus.TOO_MANY_REQUESTS),
    INVALID_OTP(2002, "Mã OTP không hợp lệ hoặc đã hết hạn", HttpStatus.BAD_REQUEST),
    EMAIL_NOT_FOUND(2003, "Email không tìm thấy trong hệ thống", HttpStatus.NOT_FOUND),
    PASSWORD_SAME_AS_CURRENT(2004, "Mật khẩu mới không được trùng với mật khẩu hiện tại", HttpStatus.BAD_REQUEST),
    MAIL_DELIVERY_FAILED(2005, "Không thể gửi email OTP. Vui lòng thử lại sau.", HttpStatus.SERVICE_UNAVAILABLE),
    AI_QUOTA_EXCEEDED(3001, "Bạn đã đạt giới hạn số phiên hội thoại AI trong ngày (BR-24)", HttpStatus.TOO_MANY_REQUESTS),
    AI_RATE_LIMIT_EXCEEDED(3002, "Tần suất gửi tin nhắn quá nhanh. Vui lòng thử lại sau.", HttpStatus.TOO_MANY_REQUESTS),
    AI_TURN_LIMIT_EXCEEDED(3003, "Phiên hội thoại đã đạt số lượt trao đổi tối đa.", HttpStatus.BAD_REQUEST),
    AI_UNAVAILABLE(3004, "AI hiện không thể xử lý từ vựng. Vui lòng thử lại sau.", HttpStatus.SERVICE_UNAVAILABLE),
    AI_BLOCKED_DURING_TEST(3005, "Bạn không thể sử dụng Hola AI khi đang làm bài kiểm tra.", HttpStatus.CONFLICT),
    AI_TEST_QUESTION_BLOCKED(3006, "Không thể tra cứu trực tiếp câu hỏi thuộc bài kiểm tra bạn chưa vượt qua.", HttpStatus.CONFLICT),
    ROLEPLAY_NOT_COMPLETED(3007, "Bạn cần thực hành và hoàn thành tất cả mục tiêu hội thoại trước khi kết thúc kịch bản.", HttpStatus.BAD_REQUEST),

    // === Gamification (4xxx) ===
    INSUFFICIENT_XP(4001, "Bạn không đủ điểm XP để thực hiện thao tác này", HttpStatus.BAD_REQUEST),
    STREAK_FREEZE_MAX_REACHED(4002, "Bạn đã đạt số lượng Đóng Băng Chuỗi tối đa (tối đa 2)", HttpStatus.BAD_REQUEST),

    // === Notification (5xxx) ===
    NOTIFICATION_NOT_FOUND(5001, "Thông báo không tồn tại hoặc không thuộc về bạn", HttpStatus.NOT_FOUND),
    NOTIFICATION_REALTIME_UNAVAILABLE(5002, "Kênh thông báo realtime đang tạm tắt", HttpStatus.SERVICE_UNAVAILABLE),
    NOTIFICATION_CONNECTION_LIMIT_REACHED(5003, "Đã đạt số kết nối thông báo tối đa cho tài khoản này", HttpStatus.TOO_MANY_REQUESTS),
    INVALID_NOTIFICATION_REQUEST(5004, "Dữ liệu yêu cầu thông báo không hợp lệ", HttpStatus.BAD_REQUEST),
    SSE_AUTH_FAILED(5005, "Xác thực kết nối thông báo thất bại", HttpStatus.UNAUTHORIZED),
    SSE_CONNECTION_CLOSED(5006, "Kết nối thông báo đã đóng", HttpStatus.OK),
    SSE_CONNECTION_FAILED(5007, "Không thể thiết lập kết nối thông báo realtime", HttpStatus.SERVICE_UNAVAILABLE),
    SYSTEM_MAINTENANCE(6001, "Hệ thống đang được bảo trì. Vui lòng thử lại sau.", HttpStatus.SERVICE_UNAVAILABLE),

    // === Onboarding & Learning Path & Quiz & Import (7xxx) ===
    ONBOARDING_SAVE_FAILED(7001, "Không thể lưu tiến độ làm quen", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_PLACEMENT_RESULT(7002, "Kết quả kiểm tra đầu vào không hợp lệ", HttpStatus.BAD_REQUEST),
    PREFERENCES_SAVE_FAILED(7003, "Không thể lưu tùy chọn học tập", HttpStatus.INTERNAL_SERVER_ERROR),
    LEARNING_PATH_NOT_FOUND(7101, "Không tìm thấy lộ trình học", HttpStatus.NOT_FOUND),
    LEARNING_PATH_APPLY_FAILED(7102, "Không thể áp dụng lộ trình học", HttpStatus.BAD_REQUEST),
    PATH_ASSESSMENT_REQUIRED(7103, "Bạn cần hoàn thành bài đánh giá lộ trình trước", HttpStatus.CONFLICT),
    LEVEL_ADVANCE_FAILED(7104, "Không thể nâng cấp trình độ lộ trình", HttpStatus.BAD_REQUEST),
    ACTIVE_PATH_CHANGED(7105, "Lộ trình học hiện tại đã thay đổi, vui lòng tải lại trang", HttpStatus.CONFLICT),
    QUIZ_NOT_FOUND(7201, "Không tìm thấy bài kiểm tra", HttpStatus.NOT_FOUND),
    QUIZ_LOCKED(7202, "Bài kiểm tra hiện đang bị khóa", HttpStatus.FORBIDDEN),
    QUIZ_ATTEMPT_EXPIRED(7203, "Thời gian làm bài kiểm tra đã hết", HttpStatus.CONFLICT),
    QUIZ_ALREADY_SUBMITTED(7204, "Bài kiểm tra này đã được nộp", HttpStatus.CONFLICT),
    QUIZ_SUBMISSION_FAILED(7205, "Không thể nộp bài kiểm tra", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_WORKBOOK(7301, "Tệp Excel khóa học không hợp lệ", HttpStatus.BAD_REQUEST),
    COURSE_IMPORT_FAILED(7302, "Nhập khóa học thất bại", HttpStatus.INTERNAL_SERVER_ERROR),
    MEDIA_DOWNLOAD_FAILED(7303, "Không thể tải tệp media cho khóa học", HttpStatus.BAD_GATEWAY),
    MEDIA_VALIDATION_FAILED(7304, "Tệp media không đạt kiểm tra hợp lệ", HttpStatus.BAD_REQUEST),
    UNSUPPORTED_MEDIA_LICENSE(7305, "Giấy phép media không được hỗ trợ", HttpStatus.BAD_REQUEST),
    MEDIA_AUTHOR_MISSING(7306, "Thiếu thông tin tác giả cho tệp media", HttpStatus.BAD_REQUEST),
    ;

    ErrorCode(int code, String message, HttpStatusCode statusCode) {
        this.code = code;
        this.message = message;
        this.statusCode = statusCode;
    }

    private final int code;
    private final String message;
    private final HttpStatusCode statusCode;
}
