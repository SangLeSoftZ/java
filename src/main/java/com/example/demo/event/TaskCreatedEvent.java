package com.example.demo.event;

import com.example.demo.entity.Task;

/**
 * Tuần 2 — Bài 5: Spring Events
 *
 * Event object — chỉ lưu dữ liệu, không có logic gì.
 * TaskService "phát" event này sau khi tạo Task thành công.
 * Các Listener "nhận" event này và tự xử lý — TaskService không biết ai nhận.
 */
public class TaskCreatedEvent {

    private final Task task;

    public TaskCreatedEvent(Task task) {
        this.task = task;
    }

    public Task getTask() {
        return task;
    }
}
