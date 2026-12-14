/**
 * Đăng ký interceptor chặn dùng AI khi người học đang làm bài kiểm tra.
 */
package com.sep490.backend.modules.ai.config;

import com.sep490.backend.common.security.LearnerPrincipal;
import com.sep490.backend.modules.ai.service.AiTestGuardService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Blocks every learner AI endpoint (/api/ai/**) from the moment a quiz attempt or path assessment
 * starts until it is submitted or left. Only /api/ai/status stays open so the UI can show why.
 * The thrown AppException becomes HTTP 409 (AI_BLOCKED_DURING_TEST) through the global handler.
 */
@Configuration
@RequiredArgsConstructor
public class AiTestGuardWebConfig implements WebMvcConfigurer {

    private final AiTestGuardService testGuard;

    /** Gắn interceptor vào các đường dẫn AI. */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
                    @Override
                    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
                        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) return true;
                        var auth = SecurityContextHolder.getContext().getAuthentication();
                        if (auth != null && auth.getPrincipal() instanceof LearnerPrincipal principal) {
                            testGuard.assertNotInActiveTest(principal.id());
                        }
                        return true;
                    }
                })
                .addPathPatterns("/api/ai/**")
                .excludePathPatterns("/api/ai/status");
    }
}
