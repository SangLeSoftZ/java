package com.example.demo.controller;

import com.example.demo.entity.Task;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.TaskRepository;
import com.example.demo.service.FileStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

/**
 * Tuần 3 — Bài 7: File Upload Controller
 *
 * @RequestParam("file") MultipartFile file — KHÁC @RequestBody:
 *   @RequestBody  → JSON thuần, Spring parse thành object Java
 *   @RequestParam → multipart/form-data, mỗi "part" ánh xạ riêng
 *                   file được bọc vào MultipartFile tự động
 *
 * Test bằng Swagger: chọn file từ form-data
 * Test bằng Postman: Body → form-data → key "file" type File
 */
@Tag(name = "Task File", description = "Upload và quản lý file đính kèm cho Task")
@RestController
@RequestMapping("/api/tasks")
public class TaskFileController {

    private final FileStorageService fileStorageService;
    private final TaskRepository     taskRepository;

    public TaskFileController(FileStorageService fileStorageService,
                              TaskRepository taskRepository) {
        this.fileStorageService = fileStorageService;
        this.taskRepository     = taskRepository;
    }

    // ── Bài 7: Upload file đính kèm cho Task ─────────────────────────
    // POST /api/tasks/{id}/upload
    // multipart/form-data: field "file" = file cần upload
    @Operation(
        summary     = "Upload file đính kèm cho Task",
        description = "Content-Type: multipart/form-data | field: file | max: 10MB"
    )
    @PostMapping(value = "/{id}/upload", consumes = "multipart/form-data")
    public ResponseEntity<?> uploadFile(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {

        // Kiểm tra file có rỗng không
        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "File rỗng, không thể upload"));
        }

        // Kiểm tra Task tồn tại
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", id));

        // Xóa file cũ nếu có (tránh rác trên disk)
        if (task.getDuongDanFile() != null) {
            fileStorageService.xoaFile(task.getDuongDanFile());
        }

        // Lưu file mới — tên UUID, tránh trùng lặp và path traversal
        String duongDan = fileStorageService.luuFile(file);

        // Cập nhật đường dẫn vào Task
        task.setDuongDanFile(duongDan);
        taskRepository.save(task);

        Map<String, Object> result = new HashMap<>();
        result.put("taskId",      task.getId());
        result.put("tieuDe",      task.getTieuDe());
        result.put("duongDanFile", duongDan);
        result.put("tenFileGoc",  file.getOriginalFilename());
        result.put("kichThuoc",   file.getSize() + " bytes");
        result.put("urlXem",      "http://localhost:9090" + duongDan);

        return ResponseEntity.ok(result);
    }

    // ── Xóa file đính kèm ─────────────────────────────────────────────
    @Operation(summary = "Xóa file đính kèm của Task")
    @DeleteMapping("/{id}/file")
    public ResponseEntity<?> xoaFile(@PathVariable Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", id));

        if (task.getDuongDanFile() == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Task này chưa có file đính kèm"));
        }

        fileStorageService.xoaFile(task.getDuongDanFile());
        task.setDuongDanFile(null);
        taskRepository.save(task);

        return ResponseEntity.ok(Map.of("message", "Đã xóa file đính kèm"));
    }
}
