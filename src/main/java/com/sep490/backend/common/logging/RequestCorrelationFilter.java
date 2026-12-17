package com.sep490.backend.common.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Gắn Request ID (X-Request-Id) và ngữ cảnh HTTP/User vào MDC cho toàn bộ vòng đời request (kể cả async/SSE).
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestCorrelationFilter extends OncePerRequestFilter {

    public static final String REQUEST_ID_HEADER = "X-Request-Id";
    public static final String MDC_REQUEST_ID = "requestId";
    public static final String MDC_HTTP_METHOD = "httpMethod";
    public static final String MDC_ENDPOINT = "endpoint";
    public static final String MDC_USER_ID = "userId";

    @Override
    protected boolean shouldNotFilterAsyncDispatch() {
        return false;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {
        String requestId = resolveRequestId(request);
        MDC.put(MDC_REQUEST_ID, requestId);
        MDC.put(MDC_HTTP_METHOD, request.getMethod());
        // Log URI only (never query string) so SSE ?token=... or OTP query params are never leaked.
        MDC.put(MDC_ENDPOINT, request.getRequestURI());
        if (!response.containsHeader(REQUEST_ID_HEADER)) {
            response.setHeader(REQUEST_ID_HEADER, requestId);
        }

        try {
            populateUserIdFromSecurityContext();
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove(MDC_REQUEST_ID);
            MDC.remove(MDC_HTTP_METHOD);
            MDC.remove(MDC_ENDPOINT);
            MDC.remove(MDC_USER_ID);
        }
    }

    public static String currentRequestId() {
        return MDC.get(MDC_REQUEST_ID);
    }

    public static void populateUserIdFromSecurityContext() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return;
        }
        if (auth.getPrincipal() instanceof Jwt jwt) {
            Object uid = jwt.getClaim("userId");
            if (uid != null) {
                MDC.put(MDC_USER_ID, String.valueOf(uid));
                return;
            }
        }
        if (auth.getName() != null && !auth.getName().isBlank()) {
            MDC.put(MDC_USER_ID, auth.getName());
        }
    }

    private static String resolveRequestId(HttpServletRequest request) {
        String incoming = request.getHeader(REQUEST_ID_HEADER);
        if (incoming != null) {
            String trimmed = incoming.trim();
            if (!trimmed.isEmpty() && trimmed.length() <= 64 && trimmed.matches("[A-Za-z0-9_-]+")) {
                return trimmed;
            }
        }
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }
}
