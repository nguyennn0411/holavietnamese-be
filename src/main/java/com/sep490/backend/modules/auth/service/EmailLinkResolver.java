/**
 * Tạo đường dẫn trong email (trang chủ, liên kết thông báo, logo, email hỗ trợ).
 */
package com.sep490.backend.modules.auth.service;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * Resolves and validates safe navigation and brand-asset URLs for outbound emails.
 * Only internal application routes or approved HTTPS destinations are emitted as clickable CTAs.
 */
@Component
@Slf4j
public class EmailLinkResolver {

    static final String DEFAULT_LOCAL_FRONTEND_URL = "http://localhost:5173";
    static final String DEFAULT_PRODUCTION_FRONTEND_URL = "https://holavietnamese.online";
    private static final String DEFAULT_PRODUCTION_LOGO_URL =
            "https://holavietnamese.online/design/hola-vietnamese-logo.png";
    private static final Set<String> BUILTIN_ALLOWED_HOSTS = Set.of(
            "holavietnamese.online",
            "www.holavietnamese.online");

    private final URI baseOriginUri;
    private final String normalizedBaseOrigin;
    private final EmailProperties properties;
    private final Set<String> allowedHosts;
    private final String configuredSupportEmail;

    @Autowired
    public EmailLinkResolver(
            @Value("${app.frontend-origin:http://localhost:5173}") String frontendOrigin,
            @Value("${app.frontend-url:}") String appFrontendUrl,
            @Value("${app.support-email:}") String appSupportEmail,
            @Value("${server.servlet.session.cookie.secure:false}") boolean sessionCookieSecure,
            EmailProperties properties,
            Environment environment) {
        this.properties = properties == null ? new EmailProperties() : properties;
        boolean productionRuntime = isProductionRuntime(environment, sessionCookieSecure);
        String candidate = selectConfiguredOrigin(appFrontendUrl, frontendOrigin, productionRuntime);
        URI parsed = parseOrigin(candidate);
        if (productionRuntime && (parsed == null || isLocalOriginUri(parsed))) {
            log.warn("Production runtime detected while email base origin was [{}]; forcing {}",
                    candidate, DEFAULT_PRODUCTION_FRONTEND_URL);
            parsed = parseOrigin(DEFAULT_PRODUCTION_FRONTEND_URL);
        }
        this.baseOriginUri = parsed;
        this.normalizedBaseOrigin = this.baseOriginUri == null
                ? ""
                : formatOrigin(this.baseOriginUri);
        this.allowedHosts = buildAllowedHosts(this.baseOriginUri, this.properties);
        this.configuredSupportEmail = sanitizeSupportEmail(selectConfiguredSupportEmail(appSupportEmail, this.properties));
    }

    public EmailLinkResolver(
            String frontendOrigin,
            String appFrontendUrl,
            boolean sessionCookieSecure,
            EmailProperties properties,
            Environment environment) {
        this(frontendOrigin, appFrontendUrl, "", sessionCookieSecure, properties, environment);
    }

    public EmailLinkResolver(String frontendOrigin, EmailProperties properties) {
        this(frontendOrigin, "", "", false, properties, null);
    }

    public EmailLinkResolver(String frontendOrigin) {
        this(frontendOrigin, new EmailProperties());
    }

    public Optional<String> homeUrl() {
        return normalizedBaseOrigin.isEmpty() ? Optional.empty() : Optional.of(normalizedBaseOrigin);
    }

    /** Đổi liên kết thông báo thành URL đầy đủ của FE. */
    public Optional<String> resolveNotificationUrl(String rawLinkUrl) {
        if (rawLinkUrl == null || rawLinkUrl.isBlank()) {
            return Optional.empty();
        }
        String trimmed = rawLinkUrl.trim();
        if (hasUnsafeCharacters(trimmed)) {
            return Optional.empty();
        }

        if (trimmed.startsWith("/")) {
            if (trimmed.startsWith("//") || trimmed.startsWith("/\\") || normalizedBaseOrigin.isEmpty()) {
                return Optional.empty();
            }
            return parseValidatedUri(normalizedBaseOrigin + trimmed).map(URI::toASCIIString);
        }

        return parseValidatedUri(trimmed)
                .filter(this::isAllowedAbsoluteUri)
                .map(URI::toASCIIString);
    }

    public String resolveLogoUrl() {
        String configuredLogo = properties.getLogoUrl();
        if (configuredLogo != null && !configuredLogo.isBlank()) {
            String trimmed = configuredLogo.trim();
            if (!hasUnsafeCharacters(trimmed)) {
                Optional<URI> parsed = parseValidatedUri(trimmed)
                        .filter(uri -> "https".equalsIgnoreCase(uri.getScheme()));
                if (parsed.isPresent()) {
                    return parsed.get().toASCIIString();
                }
            }
        }
        if (baseOriginUri != null && "https".equalsIgnoreCase(baseOriginUri.getScheme())) {
            return normalizedBaseOrigin + "/design/hola-vietnamese-logo.png";
        }
        return DEFAULT_PRODUCTION_LOGO_URL;
    }

    public String supportEmail() {
        return configuredSupportEmail;
    }

