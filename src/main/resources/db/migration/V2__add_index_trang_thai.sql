-- V2__add_index_trang_thai.sql
-- Thêm index cho cột trang_thai để tăng tốc query lọc theo trạng thái
-- Flyway chỉ chạy file này (không chạy lại V1)

CREATE INDEX IF NOT EXISTS idx_tasks_trang_thai ON tasks(trang_thai);
