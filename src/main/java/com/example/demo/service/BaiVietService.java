package com.example.demo.service;

import com.example.demo.dto.BaiVietRequest;
import com.example.demo.entity.BaiViet;

import java.util.List;

public interface BaiVietService {
    List<BaiViet> getAll(String loai);
    BaiViet getById(Long id);
    BaiViet create(BaiVietRequest dto, String loai);
    BaiViet update(Long id, BaiVietRequest dto);
    void delete(Long id);
}
