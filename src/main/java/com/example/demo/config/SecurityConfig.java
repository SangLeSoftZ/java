package com.example.demo.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // Bật @PreAuthorize — THIẾU dòng này thì annotation không có tác dụng!
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Các endpoint public — không cần token
                .requestMatchers(
                    "/api/auth/**",       // login, register, refresh
                    "/api/tasks/**",      // Task CRUD + search
                    "/api/articles/**",   // BaiViet CRUD
                    "/api/profile",       // xem profile
                    "/swagger-ui/**",     // Swagger UI
                    "/v3/api-docs/**",    // OpenAPI docs
                    "/h2-console/**"      // H2 Console (profile hoc)
                ).permitAll()
                // Chỉ /api/admin/** cần token + role kiểm tra bởi @PreAuthorize
                .anyRequest().authenticated()
            )
            // REST API dùng JWT — không cần session
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .csrf(csrf -> csrf.disable())
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
            // Thêm JwtAuthFilter TRƯỚC UsernamePasswordAuthenticationFilter
            // để SecurityContext được set trước khi @PreAuthorize chạy
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // Tuần 2 — Bài 5: Spring Boot 4 không tự tạo CacheManager
    // Phải khai báo thủ công — ConcurrentMapCacheManager lưu trong RAM, không cần Redis
    @Bean
    public CacheManager cacheManager() {
        return new ConcurrentMapCacheManager("tasks", "taskById");
    }
}
