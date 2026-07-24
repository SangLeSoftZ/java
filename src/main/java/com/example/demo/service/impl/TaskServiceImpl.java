package com.example.demo.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.TaskRequest;
import com.example.demo.entity.Task;
import com.example.demo.event.TaskCreatedEvent;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.TaskRepository;
import com.example.demo.service.TaskService;
import com.example.demo.service.ThongBaoService;
import com.example.demo.specification.TaskSpecification;

@Service
public class TaskServiceImpl implements TaskService {

    private final TaskRepository            repository;
    private final ApplicationEventPublisher  eventPublisher;
    private final ThongBaoService            thongBaoService; // Tuần 3 — Bài 7

    public TaskServiceImpl(TaskRepository repository,
                           ApplicationEventPublisher eventPublisher,
                           ThongBaoService thongBaoService) {
        this.repository      = repository;
        this.eventPublisher  = eventPublisher;
        this.thongBaoService = thongBaoService;
    }

    // ── Bài 5: @Cacheable ─────────────────────────────────────────────
    // Lần đầu: chạy method thật, lưu kết quả vào cache "tasks"
    // Lần sau: KHÔNG chạy method, trả thẳng từ cache — không có SQL nào
    // Quan sát log: dòng "=== [DB] getAll" chỉ in đúng 1 lần dù gọi nhiều lần
    @Override
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public List<Task> getAll() {
        System.out.println("=== [DB] getAll — đang truy vấn database...");
        return repository.findAll();
    }

    // key="#id": mỗi id có 1 ô cache riêng
    // getById(1) và getById(2) là 2 ô nhớ khác nhau, không lẫn lộn
    @Override
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public Task getById(Long id) {
        System.out.println("=== [DB] getById(" + id + ") — đang truy vấn database...");
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", id));
    }

    // ── Bài 6: @CacheEvict ────────────────────────────────────────────
    // Tạo task mới → xóa cache "tasks" để lần sau lấy lại data mới nhất
    // allEntries = true: xóa TẤT CẢ ô nhớ trong cache đó
    @Override
    @CacheEvict(value = "tasks", allEntries = true)
    public Task create(TaskRequest dto) {
        System.out.println("=== [DB] create — xóa cache 'tasks'");
        if (repository.existsByTieuDe(dto.getTieuDe())) {
            throw new BusinessException("tieuDe", dto.getTieuDe(),
                    "Task với tiêu đề '" + dto.getTieuDe() + "' đã tồn tại");
        }

        Task task = new Task(dto.getTieuDe(), dto.getMoTa());
        if (dto.getTrangThai() != null && !dto.getTrangThai().isBlank()) {
            task.setTrangThai(dto.getTrangThai());
        }
        task = repository.save(task);

        // Tuần 2: publish event (WebSocket, Email listener...)
        eventPublisher.publishEvent(new TaskCreatedEvent(task));

        // Tuần 3 — Bài 7: gọi @Async từ class khác — response trả về ngay,
        // thongBaoService.guiThongBaoTaoTask() chạy ngầm trên thread riêng
        thongBaoService.guiThongBaoTaoTask(task);

        return task;
    }

    // ── Bài 9: Optimistic Locking ─────────────────────────────────────
    // Xóa cả 2 cache: list + item cụ thể
    @Override
    @CacheEvict(value = "tasks", allEntries = true)
    public Task update(Long id, TaskRequest dto) {
        System.out.println("=== [DB] update(" + id + ") — xóa cache 'tasks' + 'taskById'");
        try {
            Task task = repository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Task", id));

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

        } catch (OptimisticLockingFailureException e) {
            // Xảy ra khi 2 người cùng sửa 1 Task — người sửa sau thua
            // Hibernate phát hiện phienBan trong DB đã thay đổi → ném exception
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Task đã bị người khác cập nhật. Vui lòng tải lại và thử lại."
            );
        }
    }

    @Override
    @CacheEvict(value = "tasks", allEntries = true)
    public void delete(Long id) {
        System.out.println("=== [DB] delete(" + id + ") — xóa cache 'tasks' + 'taskById'");
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", id));
        repository.deleteById(id);
    }

    // Specification — không cache vì kết quả thay đổi theo filter
    @Override
    public List<Task> timKiem(String tuKhoa, String trangThai,
                               LocalDateTime tuNgay, LocalDateTime denNgay) {
        Specification<Task> spec = Specification
                .where(TaskSpecification.tieuDeChua(tuKhoa))
                .and(TaskSpecification.trangThaiBang(trangThai))
                .and(TaskSpecification.taoTuNgay(tuNgay))
                .and(TaskSpecification.taoDenNgay(denNgay));

        return repository.findAll(spec);
    }
}
