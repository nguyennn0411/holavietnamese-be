package com.sep490.backend.common.config;

import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Cấu hình Flyway (chạy migration CSDL khi khởi động).
 */
@Configuration
public class FlywayConfig {

    /** Chiến lược chạy migration: sửa lỗi lịch sử (repair) rồi migrate. */
    @Bean
    public FlywayMigrationStrategy flywayMigrationStrategy() {
        // Never repair schema history automatically. Repair is an explicit
        // operational decision because it can conceal a migration mismatch.
        return flyway -> flyway.migrate();
    }
}
