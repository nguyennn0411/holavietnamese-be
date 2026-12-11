package com.sep490.backend.modules.admin.service;

import com.sep490.backend.common.maintenance.MaintenanceSettingReader;
import com.sep490.backend.modules.admin.repository.SystemSettingRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MaintenanceSettingReaderAdapter implements MaintenanceSettingReader {
    private final SystemSettingRepository settings;

    @Override
    public Optional<String> findValue(String key) {
        return settings.findBySettingKeyIgnoreCase(key).map(setting -> setting.getSettingValue());
    }
}
