package com.example.demo.config;

import java.util.List;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.example.demo.entity.Task;
import com.example.demo.entity.User;
import com.example.demo.repository.TaskRepository;
import com.example.demo.repository.UserRepository;

/**
 * Chỉ chạy khi profile "hoc".
 * Seed users (BCrypt) + gán nguoiTao cho tasks (demo N+1).
 *
 * @DependsOn("dataSourceScriptDatabaseInitializer") — đảm bảo schema.sql
 * đã chạy xong (bảng đã tồn tại) trước khi DataInitializer seed data.
 */
@Configuration
@Profile("hoc")
public class DataInitializer {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Bean
    @Order(1)
    @DependsOn("dataSourceScriptDatabaseInitializer")
    public ApplicationRunner seedData(UserRepository userRepository,
                                      TaskRepository taskRepository) {
        return args -> {
            // ── Seed users ────────────────────────────────────────────
            if (userRepository.count() == 0) {
                String hash = encoder.encode("123456");

                userRepository.save(User.builder()
                        .username("admin").password(hash)
                        .email("admin@softz.com").role("ADMIN").active(true).build());

                userRepository.save(User.builder()
                        .username("user1").password(hash)
                        .email("user1@softz.com").role("USER").active(true).build());

                userRepository.save(User.builder()
                        .username("manager").password(hash)
                        .email("manager@softz.com").role("MANAGER").active(true).build());

                System.out.println("=== DataInitializer: Đã seed 3 user mẫu ===");
            }

            // ── Gán nguoiTao cho tasks ────────────────────────────────
            userRepository.findByUsername("admin").ifPresent(admin -> {
                List<Task> tasks = taskRepository.findAll();
                tasks.stream()
                     .filter(t -> t.getNguoiTao() == null)
                     .forEach(t -> {
                         t.setNguoiTao(admin);
                         taskRepository.save(t);
                     });
                if (!tasks.isEmpty()) {
                    System.out.println("=== DataInitializer: Đã gán nguoiTao=admin cho "
                            + tasks.size() + " tasks ===");
                }
            });
        };
    }
}
