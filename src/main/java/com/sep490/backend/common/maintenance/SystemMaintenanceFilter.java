package com.sep490.backend.common.maintenance;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.common.dto.ApiResponse;
import com.sep490.backend.common.exception.ErrorCode;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

/**
 * Bộ lọc request: khi đang bảo trì thì chặn người dùng thường (trả 503), admin vẫn dùng được.
 */
@Component
@RequiredArgsConstructor
public class SystemMaintenanceFilter extends OncePerRequestFilter {
    private static final Set<String> PUBLIC_EXACT = Set.of(
            "/api/system/maintenance", "/api/csrf", "/api/login", "/api/logout", "/error");
    private final SystemMaintenanceService maintenance;
    private final ObjectMapper objectMapper;

    /** Kiểm tra từng request. */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        if (!maintenance.isEnabled() || isExempt(request)) {
            chain.doFilter(request, response);
            return;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean backOffice = authentication != null && authentication.isAuthenticated()
                && authentication.getAuthorities().stream()
                .anyMatch(authority -> maintenance.isAllowedRole(authority.getAuthority()));
        if (backOffice) {
            chain.doFilter(request, response);
            return;
        }

        response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        var status = maintenance.status();
        objectMapper.writeValue(response.getWriter(), ApiResponse.error(
                ErrorCode.SYSTEM_MAINTENANCE.getCode(), status.getMaintenanceNotice() != null
                        ? status.getMaintenanceNotice()
                        : ErrorCode.SYSTEM_MAINTENANCE.getMessage()));
    }

    private boolean isExempt(HttpServletRequest request) {
        String path = request.getRequestURI();
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) return true;
        if (PUBLIC_EXACT.contains(path)) return true;
        // Identity must be established before login/refresh can enforce the role policy.
        return path.startsWith("/api/auth/") || path.startsWith("/v3/api-docs/")
                || path.startsWith("/swagger-ui/");
    }
}
