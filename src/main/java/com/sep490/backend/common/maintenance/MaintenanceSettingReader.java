package com.sep490.backend.common.maintenance;

import java.util.Optional;

public interface MaintenanceSettingReader {
    Optional<String> findValue(String key);
}
