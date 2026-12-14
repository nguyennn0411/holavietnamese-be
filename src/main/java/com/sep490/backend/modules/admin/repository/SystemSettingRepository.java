package com.sep490.backend.modules.admin.repository;

import com.sep490.backend.modules.admin.entity.SystemSetting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Truy vấn cài đặt hệ thống.
 */
@Repository
public interface SystemSettingRepository extends JpaRepository<SystemSetting, Long> {
    Optional<SystemSetting> findBySettingKey(String settingKey);
    Optional<SystemSetting> findBySettingKeyIgnoreCase(String settingKey);
}
