package com.example.demo.repository;

import com.example.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // SELECT * FROM users WHERE username = ? LIMIT 1
    Optional<User> findByUsername(String username);

    // OAuth2: tìm user theo email (từ Google)
    Optional<User> findByEmail(String email);
}
