package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.List;

import com.example.demo.dto.TaskRequest;
import com.example.demo.entity.Task;

public interface TaskService {
    List<Task> getAll();
    Task getById(Long id);
    Task create(TaskRequest dto);
    Task update(Long id, TaskRequest dto);
    void delete(Long id);

    // Bài 6: tìm kiếm theo nhiều điều kiện kết hợp động
    List<Task> timKiem(String tuKhoa, String trangThai,
                       LocalDateTime tuNgay, LocalDateTime denNgay);
}
