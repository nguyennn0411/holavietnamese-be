package com.sep490.backend.common.maintenance;

import java.util.Optional;

/**
 * Đọc cài đặt bảo trì từ CSDL.
 */
public interface MaintenanceSettingReader {
    Optional<String> findValue(String key);
}
