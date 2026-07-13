package com.example.demo.dto;

import com.example.demo.validator.KhongChuaTuCam;
import jakarta.validation.constraints.NotBlank;

// DTO dùng chung cho cả loại A và B
// Loại B thêm @KhongChuaTuCam — controller truyền loai vào service
public class BaiVietRequest {

    @NotBlank(message = "Tiêu đề không được để trống")
    @KhongChuaTuCam(message = "Tiêu đề chứa từ bị cấm")
    private String tieuDe;

    @KhongChuaTuCam(message = "Nội dung chứa từ bị cấm")
    private String noiDung;

    public String getTieuDe()  { return tieuDe; }
    public void   setTieuDe(String v) { this.tieuDe = v; }

    public String getNoiDung() { return noiDung; }
    public void   setNoiDung(String v) { this.noiDung = v; }
}
