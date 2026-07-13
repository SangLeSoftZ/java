package com.example.demo.jwt.service.impl;

import java.util.Optional;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.jwt.dto.RegisterRequest;
import com.example.demo.jwt.entity.User;
import com.example.demo.jwt.repository.UserRepository;
import com.example.demo.jwt.service.UserService;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository        userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Optional<User> timTheoUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    public boolean kiemTraPassword(String rawPassword, String hashedPassword) {
        return passwordEncoder.matches(rawPassword.trim(), hashedPassword.trim());
    }

    @Override
    public User dangKy(RegisterRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new IllegalArgumentException(
                "Username '" + request.getUsername() + "' đã được sử dụng"
            );
        }

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .role("USER")
                .active(true)
                .build();

        return userRepository.save(user);
    }
}
