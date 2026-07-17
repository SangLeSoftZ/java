package com.example.demo.websocket;

import com.example.demo.entity.Task;
import com.example.demo.event.TaskCreatedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Tuần 3 — Bài 6: WebSocket Notifier
 *
 * Lắng nghe TaskCreatedEvent (đã có từ Tuần 3 Ngày 1)
 * → broadcast Task mới tới TẤT CẢ client đang subscribe /topic/tasks
 *
 * TaskService không biết class này tồn tại — đúng nguyên tắc tách rời.
 * Muốn bỏ real-time → xóa class này, TaskService không cần sửa.
 */
@Component
public class TaskWebSocketNotifier {

    private final SimpMessagingTemplate messagingTemplate;

    public TaskWebSocketNotifier(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    // Bài 6: Lắng nghe TaskCreatedEvent → broadcast qua /topic/tasks
    // @Async: không chặn luồng chính — WebSocket push chạy ngầm
    @EventListener
    @Async
    public void khiTaskDuocTao(TaskCreatedEvent event) {
        Task task = event.getTask();

        System.out.println("=== [WebSocket] Broadcast Task mới"
            + " | id=" + task.getId()
            + " | tiêu đề=" + task.getTieuDe()
            + " | tới /topic/tasks"
            + " | thread=" + Thread.currentThread().getName());

        // Gửi Task object → Spring tự serialize thành JSON
        messagingTemplate.convertAndSend("/topic/tasks", task);
    }
}
