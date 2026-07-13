package com.example.demo.repository;

import com.example.demo.entity.BaiViet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BaiVietRepository extends JpaRepository<BaiViet, Long> {

    // SELECT * FROM bai_viet WHERE loai = ?
    List<BaiViet> findByLoai(String loai);
}
