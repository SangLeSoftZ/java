package com.example.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Tuần 3 — Bài 7: Expose file upload qua URL
 *
 * Ánh xạ URL "/uploads/**" → thư mục thật "uploads/" trên disk.
 * File lưu ở: uploads/tasks/uuid.jpg
 * Truy cập qua: http://localhost:9090/uploads/tasks/uuid.jpg
 *
 * Flutter dùng: Image.network(baseUrl + task.duongDanFile)
 */
@Configuration
public class StaticResourceConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // "file:uploads/" = thư mục relative từ nơi chạy app
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:uploads/");
    }
}
