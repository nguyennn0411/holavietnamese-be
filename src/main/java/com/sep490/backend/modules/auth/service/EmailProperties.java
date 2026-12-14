package com.sep490.backend.modules.auth.service;

import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Cấu hình email (người gửi, bật/tắt…).
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.mail")
public class EmailProperties {

    public static final String DEFAULT_SUPPORT_EMAIL = "support@holavietnamese.online";

    private boolean enabled = false;
    private String senderName = "HolaVietnamese";
    private String supportEmail = DEFAULT_SUPPORT_EMAIL;
    private String logoUrl = "";
    private List<String> allowedLinkHosts = List.of();
}
