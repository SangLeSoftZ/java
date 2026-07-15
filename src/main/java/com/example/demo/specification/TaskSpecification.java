package com.example.demo.specification;

import com.example.demo.entity.Task;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

/**
 * Tuần 2 — Bài 5+6+7: Specification API
 *
 * Mỗi method trả về 1 Specification<Task> — tức 1 điều kiện WHERE độc lập.
 * Dùng cb.conjunction() khi không có giá trị → điều kiện "luôn đúng" (WHERE 1=1)
 * → Specification đó tự "biến mất" khỏi câu SQL, không ảnh hưởng kết quả.
 */
public class TaskSpecification {

    // ── Bài 5: tieuDeChua ────────────────────────────────────────────
    // WHERE LOWER(tieu_de) LIKE '%tukhoa%'
    // Nếu tuKhoa null hoặc rỗng → không lọc gì cả
    public static Specification<Task> tieuDeChua(String tuKhoa) {
        return (root, query, cb) -> {
            if (tuKhoa == null || tuKhoa.isBlank()) {
                return cb.conjunction(); // WHERE 1=1 → bỏ qua điều kiện này
            }
            // cb.lower() để tìm không phân biệt hoa/thường
            return cb.like(
                cb.lower(root.get("tieuDe")),
                "%" + tuKhoa.toLowerCase() + "%"
            );
        };
    }

    // ── Bài 5: trangThaiBang ─────────────────────────────────────────
    // WHERE trang_thai = 'CHUA_LAM' | 'DANG_LAM' | 'HOAN_THANH'
    // Nếu trangThai null → không lọc gì cả
    public static Specification<Task> trangThaiBang(String trangThai) {
        return (root, query, cb) -> {
            if (trangThai == null || trangThai.isBlank()) {
                return cb.conjunction(); // không truyền → không lọc
            }
            return cb.equal(root.get("trangThai"), trangThai.toUpperCase());
        };
    }

    // ── Bài 7 (nâng cao): lọc theo khoảng ngày tạo ───────────────────
    // WHERE created_at >= tuNgay
    public static Specification<Task> taoTuNgay(LocalDateTime tuNgay) {
        return (root, query, cb) -> {
            if (tuNgay == null) {
                return cb.conjunction();
            }
            return cb.greaterThanOrEqualTo(root.get("createdAt"), tuNgay);
        };
    }

    // WHERE created_at <= denNgay
    public static Specification<Task> taoDenNgay(LocalDateTime denNgay) {
        return (root, query, cb) -> {
            if (denNgay == null) {
                return cb.conjunction();
            }
            return cb.lessThanOrEqualTo(root.get("createdAt"), denNgay);
        };
    }
}
