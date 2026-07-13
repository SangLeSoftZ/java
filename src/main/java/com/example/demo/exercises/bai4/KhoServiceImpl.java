package com.example.demo.exercises.bai4;

import org.springframework.stereotype.Service;

@Service
public class KhoServiceImpl implements KhoService {

    @Override
    public boolean kiemTraTonKho(String maSanPham) {
        System.out.println("  [KhoService] Kiểm tra tồn kho cho sản phẩm: " + maSanPham);
        return true;
    }
}
