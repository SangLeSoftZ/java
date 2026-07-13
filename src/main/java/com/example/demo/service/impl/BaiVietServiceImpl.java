package com.example.demo.service.impl;

import com.example.demo.dto.BaiVietRequest;
import com.example.demo.entity.BaiViet;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.BaiVietRepository;
import com.example.demo.service.BaiVietService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BaiVietServiceImpl implements BaiVietService {

    private final BaiVietRepository repository;

    public BaiVietServiceImpl(BaiVietRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<BaiViet> getAll(String loai) {
        if (loai != null && !loai.isBlank()) {
            return repository.findByLoai(loai.toUpperCase());
        }
        return repository.findAll();
    }

    @Override
    public BaiViet getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("BaiViet", id));
    }

    @Override
    public BaiViet create(BaiVietRequest dto, String loai) {
        return repository.save(new BaiViet(dto.getTieuDe(), dto.getNoiDung(), loai.toUpperCase()));
    }

    @Override
    public BaiViet update(Long id, BaiVietRequest dto) {
        BaiViet entity = getById(id);
        entity.setTieuDe(dto.getTieuDe());
        entity.setNoiDung(dto.getNoiDung());
        return repository.save(entity);
    }

    @Override
    public void delete(Long id) {
        getById(id);
        repository.deleteById(id);
    }
}
