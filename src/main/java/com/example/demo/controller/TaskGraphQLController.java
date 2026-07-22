package com.example.demo.controller;

import com.example.demo.entity.Task;
import com.example.demo.repository.TaskRepository;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Map;

/**
 * Tuần 3 — Bài 6+7: GraphQL Controller
 *
 * LƯU Ý quan trọng:
 *   - Dùng @Controller, KHÔNG phải @RestController
 *   - Tên method PHẢI khớp tên field trong "type Query" của schema.graphqls
 *   - @QueryMapping = xử lý GraphQL query (tương đương @GetMapping bên REST)
 *   - @Argument = ánh xạ tham số từ GraphQL query vào Java
 *
 * Khác REST:
 *   - Không cần nhiều DTO/endpoint cho từng nhu cầu hiển thị
 *   - Spring tự serialize chỉ field client yêu cầu
 *   - Dù Java trả về Task đầy đủ, field không được hỏi sẽ không có trong response
 */
@Controller
public class TaskGraphQLController {

    private final TaskRepository taskRepository;

    public TaskGraphQLController(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    // ── Bài 6: tatCaTasks ─────────────────────────────────────────────
    // Tên method = tên field trong type Query của schema
    // Client query: { tatCaTasks { tieuDe trangThai } } → chỉ trả 2 field đó
    @QueryMapping
    public List<Task> tatCaTasks() {
        return taskRepository.findAll();
    }

    // ── Bài 6: taskTheoId ─────────────────────────────────────────────
    // @Argument ánh xạ tham số "id" từ GraphQL query vào Long id
    // Client query: { taskTheoId(id: "1") { tieuDe moTa } }
    @QueryMapping
    public Task taskTheoId(@Argument Long id) {
        return taskRepository.findById(id).orElse(null);
    }

    // ── Bài 7: thongKeTask ────────────────────────────────────────────
    // Trả về Map — Spring GraphQL tự map sang type ThongKe trong schema
    // Mở rộng schema không ảnh hưởng 2 query cũ ở trên — đây là điểm mạnh GraphQL
    @QueryMapping
    public Map<String, Integer> thongKeTask() {
        List<Task> tatCa = taskRepository.findAll();

        int tongSo      = tatCa.size();
        int hoanThanh   = (int) tatCa.stream().filter(t -> "HOAN_THANH".equals(t.getTrangThai())).count();
        int chuaLam     = (int) tatCa.stream().filter(t -> "CHUA_LAM".equals(t.getTrangThai())).count();
        int dangLam     = (int) tatCa.stream().filter(t -> "DANG_LAM".equals(t.getTrangThai())).count();

        return Map.of(
            "tongSoTask",       tongSo,
            "soTaskHoanThanh",  hoanThanh,
            "soTaskChuaLam",    chuaLam,
            "soTaskDangLam",    dangLam
        );
    }
}
