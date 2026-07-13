package com.example.demo.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.example.demo.jwt.entity.User;
import com.example.demo.jwt.repository.UserRepository;

/**
 * Chỉ chạy khi profile "hoc".
 * Tự hash password rồi insert vào H2 — đảm bảo BCrypt luôn đúng.
 */
@Configuration
@Profile("hoc")
public class DataInitializer {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Bean
    public ApplicationRunner seedUsers(UserRepository userRepository) {
        return args -> {
            if (userRepository.count() == 0) {
                String hash = encoder.encode("123456");

                userRepository.save(User.builder()
                        .username("admin")
                        .password(hash)
                        .email("admin@softz.com")
                        .role("ADMIN")
                        .active(true)
                        .build());

                userRepository.save(User.builder()
                        .username("user1")
                        .password(hash)
                        .email("user1@softz.com")
                        .role("USER")
                        .active(true)
                        .build());

                userRepository.save(User.builder()
                        .username("manager")
                        .password(hash)
                        .email("manager@softz.com")
                        .role("MANAGER")
                        .active(true)
                        .build());

                System.out.println("=== DataInitializer: Đã seed 3 user mẫu ===");
            }
        };
    }
}
