package com.sep490.backend;


import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Điểm khởi động ứng dụng Spring Boot HolaVietnamese.
 */
@SpringBootApplication
@EnableScheduling
public class BackendApplication {

    /** Hàm main: chạy ứng dụng. */
    public static void main(String[] args) {
        new SpringApplicationBuilder(BackendApplication.class)
                .run(args);
    }
}
