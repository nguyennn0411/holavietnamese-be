package com.sep490.backend.common.maintenance;

import com.sep490.backend.common.exception.AppException;
import com.sep490.backend.common.exception.ErrorCode;
import com.sep490.backend.common.maintenance.MaintenanceStatusResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Set;

/**
 * Quản lý chế độ bảo trì (có cache ngắn hạn).
 */
@Service
@RequiredArgsConstructor
public class SystemMaintenanceService {
    public static final String MODE_KEY = "SYSTEM_MAINTENANCE_MODE";
    public static final String NOTICE_KEY = "MAINTENANCE_NOTICE";
    private static final Set<String> ALLOWED_ROLES = Set.of("ADMIN", "CONTENT_CREATOR");
    private static final Duration CACHE_TTL = Duration.ofSeconds(5);

    private final MaintenanceSettingReader settings;
    private volatile Snapshot snapshot = new Snapshot(false, null, Instant.EPOCH);

    /** Trạng thái bảo trì hiện tại. */
    public MaintenanceStatusResponse status() {
        Snapshot current = current();
        return MaintenanceStatusResponse.builder()
                .maintenanceMode(current.enabled())
                .maintenanceNotice(current.enabled() ? current.notice() : null)
                .build();
    }

    public boolean isEnabled() {
        return current().enabled();
    }

    /** Vai trò này có được dùng hệ thống khi bảo trì không. */
    public boolean isAllowedRole(String role) {
        if (role == null) return false;
        return ALLOWED_ROLES.contains(role.replaceFirst("^ROLE_", "").trim().toUpperCase(Locale.ROOT));
    }

    public void requireAllowedRole(String role) {
        if (isEnabled() && !isAllowedRole(role)) throw new AppException(ErrorCode.SYSTEM_MAINTENANCE);
    }

    public void requirePublicAccess() {
        if (isEnabled()) throw new AppException(ErrorCode.SYSTEM_MAINTENANCE);
    }

    /** Kiểm tra giá trị cài đặt bảo trì hợp lệ. */
    public void validateSetting(String key, String value) {
        if (!MODE_KEY.equalsIgnoreCase(key)) return;
        String normalized = value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
        if (!normalized.equals("true") && !normalized.equals("false")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "SYSTEM_MAINTENANCE_MODE must be true or false.");
        }
    }

    /** Xóa cache để đọc lại cài đặt. */
    public void invalidate() {
        snapshot = new Snapshot(snapshot.enabled(), snapshot.notice(), Instant.EPOCH);
    }

    private Snapshot current() {
        Snapshot cached = snapshot;
        if (cached.loadedAt().plus(CACHE_TTL).isAfter(Instant.now())) return cached;
        synchronized (this) {
            cached = snapshot;
            if (cached.loadedAt().plus(CACHE_TTL).isAfter(Instant.now())) return cached;
            String rawMode = settings.findValue(MODE_KEY).orElse("false");
            boolean enabled = "true".equalsIgnoreCase(rawMode == null ? "" : rawMode.trim());
            String notice = settings.findValue(NOTICE_KEY)
                    .filter(value -> !value.isBlank()).orElse(null);
            snapshot = new Snapshot(enabled, notice, Instant.now());
            return snapshot;
        }
    }

    private record Snapshot(boolean enabled, String notice, Instant loadedAt) {}
}
