package com.example.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * BÀI 4 — CORS Configuration
 *
 * CORS (Cross-Origin Resource Sharing):
 *   - Trình duyệt chặn request từ domain/port khác theo mặc định
 *   - Flutter Native (Android/iOS) KHÔNG bị chặn — chỉ Flutter Web mới bị
 *   - Cấu hình này cho phép mọi origin gọi tới /api/** (chỉ dùng lúc dev)
 *
 * PRODUCTION: thay allowedOrigins("*") bằng domain thật:
 *   .allowedOrigins("https://app-cua-ban.com")
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                // DEV: cho phép mọi origin — KHÔNG dùng ở production
                .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                // Cache preflight response 1 giờ — giảm số lần gửi OPTIONS request
                .maxAge(3600);
    }
}
