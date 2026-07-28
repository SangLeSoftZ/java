package com.example.demo.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

/**
 * Tuần 3 — Bài 6: File Storage Service
 *
 * Lưu file vào thư mục local với tên UUID — tránh 3 vấn đề:
 *   1. Trùng tên file giữa các user
 *   2. Path traversal attack (../etc/passwd)
 *   3. Ký tự đặc biệt trong tên file gốc
 *
 * Đường dẫn thư mục đọc từ app.upload.dir trong properties.
 */
@Service
public class FileStorageService {

    private final Path thuMucLuu;

    // Đọc từ application.properties: app.upload.dir=uploads/tasks
    public FileStorageService(@Value("${app.upload.dir:uploads/tasks}") String uploadDir)
            throws IOException {
        this.thuMucLuu = Paths.get(uploadDir).toAbsolutePath().normalize();
        // Tạo thư mục nếu chưa có — không lỗi nếu đã tồn tại
        Files.createDirectories(thuMucLuu);
        System.out.println("=== [FileStorage] Thư mục lưu file: " + thuMucLuu);
    }

    /**
     * Bài 6: Lưu file, trả về đường dẫn tương đối để lưu vào DB
     *
     * Tên file mới = UUID + đuôi file gốc
     * VD: "bao-cao.pdf" → "550e8400-e29b-41d4-a716-446655440000.pdf"
     */
    public String luuFile(MultipartFile file) {
        try {
            // Làm sạch tên file gốc — loại bỏ ../ và ký tự nguy hiểm
            String tenFileGoc = StringUtils.cleanPath(
                    file.getOriginalFilename() != null ? file.getOriginalFilename() : "file"
            );

            // Lấy đuôi file (.jpg, .pdf, .png...)
            String duoiFile = "";
            int lastDot = tenFileGoc.lastIndexOf('.');
            if (lastDot >= 0) {
                duoiFile = tenFileGoc.substring(lastDot).toLowerCase();
            }

            // Tên file mới với UUID — đảm bảo duy nhất tuyệt đối
            String tenFileMoi = UUID.randomUUID().toString() + duoiFile;
            Path duongDanDich = thuMucLuu.resolve(tenFileMoi);

            // Copy file vào thư mục, ghi đè nếu đã có (không xảy ra vì UUID)
            Files.copy(file.getInputStream(), duongDanDich,
                       StandardCopyOption.REPLACE_EXISTING);

            System.out.println("=== [FileStorage] Đã lưu: " + tenFileMoi
                + " (" + file.getSize() + " bytes)");

            // Trả về đường dẫn tương đối để lưu vào DB
            // Flutter dùng: baseUrl + "/uploads/tasks/" + tenFileMoi
            return "/uploads/tasks/" + tenFileMoi;

        } catch (IOException e) {
            throw new RuntimeException("Lỗi khi lưu file: " + e.getMessage(), e);
        }
    }

    /**
     * Xóa file khỏi disk khi Task bị xóa hoặc cập nhật file mới
     */
    public void xoaFile(String duongDanTuongDoi) {
        try {
            // Tách tên file từ đường dẫn /uploads/tasks/uuid.jpg
            String tenFile = Paths.get(duongDanTuongDoi).getFileName().toString();
            Path duongDan  = thuMucLuu.resolve(tenFile);
            Files.deleteIfExists(duongDan);
            System.out.println("=== [FileStorage] Đã xóa: " + tenFile);
        } catch (IOException e) {
            System.err.println("=== [FileStorage] Không xóa được file: " + e.getMessage());
        }
    }
}
