package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableCaching    // Tuần 2 — Bài 5: bật cache
@EnableAsync      // Tuần 2+3: bật @Async — chạy trên thread riêng
@EnableScheduling // Tuần 3 — Bài 6: bật @Scheduled — chạy tác vụ định kỳ
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}
