package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Task;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long>,
        JpaSpecificationExecutor<Task> {

    Optional<Task> findByTieuDe(String tieuDe);

    boolean existsByTieuDe(String tieuDe);

    // ── N+1 Demo (Bài 7): LAZY load — mỗi getNguoiTao() = 1 SELECT riêng ──
    // Không dùng @EntityGraph → sẽ tạo ra N+1 queries
    // Không cache để Hibernate session còn mở, lazy load mới hoạt động
    @Query("SELECT t FROM Task t")
    List<Task> findAllForNPlusOne();

    // ── Fix N+1 (Bài 8): @EntityGraph → JOIN FETCH → 1 query duy nhất ──
    @EntityGraph(attributePaths = {"nguoiTao"})
    @Query("SELECT t FROM Task t")
    List<Task> findAllWithNguoiTao();
}
