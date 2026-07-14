package com.example.demo.util;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

    private static final String SECRET = "softz-secret-key-must-be-32chars!!";

    // Tuần 2: tách thành accessToken (15 phút) + refreshToken (7 ngày)
    private static final long ACCESS_TOKEN_THOI_HAN  = 1000L * 60 * 15;          // 15 phút
    private static final long REFRESH_TOKEN_THOI_HAN = 1000L * 60 * 60 * 24 * 7; // 7 ngày

    // Giữ lại để không break code tuần 1 (ProfileController dùng)
    private static final long EXPIRATION_MS = ACCESS_TOKEN_THOI_HAN;

    private SecretKey getKey() {
        return Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
    }

    // ── Tuần 1 — giữ nguyên signature để không break ─────────────────
    public String taoToken(String username, String role) {
        return taoAccessToken(username, role);
    }

    // ── Tuần 2 — Access Token (15 phút) ──────────────────────────────
    public String taoAccessToken(String username, String role) {
        return Jwts.builder()
                .subject(username)
                .claim("role",  role)
                .claim("type",  "access")   // phân biệt với refreshToken
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + ACCESS_TOKEN_THOI_HAN))
                .signWith(getKey())
                .compact();
    }

    // ── Tuần 2 — Refresh Token (7 ngày) ──────────────────────────────
    // Không cần role vì chỉ dùng để xin accessToken mới
    public String taoRefreshToken(String username) {
        return Jwts.builder()
                .subject(username)
                .claim("type", "refresh")   // phân biệt với accessToken
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + REFRESH_TOKEN_THOI_HAN))
                .signWith(getKey())
                .compact();
    }

    // Kiểm tra token hợp lệ: chữ ký đúng + chưa hết hạn
    public boolean hopLe(String token) {
        try {
            Jwts.parser().verifyWith(getKey()).build().parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public String layUsername(String token) {
        return getClaims(token).getSubject();
    }

    public String layRole(String token) {
        return getClaims(token).get("role", String.class);
    }

    // Public để AuthController dùng khi xử lý refresh
    public Claims layClaims(String token) {
        return getClaims(token);
    }

    private Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
