-- =====================================================================
-- 05_alter_inventory_movement.sql - cho DB đã tạo trước bước 4 (inventory-service)
--   mysqlsh --sql --uri root@localhost:3306 --file database/mysql/05_alter_inventory_movement.sql
--
-- Vì sao: type 'ADJUST' cũ không biết kiểm kê là thừa (+) hay thiếu (-) trong khi quantity luôn dương
--   -> tách thành ADJUST_IN / ADJUST_OUT; thêm on_hand_after để đối soát tồn sau mỗi phát sinh.
-- DB tạo mới từ 01_schema.sql đã có sẵn, không cần chạy file này.
-- =====================================================================
USE ecommerce;

-- Đổi dữ liệu cũ (nếu có) trước khi thay CHECK: ADJUST không rõ chiều -> coi là ADJUST_IN
ALTER TABLE inv_stock_movement DROP CHECK ck_inv_movement_type;
UPDATE inv_stock_movement SET type = 'ADJUST_IN' WHERE type = 'ADJUST';

ALTER TABLE inv_stock_movement
    MODIFY COLUMN type VARCHAR(20) NOT NULL COMMENT 'IN (nhập +), OUT (xuất bán -), RETURN (khách trả +), ADJUST_IN (kiểm kê thừa +), ADJUST_OUT (kiểm kê thiếu -)',
    ADD COLUMN on_hand_after INT NULL COMMENT 'Tồn thực tế (on_hand) sau phát sinh, để đối soát nhanh' AFTER quantity,
    ADD CONSTRAINT ck_inv_movement_type CHECK (type IN ('IN', 'OUT', 'RETURN', 'ADJUST_IN', 'ADJUST_OUT'));
