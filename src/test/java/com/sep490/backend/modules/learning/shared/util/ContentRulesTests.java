package com.sep490.backend.modules.learning.shared.util;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sep490.backend.common.exception.ContentException;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Kiểm thử quy tắc kiểm tra dữ liệu nội dung học tập.
 * Loại kiểm thử: Unit Test; bao gồm URL media, giá trị enum và thứ tự ID.
 */
class ContentRulesTests {
  // Trường hợp: URL HTTPS, đường dẫn media nội bộ hoặc giá trị rỗng.
  // Mong đợi: Quy tắc URL chấp nhận các giá trị này.
  @Test
  void acceptsHttpAndStoredMediaUrls() {
    ContentRules.url("https://cdn.test/image.png");
    ContentRules.url("/media/image.png");
    ContentRules.url(null);
  }

  // Trường hợp: URL sử dụng lược đồ javascript không an toàn.
  // Mong đợi: Ném ContentException với thông báo giới hạn loại URL.
  @Test
  void rejectsUnsafeMediaScheme() {
    assertThatThrownBy(() -> ContentRules.url("javascript:alert(1)"))
        .isInstanceOf(ContentException.class)
        .hasMessageContaining("http(s) or /media/");
  }

  // Trường hợp: Giá trị BEGINNER nằm ngoài tập A1, A2 được hỗ trợ.
  // Mong đợi: Ném ContentException báo giá trị không hợp lệ.
  @Test
  void rejectsUnsupportedEnumValue() {
    assertThatThrownBy(() -> ContentRules.member("BEGINNER", Set.of("A1", "A2")))
        .isInstanceOf(ContentException.class)
        .hasMessageContaining("Unsupported value");
  }

  // Trường hợp: Danh sách ID đúng tập phần tử và danh sách có ID lặp.
  // Mong đợi: Chấp nhận danh sách đầu, từ chối danh sách lặp bằng ContentException.
  @Test
  void reorderRequiresEveryCurrentIdExactlyOnce() {
    ContentRules.exactOrder(List.of(3L, 1L, 2L), List.of(1L, 2L, 3L));
    assertThatThrownBy(() -> ContentRules.exactOrder(List.of(1L, 1L, 2L), List.of(1L, 2L, 3L)))
        .isInstanceOf(ContentException.class)
        .hasMessageContaining("exactly once");
  }
}
