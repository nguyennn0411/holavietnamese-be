package com.sep490.backend.modules.auth.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.web.csrf.CsrfToken;
/**
 * API xem thông tin phiên đăng nhập hiện tại.
 */
@RestController
public class SessionController {
    /** Trả thông tin người dùng hiện tại. */
    @GetMapping("/api/me/session")
    public Map<String, Object> current(@org.springframework.security.core.annotation.AuthenticationPrincipal com.sep490.backend.common.security.LearnerPrincipal user) {
        return Map.of("id", user.id(), "email", user.email(), "role", user.role());
    }
    @GetMapping("/api/csrf") public Map<String, String> csrf(CsrfToken token) { return Map.of("token", token.getToken(), "headerName", token.getHeaderName()); }
}
