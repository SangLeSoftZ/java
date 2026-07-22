package com.example.demo.controller;

import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.LoginResponse;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import com.example.demo.util.JwtUtil;

import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Auth", description = "Đăng ký, đăng nhập và refresh token")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JwtUtil     jwtUtil;
    private final UserService userService;

    public AuthController(JwtUtil jwtUtil, UserService userService) {
        this.jwtUtil     = jwtUtil;
        this.userService = userService;
    }

    // ── POST /api/auth/login ──────────────────────────────────────────
    // Tuần 2: trả về cả accessToken (15 phút) + refreshToken (7 ngày)
    @Operation(summary = "Đăng nhập",
               description = "Trả về accessToken (15 phút) + refreshToken (7 ngày)")
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {

        Optional<User> userOpt = userService.timTheoUsername(request.getUsername());

        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Sai username hoặc password"));
        }

        User user = userOpt.get();

        if (!user.getActive()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Tài khoản đã bị khóa"));
        }

        if (!userService.kiemTraPassword(request.getPassword(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Sai username hoặc password"));
        }

        // Tuần 2: tạo cả 2 token
        String accessToken  = jwtUtil.taoAccessToken(user.getUsername(), user.getRole());
        String refreshToken = jwtUtil.taoRefreshToken(user.getUsername());

        return ResponseEntity.ok(new LoginResponse(
                user.getId(), user.getUsername(), user.getEmail(),
                user.getRole(), user.getActive(),
                accessToken, refreshToken));
    }

    // ── POST /api/auth/refresh ────────────────────────────────────────
    // Tuần 2: nhận refreshToken, trả về accessToken mới
    // Không cần đăng nhập lại nếu refreshToken còn hạn
    @Operation(summary = "Làm mới Access Token",
               description = "Gửi refreshToken → nhận accessToken mới. Không cần đăng nhập lại.")
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody Map<String, String> body) {

        String refreshToken = body.get("refreshToken");

        if (refreshToken == null || refreshToken.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Thiếu refreshToken trong body"));
        }

        // Bước 1: kiểm tra token hợp lệ + chưa hết hạn
        if (!jwtUtil.hopLe(refreshToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Refresh token không hợp lệ hoặc đã hết hạn"));
        }

        // Bước 2: kiểm tra đúng loại — tránh dùng accessToken vào đây
        Claims claims = jwtUtil.layClaims(refreshToken);
        if (!"refresh".equals(claims.get("type"))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Token không đúng loại — cần refreshToken"));
        }

        // Bước 3: kiểm tra user vẫn tồn tại trong DB
        String username = claims.getSubject();
        Optional<User> userOpt = userService.timTheoUsername(username);

        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "User không còn tồn tại"));
        }

        User user = userOpt.get();

        if (!user.getActive()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Tài khoản đã bị khóa"));
        }

        // Bước 4: cấp accessToken mới (refreshToken giữ nguyên)
        String accessTokenMoi = jwtUtil.taoAccessToken(user.getUsername(), user.getRole());

        return ResponseEntity.ok(Map.of(
                "accessToken", accessTokenMoi,
                "username",    user.getUsername(),
                "role",        user.getRole()
        ));
    }

    // ── POST /api/auth/register ───────────────────────────────────────
    @Operation(summary = "Đăng ký tài khoản mới")
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        try {
            User saved = userService.dangKy(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "message",  "Đăng ký thành công",
                    "id",       saved.getId(),
                    "username", saved.getUsername(),
                    "email",    saved.getEmail() != null ? saved.getEmail() : "",
                    "role",     saved.getRole()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
