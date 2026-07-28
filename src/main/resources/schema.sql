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
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    tieu_de      VARCHAR(255) NOT NULL UNIQUE,
    mo_ta        TEXT,
    trang_thai   VARCHAR(50)  NOT NULL DEFAULT 'CHUA_LAM',
    created_at   TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    phien_ban    INT          NOT NULL DEFAULT 0,
    nguoi_tao_id BIGINT,
    duong_dan_file VARCHAR(500),                           -- File Upload: đường dẫn file đính kèm
    FOREIGN KEY (nguoi_tao_id) REFERENCES users(id)
);

-- Seed được xử lý bởi DataInitializer.java (profile hoc)

-- Seed tasks — nguoi_tao_id sẽ được gán bởi DataInitializer sau khi users được tạo
MERGE INTO tasks (tieu_de, mo_ta, trang_thai, created_at) KEY (tieu_de)
VALUES ('Hoc Spring Boot', 'Hoc cac annotation co ban', 'DANG_LAM', '2026-07-10 08:38:05');

MERGE INTO tasks (tieu_de, mo_ta, trang_thai, created_at) KEY (tieu_de)
VALUES ('Lam bai tap JWT', 'Viet API login va profile', 'HOAN_THANH', '2026-07-10 08:38:05');

MERGE INTO tasks (tieu_de, mo_ta, trang_thai, created_at) KEY (tieu_de)
VALUES ('Tim hieu JPA', 'Entity, Repository, Service', 'CHUA_LAM', '2026-07-10 08:38:05');
