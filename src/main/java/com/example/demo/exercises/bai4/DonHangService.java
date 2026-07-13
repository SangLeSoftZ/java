package com.example.demo.exercises.bai4;

import org.springframework.stereotype.Service;

@Service
public class DonHangService {

    private final KhoService khoService;

    public DonHangService(KhoService khoService) {
        this.khoService = khoService;
    }

    public void datHang(String maSanPham) {
        if (khoService.kiemTraTonKho(maSanPham)) {
            System.out.println("  [DonHangService] Đặt hàng thành công: " + maSanPham);
        } else {
            System.out.println("  [DonHangService] Hết hàng: " + maSanPham);
        }
    }
}
