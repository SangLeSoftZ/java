package com.example.demo.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.dto.TaskRequest;
import com.example.demo.entity.Task;
import com.example.demo.service.TaskService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Task", description = "CRUD Task — demo Exception Handling & Validation")
@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    @Operation(summary = "Lấy tất cả tasks")
    @GetMapping
    public ResponseEntity<List<Task>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @Operation(summary = "Lấy task theo ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Tìm thấy"),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy",
                     content = @Content(schema = @Schema(implementation = Object.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<Task> getById(
            @Parameter(description = "ID của task") @PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @Operation(summary = "Tạo task mới")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Tạo thành công"),
        @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ"),
        @ApiResponse(responseCode = "409", description = "Tiêu đề đã tồn tại")
    })
    @PostMapping
    public ResponseEntity<Task> create(@Valid @RequestBody TaskRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto));
    }

    @Operation(summary = "Cập nhật task")
    @PutMapping("/{id}")
    public ResponseEntity<Task> update(
            @Parameter(description = "ID của task") @PathVariable Long id,
            @Valid @RequestBody TaskRequest dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @Operation(summary = "Xóa task")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID của task") @PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ── Bài 6: Tìm kiếm theo nhiều điều kiện — Specification API ─────
    // Tất cả param đều optional — truyền 0, 1, hoặc nhiều tùy ý
    //
    // Ví dụ:
    //   GET /api/tasks/search                          → tất cả task
    //   GET /api/tasks/search?tuKhoa=hoc               → lọc tiêu đề
    //   GET /api/tasks/search?trangThai=HOAN_THANH     → lọc trạng thái
    //   GET /api/tasks/search?tuKhoa=hoc&trangThai=CHUA_LAM → kết hợp
    //   GET /api/tasks/search?tuNgay=2026-01-01T00:00:00    → lọc ngày (bài 7)
    @Operation(
        summary     = "Tìm kiếm task theo nhiều điều kiện",
        description = "Tất cả param đều optional. " +
                      "trangThai: CHUA_LAM | DANG_LAM | HOAN_THANH. " +
                      "tuNgay/denNgay format: 2026-01-01T00:00:00"
    )
    @GetMapping("/search")
    public ResponseEntity<List<Task>> timKiem(
            @RequestParam(required = false)
            @Parameter(description = "Từ khóa trong tiêu đề")
            String tuKhoa,

            @RequestParam(required = false)
            @Parameter(description = "Trạng thái: CHUA_LAM | DANG_LAM | HOAN_THANH")
            String trangThai,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            @Parameter(description = "Tạo từ ngày (ISO): 2026-01-01T00:00:00")
            LocalDateTime tuNgay,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            @Parameter(description = "Tạo đến ngày (ISO): 2026-12-31T23:59:59")
            LocalDateTime denNgay) {

        return ResponseEntity.ok(service.timKiem(tuKhoa, trangThai, tuNgay, denNgay));
    }

    // ── Tuan 3 Ngay 9 Chieu: Nhan file upload tu Flutter (multipart/form-data) ──
    // POST /api/tasks/upload
    // FormData: taskId (text) + file (binary)
    // Tra ve: { "duongDanFile": "/uploads/uuid_tenfile.jpg" }
    @Operation(summary = "Upload file dinh kem cho Task")
    @PostMapping(value = "/upload", consumes = "multipart/form-data")
    public ResponseEntity<Map<String, String>> uploadFile(
            @RequestParam("taskId") Long taskId,
            @RequestPart("file") MultipartFile file) throws IOException {

        // Kiem tra file co ton tai khong
        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "File trong rong"));
        }

        // Kiem tra kich thuoc: gioi han 10MB
        long maxSize = 10 * 1024 * 1024; // 10 MB
        if (file.getSize() > maxSize) {
            return ResponseEntity.status(413)
                    .body(Map.of("error", "File qua lon, toi da 10MB"));
        }

        // Kiem tra dinh dang: chi chap nhan anh + PDF
        String contentType = file.getContentType();
        if (contentType == null || (!contentType.startsWith("image/") && !contentType.equals("application/pdf"))) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Chi chap nhan anh (jpg/png) hoac PDF"));
        }

        // Tao thu muc luu file neu chua co
        Path uploadDir = Paths.get("uploads");
        Files.createDirectories(uploadDir);

        // Tao ten file doc nhat: uuid_tenfilegoc.jpg
        String tenFileGoc = file.getOriginalFilename() != null
                ? file.getOriginalFilename() : "file";
        String tenFileLuu = UUID.randomUUID().toString() + "_" + tenFileGoc;
        Path duongDanLuu = uploadDir.resolve(tenFileLuu);

        // Luu file vao dia
        Files.copy(file.getInputStream(), duongDanLuu, StandardCopyOption.REPLACE_EXISTING);

        // Tra ve duong dan de Flutter luu vao Task
        String duongDanFile = "/uploads/" + tenFileLuu;
        return ResponseEntity.ok(Map.of(
                "duongDanFile", duongDanFile,
                "taskId", taskId.toString(),
                "tenFile", tenFileGoc,
                "kichThuoc", String.valueOf(file.getSize())
        ));
    }
}
