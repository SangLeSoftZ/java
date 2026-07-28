package com.example.demo.controller;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Tuần 3 — Bài 7+8: OAuth2 Google Controller
 *
 * Luồng:
 *   1. User truy cập /oauth2/authorization/google → Spring redirect sang Google
 *   2. User đăng nhập Google, đồng ý cấp quyền
 *   3. Google redirect về /login/oauth2/code/google (Spring tự xử lý)
 *   4. Spring set OAuth2User vào SecurityContext
 *   5. Gọi /api/oauth2/thong-tin → lấy thông tin từ Google
 *   6. Gọi /api/oauth2/token → nhận JWT của app để dùng cho các API khác
 *
 * @AuthenticationPrincipal OAuth2User:
 *   Spring tự inject thông tin user Google vào đây sau khi đăng nhập thành công
 *   Tương tự cách JWT filter inject user vào SecurityContext ở Tuần 1
 */
@Tag(name = "OAuth2", description = "Đăng nhập bằng Google")
@RestController
@RequestMapping("/api/oauth2")
public class OAuth2Controller {

    private final UserRepository userRepository;
    private final JwtUtil        jwtUtil;

    public OAuth2Controller(UserRepository userRepository, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.jwtUtil        = jwtUtil;
    }

    // ── Bài 7: Lấy thông tin từ Google ───────────────────────────────
    // Gọi sau khi đã đăng nhập Google thành công
    // Spring tự inject OAuth2User từ SecurityContext
    @Operation(
        summary     = "Lấy thông tin từ Google sau khi đăng nhập",
        description = "Phải đăng nhập Google trước tại: /oauth2/authorization/google"
    )
    @GetMapping("/thong-tin")
    public ResponseEntity<?> layThongTin(
            @AuthenticationPrincipal OAuth2User oauth2User) {

        if (oauth2User == null) {
            return ResponseEntity.status(401).body(Map.of(
                "error",    "Chưa đăng nhập Google",
                "huongDan", "Truy cập /oauth2/authorization/google để đăng nhập"
            ));
        }

        Map<String, Object> result = new HashMap<>();
        result.put("email",      oauth2User.getAttribute("email"));
        result.put("ten",        oauth2User.getAttribute("name"));
        result.put("anhDaiDien", oauth2User.getAttribute("picture"));
        result.put("googleId",   oauth2User.getAttribute("sub"));

        return ResponseEntity.ok(result);
    }

    // ── Bài 8: Tích hợp OAuth2 + JWT tự viết ─────────────────────────
    // Sau khi đăng nhập Google, tạo/tìm User trong DB và phát JWT của app
    // Flutter nhận JWT này dùng cho tất cả API khác — không cần biết là OAuth2
    @Operation(
        summary     = "Lấy JWT của app sau khi đăng nhập Google",
        description = "Tìm hoặc tạo User từ email Google, phát JWT app để dùng cho /api/tasks..."
    )
    @GetMapping("/token")
    public ResponseEntity<?> layToken(
            @AuthenticationPrincipal OAuth2User oauth2User) {

        if (oauth2User == null) {
            return ResponseEntity.status(401).body(Map.of(
                "error", "Chưa đăng nhập Google"
            ));
        }

        String email = oauth2User.getAttribute("email");
        String ten   = oauth2User.getAttribute("name");

        // Tìm User theo email — nếu chưa có thì tạo mới (auto-register)
        User user = userRepository.findByEmail(email)
                .orElseGet(() -> {
                    // Tạo username từ email (bỏ phần @gmail.com)
                    String username = email.split("@")[0];
                    User newUser = User.builder()
                            .username(username)
                            .password("OAUTH2_USER") // không dùng password — login qua Google
                            .email(email)
                            .role("USER")
                            .active(true)
                            .build();
                    User saved = userRepository.save(newUser);
                    System.out.println("=== [OAuth2] Tạo user mới từ Google: " + email);
                    return saved;
                });

        // Phát JWT của app — y hệt luồng đăng nhập thường
        String accessToken  = jwtUtil.taoAccessToken(user.getUsername(), user.getRole());
        String refreshToken = jwtUtil.taoRefreshToken(user.getUsername());

        Map<String, Object> result = new HashMap<>();
        result.put("accessToken",  accessToken);
        result.put("refreshToken", refreshToken);
        result.put("username",     user.getUsername());
        result.put("email",        user.getEmail());
        result.put("role",         user.getRole());
        result.put("message",      "Đăng nhập Google thành công — dùng accessToken cho các API khác");

        return ResponseEntity.ok(result);
    }
}
