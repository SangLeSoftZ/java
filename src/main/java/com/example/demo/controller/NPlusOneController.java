package com.example.demo.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entity.Task;
import com.example.demo.repository.TaskRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Tuần 3 — Bài 7+8: N+1 Query Demo
 *
 * 2 endpoint giống nhau về kết quả nhưng khác về số câu SQL:
 *   /demo-n-plus-1  → dùng findAll() thường → N+1 queries
 *   /demo-fix       → dùng findAllWithNguoiTao() @EntityGraph → 1 query
 *
 * Quan sát log console để thấy sự khác biệt rõ ràng.
 */
@Tag(name = "N+1 Demo", description = "Demo N+1 Query Problem và cách fix bằng @EntityGraph")
@RestController
@RequestMapping("/api/demo")
public class NPlusOneController {

    private final TaskRepository taskRepository;

    public NPlusOneController(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    // ── Bài 7: CÓ N+1 — quan sát log thấy nhiều câu SELECT ──────────
    // Gọi endpoint này rồi đếm số dòng SELECT trong terminal
    @Operation(
        summary = "BÀI 7 — CÓ N+1 (quan sát log)",
        description = "Dùng findAll() + LAZY → mỗi task gọi nguoiTao tạo 1 SELECT riêng. " +
                      "3 tasks = 4 câu query trong log"
    )
    @Transactional
    @GetMapping("/n-plus-1")
    public ResponseEntity<?> demoNPlus1() {
        System.out.println("\n=== [N+1 Demo] BẮT ĐẦU — CÓ N+1 ===");

        // Dùng findAllForNPlusOne() — không cache, dùng LAZY load
        // Vì đang trong @Transactional của request, LAZY vẫn hoạt động được
        List<Task> tasks = taskRepository.findAllForNPlusOne();

        List<Map<String, Object>> result = tasks.stream().map(task -> {
            String tenNguoiTao = task.getNguoiTao() != null
                    ? task.getNguoiTao().getUsername() // ← mỗi dòng này = 1 SELECT thêm
                    : "Không có";

            Map<String, Object> item = new HashMap<>();
            item.put("id",       task.getId());
            item.put("tieuDe",   task.getTieuDe());
            item.put("nguoiTao", tenNguoiTao);
            return item;
        }).collect(Collectors.toList());

        System.out.println("=== [N+1 Demo] KẾT THÚC — đếm số SELECT trong log trên ===\n");
        return ResponseEntity.ok(result);
    }

    // ── Bài 8: ĐÃ FIX — @EntityGraph → chỉ 1 câu SELECT ────────────
    // Gọi endpoint này rồi so sánh số dòng SELECT trong terminal
    @Operation(
        summary = "BÀI 8 — ĐÃ FIX bằng @EntityGraph (quan sát log)",
        description = "Dùng @EntityGraph → JOIN FETCH → chỉ 1 câu SELECT duy nhất. " +
                      "3 tasks = 1 câu query trong log"
    )
    @GetMapping("/fix-entity-graph")
    public ResponseEntity<?> demoFix() {
        System.out.println("\n=== [N+1 Fix] BẮT ĐẦU — ĐÃ FIX bằng @EntityGraph ===");

        List<Task> tasks = taskRepository.findAllWithNguoiTao();

        List<Map<String, Object>> result = tasks.stream().map(task -> {
            String tenNguoiTao = task.getNguoiTao() != null
                    ? task.getNguoiTao().getUsername()
                    : "Không có";

            Map<String, Object> item = new HashMap<>();
            item.put("id",       task.getId());
            item.put("tieuDe",   task.getTieuDe());
            item.put("nguoiTao", tenNguoiTao);
            return item;
        }).collect(Collectors.toList());

        System.out.println("=== [N+1 Fix] KẾT THÚC — đếm số SELECT trong log trên ===\n");
        return ResponseEntity.ok(result);
    }
}
