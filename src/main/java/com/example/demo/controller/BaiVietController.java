package com.example.demo.controller;

import com.example.demo.dto.BaiVietRequest;
import com.example.demo.entity.BaiViet;
import com.example.demo.service.BaiVietService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "BaiViet", description = "CRUD bài viết — loai=A (baiA cũ), loai=B (baiB cũ, có @KhongChuaTuCam)")
@RestController
@RequestMapping("/api/articles")
public class BaiVietController {

    private final BaiVietService service;

    public BaiVietController(BaiVietService service) {
        this.service = service;
    }

    // GET /api/articles?loai=A  hoặc  GET /api/articles (lấy tất cả)
    @Operation(summary = "Lấy danh sách bài viết", description = "loai=A | loai=B | không truyền = lấy tất cả")
    @GetMapping
    public ResponseEntity<List<BaiViet>> getAll(
            @RequestParam(required = false) String loai) {
        return ResponseEntity.ok(service.getAll(loai));
    }

    // GET /api/articles/{id}
    @Operation(summary = "Lấy bài viết theo ID")
    @GetMapping("/{id}")
    public ResponseEntity<BaiViet> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    // POST /api/articles?loai=A
    @Operation(summary = "Tạo bài viết mới", description = "Truyền ?loai=A hoặc ?loai=B")
    @PostMapping
    public ResponseEntity<BaiViet> create(
            @Valid @RequestBody BaiVietRequest dto,
            @RequestParam(defaultValue = "A") String loai) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto, loai));
    }

    // PUT /api/articles/{id}
    @Operation(summary = "Cập nhật bài viết")
    @PutMapping("/{id}")
    public ResponseEntity<BaiViet> update(
            @PathVariable Long id,
            @Valid @RequestBody BaiVietRequest dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    // DELETE /api/articles/{id}
    @Operation(summary = "Xóa bài viết")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
