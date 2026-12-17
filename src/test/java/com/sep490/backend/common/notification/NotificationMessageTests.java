package com.sep490.backend.common.notification;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * Kiểm thử chọn ngôn ngữ hiển thị cho thông báo.
 * Loại kiểm thử: Unit Test; bao gồm bản dịch tiếng Anh và cơ chế dùng tiếng Việt mặc định.
 */
class NotificationMessageTests {

    // Trường hợp: Thông báo chuẩn có cả nội dung tiếng Việt và tiếng Anh.
    // Mong đợi: Chọn đúng ngôn ngữ, giữ đường dẫn và trạng thái không bắt buộc.
    @Test
    void englishTextIsUsedForEnglishAndVietnameseStaysTheDefault() {
        NotificationMessage message = NotificationMessage.standard(
                        "Đăng ký khóa học thành công", "Bạn đã đăng ký khóa học \"A2\".",
                        NotificationType.COURSE, "/learn/1")
                .withEnglish("Course enrollment successful", "You enrolled in the course \"A2\".");

        assertThat(message.titleFor(true)).isEqualTo("Course enrollment successful");
        assertThat(message.messageFor(true)).isEqualTo("You enrolled in the course \"A2\".");
        assertThat(message.titleFor(false)).isEqualTo("Đăng ký khóa học thành công");
        assertThat(message.mandatory()).isFalse();
        assertThat(message.linkUrl()).isEqualTo("/learn/1");
    }

    // Trường hợp: Thông báo bắt buộc không có bản dịch tiếng Anh.
    // Mong đợi: Yêu cầu tiếng Anh vẫn nhận tiêu đề và nội dung tiếng Việt.
    @Test
    void messagesWithoutEnglishFallBackToVietnamese() {
        NotificationMessage message = NotificationMessage.mandatory(
                "Tiêu đề", "Nội dung", NotificationType.SYSTEM, null);

        assertThat(message.titleFor(true)).isEqualTo("Tiêu đề");
        assertThat(message.messageFor(true)).isEqualTo("Nội dung");
    }
}
