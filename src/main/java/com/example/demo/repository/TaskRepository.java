package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Task;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long>,
        JpaSpecificationExecutor<Task> {
        // JpaSpecificationExecutor thêm: findAll(Specification), findOne(Specification)...
        // Cần thiết để dùng Specification API — nếu thiếu sẽ không compile được

    Optional<Task> findByTieuDe(String tieuDe);

    boolean existsByTieuDe(String tieuDe);
}
