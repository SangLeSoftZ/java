package com.example.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * Tuần 3 — Bài 5: WebSocket + STOMP Config
 *
 * STOMP (Simple Text Oriented Messaging Protocol) — giao thức nhắn tin
 * chạy trên WebSocket, giống như HTTP nhưng cho kết nối 2 chiều liên tục.
 *
 * 2 loại kênh:
 *   /topic/... → server broadcast tới TẤT CẢ client đang subscribe
 *   /app/...   → client gửi lên server để xử lý (@MessageMapping)
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Endpoint không có SockJS — dùng cho Postman và Flutter stomp_dart_client
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*");

        // Endpoint có SockJS fallback — dùng cho browser test
        registry.addEndpoint("/ws-sockjs")
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // /topic → SimpleBroker: server push tới client
        // /queue → cho private message (1 user cụ thể)
        registry.enableSimpleBroker("/topic", "/queue");

        // /app → prefix cho @MessageMapping (client gửi lên server)
        registry.setApplicationDestinationPrefixes("/app");
    }
}
