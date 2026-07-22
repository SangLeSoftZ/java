-- V1__init_tables.sql
-- Tạo toàn bộ bảng khớp với các Entity hiện có
-- Flyway chạy file này đúng 1 lần, lưu lịch sử vào flyway_schema_history

-- Bảng users (Entity: User.java)
CREATE TABLE IF NOT EXISTS users (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50)  NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email    VARCHAR(100),
    role     VARCHAR(20)  NOT NULL DEFAULT 'USER',
    active   BOOLEAN      NOT NULL DEFAULT TRUE
);

-- Bảng bai_viet (Entity: BaiViet.java)
CREATE TABLE IF NOT EXISTS bai_viet (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    tieu_de  VARCHAR(255) NOT NULL,
    noi_dung TEXT,
    loai     VARCHAR(10)  NOT NULL DEFAULT 'A'
);

-- Bảng tasks (Entity: Task.java)
CREATE TABLE IF NOT EXISTS tasks (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    tieu_de    VARCHAR(255) NOT NULL UNIQUE,
    mo_ta      TEXT,
    trang_thai VARCHAR(50)  NOT NULL DEFAULT 'CHUA_LAM',
    created_at TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- Seed tasks mẫu giống MariaDB
INSERT INTO tasks (tieu_de, mo_ta, trang_thai, created_at) VALUES
    ('Học Spring Boot', 'Học các annotation cơ bản',  'DANG_LAM',   '2026-07-10 08:38:05'),
    ('Làm bài tập JWT', 'Viết API login và profile',  'HOAN_THANH', '2026-07-10 08:38:05'),
    ('Tìm hiểu JPA',   'Entity, Repository, Service', 'CHUA_LAM',   '2026-07-10 08:38:05');

-- Users được seed bởi DataInitializer.java (BCrypt hash đúng)
