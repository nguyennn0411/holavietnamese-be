package com.sep490.backend;


import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Kiểm thử khả năng khởi tạo Spring Boot ApplicationContext.
 * Loại kiểm thử: Integration Test; xác nhận cấu hình ứng dụng tải thành công.
 */
@SpringBootTest
class BackendApplicationTests {

    // Trường hợp: Khởi động toàn bộ ApplicationContext của Backend.
    // Mong đợi: Context tải thành công, không ném ngoại lệ.
    @Test
    void contextLoads() {
    }
}
