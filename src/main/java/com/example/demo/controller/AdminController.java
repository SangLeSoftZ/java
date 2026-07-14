package com.example.demo.controller;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Tuần 2 — Bài 6: Role-based Authorization
 *
 * @PreAuthorize hoạt động được vì:
 *   1. @EnableMethodSecurity bật trong SecurityConfig
 *   2. JwtAuthFilter đã set SecurityContext trước khi request đến đây
 *
 * Thiếu 1 trong 2 → @PreAuthorize im lặng, không có tác dụng!
 */
@Tag(name = "Admin", description = "Quản trị — chỉ ADMIN mới truy cập được")
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserRepository userRepository;

    public AdminController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // ── GET /api/admin/users ──────────────────────────────────────────
    // Chỉ ADMIN — USER gọi sẽ nhận 403 Forbidden
    @Operation(
        summary     = "Lấy danh sách tất cả user [ADMIN only]",
        description = "403 nếu role không phải ADMIN",
        security    = @SecurityRequirement(name = "bearerAuth")
    )
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/users")
    public ResponseEntity<List<User>> layTatCaUser() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    // ── GET /api/admin/dashboard ──────────────────────────────────────
    // ADMIN hoặc MANAGER — USER gọi sẽ nhận 403
    @Operation(
        summary     = "Dashboard [ADMIN + MANAGER]",
        description = "403 nếu role là USER",
        security    = @SecurityRequirement(name = "bearerAuth")
    )
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @GetMapping("/dashboard")
    public ResponseEntity<?> xemDashboard(
            @AuthenticationPrincipal String username) {

        return ResponseEntity.ok(Map.of(
                "message", "Dashboard dành cho ADMIN và MANAGER",
                "user",    username != null ? username : "unknown"
        ));
    }

    // ── DELETE /api/admin/users/{id} ──────────────────────────────────
    // Chỉ ADMIN mới được xóa user
    @Operation(
        summary     = "Xóa user theo ID [ADMIN only]",
        description = "403 nếu role không phải ADMIN",
        security    = @SecurityRequirement(name = "bearerAuth")
    )
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> xoaUser(@PathVariable Long id) {
        if (!userRepository.existsById(id)) {
            return ResponseEntity.status(404)
                    .body(Map.of("error", "User không tồn tại với ID: " + id));
        }
        userRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Đã xóa user ID: " + id));
    }

    // ── GET /api/admin/me ─────────────────────────────────────────────
    // Mọi user đã đăng nhập đều xem được — demo @AuthenticationPrincipal
    @Operation(
        summary  = "Xem thông tin user hiện tại từ token [mọi role]",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/me")
    public ResponseEntity<?> xemThongTinToi(
            @AuthenticationPrincipal String username) {

        return userRepository.findByUsername(username)
                .map(u -> ResponseEntity.ok(Map.of(
                        "id",       u.getId(),
                        "username", u.getUsername(),
                        "email",    u.getEmail() != null ? u.getEmail() : "",
                        "role",     u.getRole(),
                        "active",   u.getActive()
                )))
                .orElse(ResponseEntity.status(404).build());
    }
}
