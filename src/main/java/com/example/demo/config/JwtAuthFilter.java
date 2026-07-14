package com.example.demo.config;

import com.example.demo.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Tuần 2 — Bài 6: JWT Auth Filter
 *
 * Chạy TRƯỚC mọi request, đọc Authorization header, parse JWT và
 * set SecurityContext — để @PreAuthorize biết user hiện tại là ai.
 *
 * Nếu không set SecurityContext thì @PreAuthorize không biết role
 * → luôn trả 403 dù đúng role.
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtAuthFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        // Không có token → bỏ qua, để SecurityConfig xử lý tiếp
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        // Token không hợp lệ → bỏ qua (endpoint public vẫn chạy bình thường)
        if (!jwtUtil.hopLe(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Chỉ cho phép accessToken — không cho refreshToken truy cập API
        String type = jwtUtil.layClaims(token).get("type", String.class);
        if (!"access".equals(type)) {
            filterChain.doFilter(request, response);
            return;
        }

        String username = jwtUtil.layUsername(token);
        String role     = jwtUtil.layRole(token); // "ADMIN", "USER", "MANAGER"

        // Spring Security convention: hasRole('ADMIN') kiểm tra authority "ROLE_ADMIN"
        // Nên cần thêm prefix "ROLE_" vào trước role từ token
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + role);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(username, null, List.of(authority));

        // Set vào SecurityContext — @PreAuthorize sẽ đọc từ đây
        SecurityContextHolder.getContext().setAuthentication(authentication);

        filterChain.doFilter(request, response);
    }
}