    private static String selectConfiguredSupportEmail(String appSupportEmail, EmailProperties properties) {
        String propsEmail = properties == null || properties.getSupportEmail() == null
                ? ""
                : properties.getSupportEmail().trim();
        if (!propsEmail.isBlank() && !EmailProperties.DEFAULT_SUPPORT_EMAIL.equalsIgnoreCase(propsEmail)) {
            return propsEmail;
        }
        if (appSupportEmail != null && !appSupportEmail.isBlank()) {
            return appSupportEmail.trim();
        }
        return propsEmail.isBlank() ? EmailProperties.DEFAULT_SUPPORT_EMAIL : propsEmail;
    }

    private static String sanitizeSupportEmail(String rawEmail) {
        if (rawEmail == null || rawEmail.isBlank()) {
            return EmailProperties.DEFAULT_SUPPORT_EMAIL;
        }
        String sanitized = rawEmail.trim();
        return hasUnsafeCharacters(sanitized) || !sanitized.contains("@")
                ? EmailProperties.DEFAULT_SUPPORT_EMAIL
                : sanitized;
    }

    /** Đang chạy ở môi trường dev không. */
    public boolean isLocalDevelopmentOrigin() {
        return isLocalOriginUri(baseOriginUri);
    }

    static boolean isProductionRuntime(Environment environment, boolean sessionCookieSecure) {
        if (sessionCookieSecure) {
            return true;
        }
        if (environment != null) {
            for (String profile : environment.getActiveProfiles()) {
                if ("prod".equalsIgnoreCase(profile) || "production".equalsIgnoreCase(profile)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static String selectConfiguredOrigin(
            String appFrontendUrl, String frontendOrigin, boolean productionRuntime) {
        if (appFrontendUrl != null && !appFrontendUrl.isBlank()) {
            return appFrontendUrl.trim();
        }
        if (frontendOrigin != null && !frontendOrigin.isBlank()) {
            return frontendOrigin.trim();
        }
        return productionRuntime ? DEFAULT_PRODUCTION_FRONTEND_URL : DEFAULT_LOCAL_FRONTEND_URL;
    }

    private static boolean isLocalOriginUri(URI uri) {
        if (uri == null || uri.getHost() == null) {
            return false;
        }
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        return "localhost".equals(host) || "127.0.0.1".equals(host);
    }

    private boolean isAllowedAbsoluteUri(URI uri) {
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
        String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
        if (host.isBlank() || uri.getRawUserInfo() != null) {
            return false;
        }
        if ("https".equals(scheme)) {
            return allowedHosts.contains(host);
        }
        if ("http".equals(scheme) && baseOriginUri != null && "http".equalsIgnoreCase(baseOriginUri.getScheme())) {
            return host.equalsIgnoreCase(baseOriginUri.getHost())
                    && effectivePort(uri) == effectivePort(baseOriginUri)
                    && ("localhost".equals(host) || "127.0.0.1".equals(host));
        }
        return false;
    }

    private static URI parseOrigin(String origin) {
        if (origin == null || origin.isBlank() || hasUnsafeCharacters(origin.trim())) {
            return null;
        }
        try {
            URI uri = new URI(origin.trim());
            String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
            if ((!"http".equals(scheme) && !"https".equals(scheme))
                    || uri.getHost() == null
                    || uri.getHost().isBlank()
                    || uri.getRawUserInfo() != null) {
                return null;
            }
            return uri;
        } catch (URISyntaxException ignored) {
            return null;
        }
    }

    private static Optional<URI> parseValidatedUri(String value) {
        try {
            URI uri = new URI(value);
            if (uri.getScheme() == null || uri.getHost() == null || uri.getHost().isBlank()) {
                return Optional.empty();
            }
            if (uri.getRawUserInfo() != null) {
                return Optional.empty();
            }
            return Optional.of(uri);
        } catch (URISyntaxException ignored) {
            return Optional.empty();
        }
    }

    private static String formatOrigin(URI uri) {
        StringBuilder sb = new StringBuilder();
        sb.append(uri.getScheme().toLowerCase(Locale.ROOT))
                .append("://")
                .append(uri.getHost().toLowerCase(Locale.ROOT));
        if (uri.getPort() > 0) {
            sb.append(':').append(uri.getPort());
        }
        return sb.toString();
    }

    private static int effectivePort(URI uri) {
        if (uri.getPort() > 0) {
            return uri.getPort();
        }
        return "https".equalsIgnoreCase(uri.getScheme()) ? 443 : 80;
    }

    private static Set<String> buildAllowedHosts(URI baseOriginUri, EmailProperties properties) {
        Set<String> hosts = new LinkedHashSet<>(BUILTIN_ALLOWED_HOSTS);
        if (baseOriginUri != null && baseOriginUri.getHost() != null) {
            hosts.add(baseOriginUri.getHost().toLowerCase(Locale.ROOT));
        }
        if (properties.getAllowedLinkHosts() != null) {
            for (String host : properties.getAllowedLinkHosts()) {
                if (host != null && !host.isBlank() && !hasUnsafeCharacters(host.trim())) {
                    hosts.add(host.trim().toLowerCase(Locale.ROOT));
                }
            }
        }
        return Set.copyOf(hosts);
    }

    private static boolean hasUnsafeCharacters(String value) {
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch <= 0x20 || ch == 0x7F || ch == '<' || ch == '>' || ch == '"'
                    || ch == '\'' || ch == '`' || ch == '\\') {
                return true;
            }
        }
        String lower = value.toLowerCase(Locale.ROOT);
        return lower.startsWith("javascript:")
                || lower.startsWith("data:")
                || lower.startsWith("vbscript:")
                || lower.startsWith("file:");
    }
}
