package com.example.demo.scheduler;

import com.example.demo.entity.Task;
import com.example.demo.repository.TaskRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Tuần 3 — Bài 6: @Scheduled
 *
 * Chạy tác vụ tự động theo lịch — không cần request nào kích hoạt.
 * Dùng để: quét Task quá hạn, dọn dẹp data cũ, gửi report định kỳ...
 *
 * @EnableScheduling phải có trong DemoApplication (đã thêm).
 */
@Component
public class TaskQuaHanScheduler {

    private final TaskRepository taskRepository;

    public TaskQuaHanScheduler(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    // ── Bài 6: Quét Task chưa hoàn thành để thống kê ─────────────────
    // Cron: "0 */1 * * * *" = chạy mỗi 1 phút (dễ test, không phải chờ cả ngày)
    // Production nên đổi lại: "0 0 0 * * *" = chạy 00:00:00 mỗi ngày
    //
    // Cú pháp cron: [giây] [phút] [giờ] [ngày-tháng] [tháng] [ngày-tuần]
    @Scheduled(cron = "0 */1 * * * *")
    public void quetTaskChuaHoanThanh() {
        List<Task> chuaHoanThanh = taskRepository.findAll()
                .stream()
                .filter(t -> !"HOAN_THANH".equals(t.getTrangThai()))
                .toList();

        System.out.printf(
            "=== [Scheduler] Quét định kỳ: có %d Task chưa hoàn thành | thread=%s%n",
            chuaHoanThanh.size(),
            Thread.currentThread().getName()
        );

        // Nếu có Task CHUA_LAM quá lâu, có thể tự động chuyển sang DANG_LAM...
        // Bài học chỉ demo log — logic thật thêm sau theo yêu cầu
    }

    // ── Ví dụ fixedRate: chạy mỗi 30 giây (tính từ lúc lần trước BẮT ĐẦU) ──
    // @Scheduled(fixedRate = 30000)
    // public void kiemTraHeThong() { ... }

    // ── Ví dụ fixedDelay: chờ 30 giây SAU KHI lần trước KẾT THÚC mới chạy ──
    // @Scheduled(fixedDelay = 30000)
    // public void dongBoData() { ... }
}
