package com.example.demo.entity;

import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/**
 * Tuần 3 — Bài 7+8+9: JPA Auditing + Optimistic Locking
 * Tuần 3 — N+1: thêm quan hệ @ManyToOne tới User (người tạo)
 */
@Entity
@Table(name = "tasks")
@EntityListeners(AuditingEntityListener.class)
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

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Version
    @Column(name = "phien_ban")
    private Integer phienBan = 0;

    // ── N+1 Demo ─────────────────────────────────────────────────────
    // FetchType.LAZY (mặc định của @ManyToOne):
    //   → Hibernate KHÔNG lấy User khi lấy Task
    //   → Mỗi lần gọi nguoiTao.getUsername() = 1 câu SQL riêng
    //   → 3 Task = 4 câu query (Bài 7: quan sát trong log)
    //
    // Sau khi sửa bằng @EntityGraph (Bài 8):
    //   → Chỉ còn 1 câu SQL duy nhất (JOIN FETCH)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoi_tao_id")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private User nguoiTao;

    // ── File Upload ───────────────────────────────────────────────────
    @Column(name = "duong_dan_file")
    private String duongDanFile; // VD: /uploads/tasks/uuid.jpg

    public Task() {}

    public Task(String tieuDe, String moTa) {
        this.tieuDe    = tieuDe;
        this.moTa      = moTa;
        this.trangThai = "CHUA_LAM";
    }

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

    public User          getNguoiTao()    { return nguoiTao; }
    public void          setNguoiTao(User u) { this.nguoiTao = u; }

    public String        getDuongDanFile()  { return duongDanFile; }
    public void          setDuongDanFile(String d) { this.duongDanFile = d; }
}
