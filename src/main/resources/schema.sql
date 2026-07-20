-- Schema cho H2 embedded (profile hoc)

CREATE TABLE IF NOT EXISTS users (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50)  NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email    VARCHAR(100),
    role     VARCHAR(20)  NOT NULL DEFAULT 'USER',
    active   BOOLEAN      NOT NULL DEFAULT TRUE
);

-- BaiViet hợp nhất từ baiA + baiB — phân biệt bằng cột loai ('A' hoặc 'B')
CREATE TABLE IF NOT EXISTS bai_viet (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    tieu_de  VARCHAR(255) NOT NULL,
    noi_dung TEXT,
    loai     VARCHAR(10)  NOT NULL DEFAULT 'A'
);

CREATE TABLE IF NOT EXISTS tasks (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    tieu_de    VARCHAR(255) NOT NULL UNIQUE,
    mo_ta      TEXT,
    trang_thai VARCHAR(50)  NOT NULL DEFAULT 'CHUA_LAM',
    created_at TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,  -- Bài 8: JPA Auditing ngaySua
    phien_ban  INT          NOT NULL DEFAULT 0           -- Bài 9: Optimistic Locking
);

-- Seed được xử lý bởi DataInitializer.java (profile hoc)

-- Seed tasks giống MariaDB
MERGE INTO tasks (tieu_de, mo_ta, trang_thai, created_at) KEY (tieu_de)
VALUES ('Học Spring Boot', 'Học các annotation cơ bản', 'DANG_LAM', '2026-07-10 08:38:05');

MERGE INTO tasks (tieu_de, mo_ta, trang_thai, created_at) KEY (tieu_de)
VALUES ('Làm bài tập JWT', 'Viết API login và profile', 'HOAN_THANH', '2026-07-10 08:38:05');

MERGE INTO tasks (tieu_de, mo_ta, trang_thai, created_at) KEY (tieu_de)
VALUES ('Tìm hiểu JPA', 'Entity, Repository, Service', 'CHUA_LAM', '2026-07-10 08:38:05');
