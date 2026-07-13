package com.example.demo.jwt.service;

import java.util.Optional;

import com.example.demo.jwt.dto.RegisterRequest;
import com.example.demo.jwt.entity.User;

public interface UserService {

    Optional<User> timTheoUsername(String username);

    boolean kiemTraPassword(String rawPassword, String hashedPassword);

    // Đăng ký user mới — ném IllegalArgumentException nếu username đã tồn tại
    User dangKy(RegisterRequest request);
}
