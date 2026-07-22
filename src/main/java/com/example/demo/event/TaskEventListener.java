package com.example.demo.event;

import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Tuần 2 — Bài 5+6+7: Task Event Listeners
 *
 * TaskService không biết class này tồn tại.
 * Thêm/bớt Listener ở đây không cần sửa TaskService — đúng nguyên tắc tách biệt trách nhiệm.
 */
@Component
public class TaskEventListener {

    // ── Bài 5: Listener 1 — Ghi log ──────────────────────────────────
    // Chạy ĐỒNG BỘ trên cùng thread với request
    // → TaskService phải chờ method này xong mới tiếp tục
    @EventListener
    public void ghiLog(TaskCreatedEvent event) {
        System.out.println("=== [EVENT - Log] Task mới được tạo"
            + " | id=" + event.getTask().getId()
            + " | tiêu đề=" + event.getTask().getTieuDe()
            + " | thread=" + Thread.currentThread().getName());
    }

    // ── Bài 6: Listener 2 — Cập nhật thống kê ────────────────────────
    // Vẫn đồng bộ — TaskService vẫn không biết listener này tồn tại
    // Nhưng cả 2 đều chạy khi tạo Task mới
    @EventListener
    public void capNhatThongKe(TaskCreatedEvent event) {
        System.out.println("=== [EVENT - ThongKe] Cập nhật số liệu"
            + " | tổng task mới hôm nay +1"
            + " | thread=" + Thread.currentThread().getName());
    }

    // ── Bài 7: Listener 3 — Gửi email (giả lập) — ASYNC ─────────────
    // @Async: chạy trên thread KHÁC → request trả về ngay, không chờ
    // Quan sát: thread name sẽ khác với 2 listener trên
    @EventListener
    @Async
    public void giamapEmailThongBao(TaskCreatedEvent event) throws InterruptedException {
        System.out.println("=== [EVENT - Email] Bắt đầu gửi email"
            + " | thread=" + Thread.currentThread().getName());

        // Giả lập gửi email mất 2 giây
        Thread.sleep(2000);

        System.out.println("=== [EVENT - Email] Đã gửi email thông báo cho admin"
            + " | task id=" + event.getTask().getId());
    }
}
