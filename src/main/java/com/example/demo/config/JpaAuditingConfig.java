package com.example.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Tuần 3 — Bài 7: JPA Auditing
 *
 * @EnableJpaAuditing — bật cơ chế tự động ghi ngày tạo/sửa.
 * THIẾU annotation này thì @CreatedDate/@LastModifiedDate luôn là null
 * mà không báo lỗi gì — rất dễ gây nhầm lẫn khi debug.
 */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
    // Không cần code thêm — annotation lo hết
}
