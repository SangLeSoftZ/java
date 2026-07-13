package com.example.demo.service;

import com.example.demo.dto.TaskRequest;
import com.example.demo.entity.Task;

import java.util.List;

public interface TaskService {
    List<Task> getAll();
    Task getById(Long id);
    Task create(TaskRequest dto);
    Task update(Long id, TaskRequest dto);
    void delete(Long id);
}
