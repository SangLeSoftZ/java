package com.example.demo.service;

import com.example.demo.dto.RegisterRequest;
import com.example.demo.entity.User;

import java.util.Optional;

public interface UserService {

    Optional<User> timTheoUsername(String username);

    boolean kiemTraPassword(String rawPassword, String hashedPassword);

    User dangKy(RegisterRequest request);
}
