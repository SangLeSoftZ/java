package com.example.demo.entity;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Tuần 3 — Bài 7+8+9: JPA Auditing + Optimistic Locking
 *
 * @EntityListeners: gắn AuditingEntityListener để Spring tự set ngayTao/ngaySua
 * @CreatedDate:     tự set lúc INSERT, không bao giờ thay đổi sau đó
 * @LastModifiedDate: tự cập nhật mỗi lần UPDATE
 * @Version:         Optimistic Locking — Hibernate tự tăng, tự kiểm tra xung đột
 */
@Entity
@Table(name = "tasks")
@EntityListeners(AuditingEntityListener.class) // BẮT BUỘC để Auditing hoạt động
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tieu_de", nullable = false, unique = true)
    private String tieuDe;

    @Column(name = "mo_ta")
    private String moTa;

    @Column(name = "trang_thai", nullable = false)
    private String trangThai = "CHUA_LAM";

    // ── Bài 7: JPA Auditing ───────────────────────────────────────────
    // Spring tự set ngayTao khi INSERT — không bao giờ đổi lại
    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // Spring tự cập nhật ngaySua mỗi lần UPDATE
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ── Bài 9: Optimistic Locking ─────────────────────────────────────
    // Hibernate tự tăng phienBan mỗi lần UPDATE
    // Nếu 2 người cùng sửa 1 Task: người sửa sau nhận OptimisticLockException
    // → trả về 409 Conflict thay vì ghi đè âm thầm (lost update)
    @Version
    @Column(name = "phien_ban")
    private Integer phienBan = 0;

    public Task() {}

    public Task(String tieuDe, String moTa) {
        this.tieuDe    = tieuDe;
        this.moTa      = moTa;
        this.trangThai = "CHUA_LAM";
    }

    // ── Getters & Setters ─────────────────────────────────────────────

    public Long          getId()          { return id; }

    public String        getTieuDe()      { return tieuDe; }
    public void          setTieuDe(String t)  { this.tieuDe = t; }

    public String        getMoTa()        { return moTa; }
    public void          setMoTa(String m)    { this.moTa = m; }

    public String        getTrangThai()   { return trangThai; }
    public void          setTrangThai(String tt) { this.trangThai = tt; }

    public LocalDateTime getCreatedAt()   { return createdAt; }
    public LocalDateTime getUpdatedAt()   { return updatedAt; }

    public Integer       getPhienBan()    { return phienBan; }
}
