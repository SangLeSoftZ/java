package com.example.demo.service;

import com.example.demo.entity.Task;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Tuần 3 — Bài 7: @Async
 *
 * Gửi thông báo BẤT ĐỒNG BỘ — không chặn luồng xử lý request chính.
 *
 * QUAN TRỌNG: @Async chỉ hoạt động khi gọi từ CLASS KHÁC.
 * Nếu TaskServiceImpl tự gọi method @Async của chính nó (self-invocation)
 * → Spring AOP Proxy bỏ qua annotation → chạy đồng bộ như bình thường.
 * → Đây là Bài 8: tự kiểm chứng giới hạn của Spring Proxy.
 */
@Service
public class ThongBaoService {

    // ── Bài 7: Gửi thông báo sau khi tạo Task ─────────────────────────
    // @Async → chạy trên thread riêng từ thread pool của Spring
    // → TaskServiceImpl gọi hàm này xong là trả về ngay, KHÔNG chờ 2 giây
    // → Response API tạo Task trả về nhanh dù email "gửi" mất 2 giây
    @Async
    public void guiThongBaoTaoTask(Task task) {
        System.out.printf(
            "=== [Async - ThongBao] Bắt đầu gửi thông báo | task=%s | thread=%s%n",
            task.getTieuDe(),
            Thread.currentThread().getName()
        );

        try {
            // Giả lập gọi dịch vụ email bên ngoài mất 2 giây
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.printf(
            "=== [Async - ThongBao] Đã gửi thông báo cho Task: %s%n",
            task.getTieuDe()
        );
    }
}
