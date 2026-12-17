package com.sep490.backend.modules.auth.config;
import com.sep490.backend.common.exception.ErrorCode;
import com.sep490.backend.common.logging.RequestCorrelationFilter;
import com.sep490.backend.common.security.ContentPermissions;
import com.sep490.backend.common.security.JwtAuthenticationEntryPoint;
import com.sep490.backend.modules.auth.security.CustomJwtDecoder;
import com.sep490.backend.modules.auth.security.LearningJwtAuthenticationConverter;
import com.sep490.backend.common.maintenance.SystemMaintenanceFilter;
import com.sep490.backend.common.maintenance.SystemMaintenanceService;

import java.time.Clock;
import java.util.List;
import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.web.cors.*;

/**
 * Cấu hình bảo mật: đường dẫn công khai / cần đăng nhập, xác thực JWT, CORS, mã hóa mật khẩu.
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Bean Clock clock() { return Clock.systemUTC(); }
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(10); }
    @Bean SecurityFilterChain filterChain(HttpSecurity http, CustomJwtDecoder decoder,
            LearningJwtAuthenticationConverter converter, SystemMaintenanceFilter maintenanceFilter,
            SystemMaintenanceService maintenance) throws Exception {
        return http.cors(c -> {}).authorizeHttpRequests(a -> a
            .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
            .requestMatchers("/api/auth/**", "/api/users/register", "/api/login", "/error",
                "/api/system/maintenance",
                "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
            .requestMatchers(HttpMethod.GET, "/media/**", "/api/csrf", "/api/courses", "/api/courses/{id}",
                "/api/site-content", "/api/grammar", "/api/grammar/{id}", "/api/lessons/public/**", "/api/topics/public/**", "/api/notifications/stream",
                "/api/ai/scenarios", "/api/ai/scenarios/*", "/api/culture/**").permitAll()
            .requestMatchers("/api/content/courses/**", "/api/content/modules/**",
                "/api/content/lessons/**", "/api/content/activities/**",
                "/api/content/questions/**", "/api/content/quizzes/**")
                .hasRole("CONTENT_CREATOR")
            .requestMatchers("/api/content/vocabulary/**", "/api/content/regional-language/**")
                .hasAnyAuthority("ROLE_CONTENT_CREATOR", ContentPermissions.VOCABULARY_READ,
                    ContentPermissions.VOCABULARY_WRITE, ContentPermissions.VOCABULARY_IMPORT,
                    ContentPermissions.VOCABULARY_REVIEW, ContentPermissions.VOCABULARY_PUBLISH)
            .requestMatchers("/api/content/imports/**")
                .hasAnyAuthority("ROLE_CONTENT_CREATOR", ContentPermissions.VOCABULARY_IMPORT)
            .requestMatchers("/api/content/destinations/**")
                .hasAnyAuthority("ROLE_CONTENT_CREATOR", ContentPermissions.EXPLORE_READ,
                    ContentPermissions.EXPLORE_WRITE, ContentPermissions.EXPLORE_LINK_WRITE,
                    ContentPermissions.EXPLORE_REVIEW, ContentPermissions.EXPLORE_PUBLISH)
            .requestMatchers("/api/admin/culture/**", "/api/content/culture/**")
                .hasAnyAuthority("ROLE_ADMIN", "ROLE_CONTENT_CREATOR",
                    ContentPermissions.CULTURE_READ, ContentPermissions.CULTURE_WRITE,
                    ContentPermissions.CULTURE_REVIEW, ContentPermissions.CULTURE_PUBLISH)
            .requestMatchers("/api/content/**").hasRole("CONTENT_CREATOR")
            .requestMatchers("/api/admin/**").hasRole("ADMIN")
            .anyRequest().authenticated())
            // JWT clients send an explicit Authorization header; legacy session clients keep CSRF.
            .csrf(c -> c.ignoringRequestMatchers("/api/auth/**", "/api/users/register")
                .ignoringRequestMatchers(r -> r.getHeader("Authorization") != null
                    && r.getHeader("Authorization").startsWith("Bearer ")))
            .oauth2ResourceServer(o -> o.jwt(j -> j.decoder(decoder).jwtAuthenticationConverter(converter))
                .authenticationEntryPoint(new JwtAuthenticationEntryPoint()))
            .formLogin(f -> f.loginProcessingUrl("/api/login")
                .successHandler((req,res,auth) -> {
                    boolean allowed = auth.getAuthorities().stream()
                            .anyMatch(authority -> maintenance.isAllowedRole(authority.getAuthority()));
                    if (maintenance.isEnabled() && !allowed) {
                        var session = req.getSession(false);
                        if (session != null) session.invalidate();
                        error(res, 503, 6001, "System maintenance is in progress.");
                    } else {
                        res.setStatus(204);
                    }
                })
                .failureHandler((req,res,ex) -> error(res,401,ErrorCode.INVALID_CREDENTIALS.getCode(),"INVALID_CREDENTIALS",ErrorCode.INVALID_CREDENTIALS.getMessage())))
            .logout(l -> l.logoutUrl("/api/logout").logoutSuccessHandler((req,res,auth) -> res.setStatus(204)))
            .exceptionHandling(e -> e
                .authenticationEntryPoint(new JwtAuthenticationEntryPoint())
                .accessDeniedHandler((req,res,ex) -> error(res,403,ErrorCode.ACCESS_DENIED.getCode(),"ACCESS_DENIED",ErrorCode.ACCESS_DENIED.getMessage())))
            .addFilterAfter(maintenanceFilter, BearerTokenAuthenticationFilter.class)
            .build();
    }
    private static void error(jakarta.servlet.http.HttpServletResponse response,int status,int code,String message) throws java.io.IOException {
        error(response, status, code, null, message);
    }
    private static void error(jakarta.servlet.http.HttpServletResponse response,int status,int code,String errorCode,String message) throws java.io.IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        String reqId = RequestCorrelationFilter.currentRequestId();
        StringBuilder json = new StringBuilder("{\"code\":").append(code)
                .append(",\"status\":").append(status);
        if (errorCode != null) {
            json.append(",\"errorCode\":\"").append(errorCode).append('"');
        }
        if (reqId != null) {
            json.append(",\"requestId\":\"").append(reqId).append('"');
        }
        json.append(",\"message\":\"").append(message.replace("\"", "\\\"")).append("\"}");
        response.getWriter().write(json.toString());
    }
    @Bean CorsConfigurationSource corsConfigurationSource(@Value("${app.frontend-origin:http://localhost:5173}") String origin) {
        CorsConfiguration c=new CorsConfiguration();
        c.setAllowedOriginPatterns(List.of(origin,"http://localhost:5173","http://127.0.0.1:5173",
            "http://localhost:3000","https://holavietnamese.vercel.app","https://holavietnamese-*.vercel.app"));
        c.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
        c.setAllowedHeaders(List.of("Authorization","Content-Type","Accept","X-Requested-With","X-CSRF-TOKEN"));
        c.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source=new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**",c);return source;
    }
}
