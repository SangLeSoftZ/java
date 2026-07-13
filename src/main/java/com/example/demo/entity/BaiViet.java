package com.example.demo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "bai_viet")
public class BaiViet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tieu_de", nullable = false)
    private String tieuDe;

    @Column(name = "noi_dung")
    private String noiDung;

    // "A" = bài viết loại A (baiA cũ), "B" = loại B (baiB cũ)
    @Column(name = "loai", nullable = false)
    private String loai;

    public BaiViet() {}

    public BaiViet(String tieuDe, String noiDung, String loai) {
        this.tieuDe  = tieuDe;
        this.noiDung = noiDung;
        this.loai    = loai;
    }

    public Long   getId()      { return id; }

    public String getTieuDe()  { return tieuDe; }
    public void   setTieuDe(String tieuDe) { this.tieuDe = tieuDe; }

    public String getNoiDung() { return noiDung; }
    public void   setNoiDung(String noiDung) { this.noiDung = noiDung; }

    public String getLoai()    { return loai; }
    public void   setLoai(String loai) { this.loai = loai; }
}
