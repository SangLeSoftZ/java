package com.example.demo.service.impl;

import com.example.demo.dto.TaskRequest;
import com.example.demo.entity.Task;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.TaskRepository;
import com.example.demo.service.TaskService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskServiceImpl implements TaskService {

    private final TaskRepository repository;

    public TaskServiceImpl(TaskRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Task> getAll() {
        return repository.findAll();
    }

    @Override
    public Task getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", id));
    }

    @Override
    public Task create(TaskRequest dto) {
        if (repository.existsByTieuDe(dto.getTieuDe())) {
            throw new BusinessException("tieuDe", dto.getTieuDe(),
                    "Task với tiêu đề '" + dto.getTieuDe() + "' đã tồn tại");
        }

        Task task = new Task(dto.getTieuDe(), dto.getMoTa());
        if (dto.getTrangThai() != null && !dto.getTrangThai().isBlank()) {
            task.setTrangThai(dto.getTrangThai());
        }
        return repository.save(task);
    }

    @Override
    public Task update(Long id, TaskRequest dto) {
        Task task = getById(id);

        boolean tieuDeThayDoi = !task.getTieuDe().equals(dto.getTieuDe());
        if (tieuDeThayDoi && repository.existsByTieuDe(dto.getTieuDe())) {
            throw new BusinessException("tieuDe", dto.getTieuDe(),
                    "Task với tiêu đề '" + dto.getTieuDe() + "' đã tồn tại");
        }

        task.setTieuDe(dto.getTieuDe());
        task.setMoTa(dto.getMoTa());
        if (dto.getTrangThai() != null && !dto.getTrangThai().isBlank()) {
            task.setTrangThai(dto.getTrangThai());
        }
        return repository.save(task);
    }

    @Override
    public void delete(Long id) {
        getById(id);
        repository.deleteById(id);
    }
}
