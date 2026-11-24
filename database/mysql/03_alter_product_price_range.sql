-- =====================================================================
-- Bước 3 (product-service): thêm khoảng giá vào prd_product
-- Chạy 1 lần trên DB đã tạo bằng phiên bản 01_schema.sql cũ. DB tạo mới từ 01_schema.sql hiện tại đã có sẵn.
--
-- Lý do: giá nằm ở prd_sku, nhưng trang danh sách cần lọc "giá từ - đến" và sắp xếp theo giá.
-- Lưu sẵn min/max (denormalize) để truy vấn trên 1 bảng, có index, không phải GROUP BY qua prd_sku.
-- product-service tự tính lại 2 cột này mỗi khi tạo / sửa / đổi trạng thái SKU.
-- =====================================================================
USE ecommerce;

ALTER TABLE prd_product
    ADD COLUMN min_price DECIMAL(15,2) NULL COMMENT 'Giá thấp nhất trong các SKU đang bán (lưu sẵn để lọc / sắp xếp theo giá), NULL nếu chưa có SKU ACTIVE' AFTER status,
    ADD COLUMN max_price DECIMAL(15,2) NULL COMMENT 'Giá cao nhất trong các SKU đang bán' AFTER min_price,
    ADD KEY idx_prd_product_status_price (status, min_price);

-- Tính lại cho dữ liệu đang có
UPDATE prd_product p
    LEFT JOIN (SELECT product_id, MIN(price) AS min_price, MAX(price) AS max_price
               FROM prd_sku WHERE status = 'ACTIVE' GROUP BY product_id) s ON s.product_id = p.id
SET p.min_price = s.min_price,
    p.max_price = s.max_price;
