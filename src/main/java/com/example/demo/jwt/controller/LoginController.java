package com.example.demo.jwt.controller;

import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.jwt.JwtUtil;
import com.example.demo.jwt.dto.LoginRequest;
import com.example.demo.jwt.dto.LoginResponse;
import com.example.demo.jwt.dto.RegisterRequest;
import com.example.demo.jwt.entity.User;
import com.example.demo.jwt.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Auth API", description = "Đăng ký và đăng nhập")
@RestController
@RequestMapping("/api/auth")
public class LoginController {

    private final JwtUtil     jwtUtil;
    private final UserService userService;

    public LoginController(JwtUtil jwtUtil, UserService userService) {
        this.jwtUtil     = jwtUtil;
        this.userService = userService;
    }

    // ── POST /api/auth/login ──────────────────────────────────────────
    // Body:  { "username": "admin", "password": "123456" }
    // 200:   { "id", "username", "email", "role", "active", "token" }
    // 400:   validation lỗi
    // 401:   sai username hoặc password
    // 403:   tài khoản bị khóa

    @Operation(summary = "Đăng nhập", description = "Trả về JWT token nếu đúng username/password")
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

        String token = jwtUtil.taoToken(user.getUsername(), user.getRole());

        return ResponseEntity.ok(new LoginResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getActive(),
                token
        ));
    }

    // ── POST /api/auth/register ───────────────────────────────────────
    // Body:  { "username": "newuser", "password": "123456", "email": "..." }
    // 201:   { "message", "id", "username", "email", "role" }
    // 409:   username đã tồn tại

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
                    "role",     saved.getRole()
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
