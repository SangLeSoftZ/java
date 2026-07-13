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
    created_at TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- Seed được xử lý bởi DataInitializer.java (profile hoc)
