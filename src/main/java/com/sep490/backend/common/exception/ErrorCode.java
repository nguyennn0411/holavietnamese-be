package com.sep490.backend.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

@Getter
public enum ErrorCode {
    // === General ===
    UNCATEGORIZED_EXCEPTION(9999, "Lỗi hệ thống, vui lòng thử lại sau", HttpStatus.INTERNAL_SERVER_ERROR),

    // === Auth (1xxx) ===
    UNAUTHENTICATED(1001, "Tài khoản hoặc mật khẩu không đúng", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED(1002, "Bạn không có quyền truy cập", HttpStatus.FORBIDDEN),
    USER_NOT_EXISTED(1003, "Người dùng không tồn tại", HttpStatus.NOT_FOUND),
    USER_DEACTIVATED(1004, "Tài khoản đã bị vô hiệu hóa", HttpStatus.FORBIDDEN),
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
    SPEECH_UNAVAILABLE(3008, "Giọng đọc tiếng Việt đang tạm ngưng. Vui lòng thử lại sau.", HttpStatus.SERVICE_UNAVAILABLE),
    SPEECH_RATE_LIMIT_EXCEEDED(3009, "Bạn bấm nghe quá nhanh. Vui lòng thử lại sau ít phút.", HttpStatus.TOO_MANY_REQUESTS),

    // === Gamification (4xxx) ===
    INSUFFICIENT_XP(4001, "Bạn không đủ điểm XP để thực hiện thao tác này", HttpStatus.BAD_REQUEST),
    STREAK_FREEZE_MAX_REACHED(4002, "Bạn đã đạt số lượng Đóng Băng Chuỗi tối đa (tối đa 2)", HttpStatus.BAD_REQUEST),

    // === Notification (5xxx) ===
    NOTIFICATION_NOT_FOUND(5001, "Thông báo không tồn tại hoặc không thuộc về bạn", HttpStatus.NOT_FOUND),
    NOTIFICATION_REALTIME_UNAVAILABLE(5002, "Kênh thông báo realtime đang tạm tắt", HttpStatus.SERVICE_UNAVAILABLE),
    NOTIFICATION_CONNECTION_LIMIT_REACHED(5003, "Đã đạt số kết nối thông báo tối đa cho tài khoản này", HttpStatus.TOO_MANY_REQUESTS),
    INVALID_NOTIFICATION_REQUEST(5004, "Dữ liệu yêu cầu thông báo không hợp lệ", HttpStatus.BAD_REQUEST),
    SYSTEM_MAINTENANCE(6001, "Hệ thống đang được bảo trì. Vui lòng thử lại sau.", HttpStatus.SERVICE_UNAVAILABLE),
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
