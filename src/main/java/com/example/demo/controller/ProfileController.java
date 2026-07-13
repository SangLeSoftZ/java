package com.example.demo.controller;

import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import com.example.demo.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@Tag(name = "Auth", description = "Đăng ký và đăng nhập")
@RestController
@RequestMapping("/api")
public class ProfileController {

    private final JwtUtil     jwtUtil;
    private final UserService userService;

    public ProfileController(JwtUtil jwtUtil, UserService userService) {
        this.jwtUtil     = jwtUtil;
        this.userService = userService;
    }

    // GET /api/profile
    @Operation(summary = "Lấy thông tin profile",
               description = "Cần Bearer token trong header Authorization",
               security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401)
                    .body(Map.of("error", "Thiếu token. Vui lòng đăng nhập"));
        }

        String token = authHeader.substring(7);

        if (!jwtUtil.hopLe(token)) {
            return ResponseEntity.status(401)
                    .body(Map.of("error", "Token không hợp lệ hoặc đã hết hạn"));
        }

        String username = jwtUtil.layUsername(token);
        Optional<User> userOpt = userService.timTheoUsername(username);

        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404)
                    .body(Map.of("error", "Không tìm thấy user"));
        }

        User user = userOpt.get();
        return ResponseEntity.ok(Map.of(
                "id",       user.getId(),
                "username", user.getUsername(),
                "email",    user.getEmail() != null ? user.getEmail() : "",
                "role",     user.getRole(),
                "active",   user.getActive()));
    }
}
