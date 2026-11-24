-- =====================================================================
-- 04_seed_demo_products.sql - DỮ LIỆU MẪU để test giao diện cửa hàng (KHÔNG dùng cho production)
-- Chạy sau 01_schema.sql, 02_seed_master_data.sql, 03_alter_product_price_range.sql
--   mysqlsh --sql --uri root@localhost:3306 --file database/mysql/04_seed_demo_products.sql
-- Chạy lại nhiều lần không bị trùng (INSERT IGNORE theo slug / sku_code).
-- Chưa có ảnh: thêm URL ảnh ở trang quản trị /admin/products (TODO file-service).
-- =====================================================================
USE ecommerce;

-- iPhone 15 Pro Max
INSERT IGNORE INTO prd_product (category_id, brand_id, name, slug, description, status, created_by)
SELECT c.id, b.id, 'iPhone 15 Pro Max', 'iphone-15-pro-max', 'Khung titan, chip A17 Pro, camera 48MP zoom quang 5x.
Màn hình Super Retina XDR 6.7 inch, cổng USB-C.', 'ACTIVE', 'SEED'
FROM prd_category c JOIN prd_brand b ON b.slug = 'apple'
WHERE c.slug = 'dien-thoai';
INSERT IGNORE INTO prd_sku (product_id, sku_code, name, price, compare_at_price, weight_gram, status, created_by)
SELECT p.id, 'IP15PM-DEN-256', 'Đen / 256GB', 29990000, '34990000', 221, 'ACTIVE', 'SEED' FROM prd_product p WHERE p.slug = 'iphone-15-pro-max';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'IP15PM-DEN-256' AND a.code = 'COLOR' AND v.value = 'Đen';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'IP15PM-DEN-256' AND a.code = 'STORAGE' AND v.value = '256GB';
INSERT IGNORE INTO prd_sku (product_id, sku_code, name, price, compare_at_price, weight_gram, status, created_by)
SELECT p.id, 'IP15PM-TRANG-256', 'Trắng / 256GB', 29990000, '34990000', 221, 'ACTIVE', 'SEED' FROM prd_product p WHERE p.slug = 'iphone-15-pro-max';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'IP15PM-TRANG-256' AND a.code = 'COLOR' AND v.value = 'Trắng';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'IP15PM-TRANG-256' AND a.code = 'STORAGE' AND v.value = '256GB';
INSERT IGNORE INTO prd_sku (product_id, sku_code, name, price, compare_at_price, weight_gram, status, created_by)
SELECT p.id, 'IP15PM-DEN-512', 'Đen / 512GB', 35490000, '40990000', 221, 'ACTIVE', 'SEED' FROM prd_product p WHERE p.slug = 'iphone-15-pro-max';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'IP15PM-DEN-512' AND a.code = 'COLOR' AND v.value = 'Đen';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'IP15PM-DEN-512' AND a.code = 'STORAGE' AND v.value = '512GB';

-- Samsung Galaxy S24 Ultra
INSERT IGNORE INTO prd_product (category_id, brand_id, name, slug, description, status, created_by)
SELECT c.id, b.id, 'Samsung Galaxy S24 Ultra', 'samsung-galaxy-s24-ultra', 'Galaxy AI, bút S Pen tích hợp, camera 200MP.
Màn hình Dynamic AMOLED 2X 6.8 inch 120Hz.', 'ACTIVE', 'SEED'
FROM prd_category c JOIN prd_brand b ON b.slug = 'samsung'
WHERE c.slug = 'dien-thoai';
INSERT IGNORE INTO prd_sku (product_id, sku_code, name, price, compare_at_price, weight_gram, status, created_by)
SELECT p.id, 'S24U-DEN-256', 'Đen / 256GB', 26490000, '33990000', 232, 'ACTIVE', 'SEED' FROM prd_product p WHERE p.slug = 'samsung-galaxy-s24-ultra';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'S24U-DEN-256' AND a.code = 'COLOR' AND v.value = 'Đen';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'S24U-DEN-256' AND a.code = 'STORAGE' AND v.value = '256GB';
INSERT IGNORE INTO prd_sku (product_id, sku_code, name, price, compare_at_price, weight_gram, status, created_by)
SELECT p.id, 'S24U-XANH-512', 'Xanh dương / 512GB', 30990000, '37490000', 232, 'ACTIVE', 'SEED' FROM prd_product p WHERE p.slug = 'samsung-galaxy-s24-ultra';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'S24U-XANH-512' AND a.code = 'COLOR' AND v.value = 'Xanh dương';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'S24U-XANH-512' AND a.code = 'STORAGE' AND v.value = '512GB';

-- Samsung Galaxy A55 5G
INSERT IGNORE INTO prd_product (category_id, brand_id, name, slug, description, status, created_by)
SELECT c.id, b.id, 'Samsung Galaxy A55 5G', 'samsung-galaxy-a55-5g', 'Thiết kế khung kim loại, kháng nước IP67, pin 5000mAh.', 'ACTIVE', 'SEED'
FROM prd_category c JOIN prd_brand b ON b.slug = 'samsung'
WHERE c.slug = 'dien-thoai';
INSERT IGNORE INTO prd_sku (product_id, sku_code, name, price, compare_at_price, weight_gram, status, created_by)
SELECT p.id, 'A55-XANH-128', 'Xanh dương / 128GB', 9190000, '10490000', 213, 'ACTIVE', 'SEED' FROM prd_product p WHERE p.slug = 'samsung-galaxy-a55-5g';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'A55-XANH-128' AND a.code = 'COLOR' AND v.value = 'Xanh dương';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'A55-XANH-128' AND a.code = 'STORAGE' AND v.value = '128GB';
INSERT IGNORE INTO prd_sku (product_id, sku_code, name, price, compare_at_price, weight_gram, status, created_by)
SELECT p.id, 'A55-DEN-128', 'Đen / 128GB', 9190000, '10490000', 213, 'ACTIVE', 'SEED' FROM prd_product p WHERE p.slug = 'samsung-galaxy-a55-5g';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'A55-DEN-128' AND a.code = 'COLOR' AND v.value = 'Đen';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'A55-DEN-128' AND a.code = 'STORAGE' AND v.value = '128GB';

-- MacBook Air M3 13 inch
INSERT IGNORE INTO prd_product (category_id, brand_id, name, slug, description, status, created_by)
SELECT c.id, b.id, 'MacBook Air M3 13 inch', 'macbook-air-m3-13-inch', 'Chip Apple M3, RAM 8GB, màn hình Liquid Retina 13.6 inch.
Thời lượng pin đến 18 giờ, thiết kế không quạt.', 'ACTIVE', 'SEED'
FROM prd_category c JOIN prd_brand b ON b.slug = 'apple'
WHERE c.slug = 'laptop';
INSERT IGNORE INTO prd_sku (product_id, sku_code, name, price, compare_at_price, weight_gram, status, created_by)
SELECT p.id, 'MBA-M3-256', '256GB', 26990000, '28990000', 1240, 'ACTIVE', 'SEED' FROM prd_product p WHERE p.slug = 'macbook-air-m3-13-inch';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'MBA-M3-256' AND a.code = 'STORAGE' AND v.value = '256GB';
INSERT IGNORE INTO prd_sku (product_id, sku_code, name, price, compare_at_price, weight_gram, status, created_by)
SELECT p.id, 'MBA-M3-512', '512GB', 32490000, NULL, 1240, 'ACTIVE', 'SEED' FROM prd_product p WHERE p.slug = 'macbook-air-m3-13-inch';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'MBA-M3-512' AND a.code = 'STORAGE' AND v.value = '512GB';

-- Dell XPS 13 9340
INSERT IGNORE INTO prd_product (category_id, brand_id, name, slug, description, status, created_by)
SELECT c.id, b.id, 'Dell XPS 13 9340', 'dell-xps-13-9340', 'Intel Core Ultra 7, RAM 16GB, màn hình 13.4 inch FHD+.
Vỏ nhôm nguyên khối, bàn phím tràn viền.', 'ACTIVE', 'SEED'
FROM prd_category c JOIN prd_brand b ON b.slug = 'dell'
WHERE c.slug = 'laptop';
INSERT IGNORE INTO prd_sku (product_id, sku_code, name, price, compare_at_price, weight_gram, status, created_by)
SELECT p.id, 'XPS13-512', '512GB', 35990000, NULL, 1190, 'ACTIVE', 'SEED' FROM prd_product p WHERE p.slug = 'dell-xps-13-9340';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'XPS13-512' AND a.code = 'STORAGE' AND v.value = '512GB';

-- Dell Inspiron 15 3530
INSERT IGNORE INTO prd_product (category_id, brand_id, name, slug, description, status, created_by)
SELECT c.id, b.id, 'Dell Inspiron 15 3530', 'dell-inspiron-15-3530', 'Intel Core i5 thế hệ 13, RAM 8GB, màn hình 15.6 inch 120Hz.', 'ACTIVE', 'SEED'
FROM prd_category c JOIN prd_brand b ON b.slug = 'dell'
WHERE c.slug = 'laptop';
INSERT IGNORE INTO prd_sku (product_id, sku_code, name, price, compare_at_price, weight_gram, status, created_by)
SELECT p.id, 'INS15-512', '512GB', 16490000, '18990000', 1650, 'ACTIVE', 'SEED' FROM prd_product p WHERE p.slug = 'dell-inspiron-15-3530';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'INS15-512' AND a.code = 'STORAGE' AND v.value = '512GB';

-- Áo Polo nam Coolmate Basic
INSERT IGNORE INTO prd_product (category_id, brand_id, name, slug, description, status, created_by)
SELECT c.id, b.id, 'Áo Polo nam Coolmate Basic', 'ao-polo-nam-coolmate-basic', 'Vải cotton co giãn 4 chiều, thấm hút mồ hôi, form regular fit.', 'ACTIVE', 'SEED'
FROM prd_category c JOIN prd_brand b ON b.slug = 'coolmate'
WHERE c.slug = 'thoi-trang-nam';
INSERT IGNORE INTO prd_sku (product_id, sku_code, name, price, compare_at_price, weight_gram, status, created_by)
SELECT p.id, 'POLO-DEN-M', 'Đen / M', 299000, '359000', 250, 'ACTIVE', 'SEED' FROM prd_product p WHERE p.slug = 'ao-polo-nam-coolmate-basic';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'POLO-DEN-M' AND a.code = 'COLOR' AND v.value = 'Đen';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'POLO-DEN-M' AND a.code = 'SIZE' AND v.value = 'M';
INSERT IGNORE INTO prd_sku (product_id, sku_code, name, price, compare_at_price, weight_gram, status, created_by)
SELECT p.id, 'POLO-DEN-L', 'Đen / L', 299000, '359000', 260, 'ACTIVE', 'SEED' FROM prd_product p WHERE p.slug = 'ao-polo-nam-coolmate-basic';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'POLO-DEN-L' AND a.code = 'COLOR' AND v.value = 'Đen';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'POLO-DEN-L' AND a.code = 'SIZE' AND v.value = 'L';
INSERT IGNORE INTO prd_sku (product_id, sku_code, name, price, compare_at_price, weight_gram, status, created_by)
SELECT p.id, 'POLO-DEN-XL', 'Đen / XL', 299000, '359000', 270, 'ACTIVE', 'SEED' FROM prd_product p WHERE p.slug = 'ao-polo-nam-coolmate-basic';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'POLO-DEN-XL' AND a.code = 'COLOR' AND v.value = 'Đen';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'POLO-DEN-XL' AND a.code = 'SIZE' AND v.value = 'XL';
INSERT IGNORE INTO prd_sku (product_id, sku_code, name, price, compare_at_price, weight_gram, status, created_by)
SELECT p.id, 'POLO-TRANG-M', 'Trắng / M', 299000, '359000', 250, 'ACTIVE', 'SEED' FROM prd_product p WHERE p.slug = 'ao-polo-nam-coolmate-basic';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'POLO-TRANG-M' AND a.code = 'COLOR' AND v.value = 'Trắng';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'POLO-TRANG-M' AND a.code = 'SIZE' AND v.value = 'M';
INSERT IGNORE INTO prd_sku (product_id, sku_code, name, price, compare_at_price, weight_gram, status, created_by)
SELECT p.id, 'POLO-TRANG-L', 'Trắng / L', 299000, '359000', 260, 'ACTIVE', 'SEED' FROM prd_product p WHERE p.slug = 'ao-polo-nam-coolmate-basic';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'POLO-TRANG-L' AND a.code = 'COLOR' AND v.value = 'Trắng';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'POLO-TRANG-L' AND a.code = 'SIZE' AND v.value = 'L';

-- Áo thun nữ Coolmate Cotton
INSERT IGNORE INTO prd_product (category_id, brand_id, name, slug, description, status, created_by)
SELECT c.id, b.id, 'Áo thun nữ Coolmate Cotton', 'ao-thun-nu-coolmate-cotton', 'Chất cotton mềm mịn, dáng suông trẻ trung.', 'ACTIVE', 'SEED'
FROM prd_category c JOIN prd_brand b ON b.slug = 'coolmate'
WHERE c.slug = 'thoi-trang-nu';
INSERT IGNORE INTO prd_sku (product_id, sku_code, name, price, compare_at_price, weight_gram, status, created_by)
SELECT p.id, 'TEE-NU-TRANG-S', 'Trắng / S', 199000, NULL, 180, 'ACTIVE', 'SEED' FROM prd_product p WHERE p.slug = 'ao-thun-nu-coolmate-cotton';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'TEE-NU-TRANG-S' AND a.code = 'COLOR' AND v.value = 'Trắng';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'TEE-NU-TRANG-S' AND a.code = 'SIZE' AND v.value = 'S';
INSERT IGNORE INTO prd_sku (product_id, sku_code, name, price, compare_at_price, weight_gram, status, created_by)
SELECT p.id, 'TEE-NU-TRANG-M', 'Trắng / M', 199000, NULL, 190, 'ACTIVE', 'SEED' FROM prd_product p WHERE p.slug = 'ao-thun-nu-coolmate-cotton';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'TEE-NU-TRANG-M' AND a.code = 'COLOR' AND v.value = 'Trắng';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'TEE-NU-TRANG-M' AND a.code = 'SIZE' AND v.value = 'M';
INSERT IGNORE INTO prd_sku (product_id, sku_code, name, price, compare_at_price, weight_gram, status, created_by)
SELECT p.id, 'TEE-NU-DO-S', 'Đỏ / S', 199000, '249000', 180, 'ACTIVE', 'SEED' FROM prd_product p WHERE p.slug = 'ao-thun-nu-coolmate-cotton';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'TEE-NU-DO-S' AND a.code = 'COLOR' AND v.value = 'Đỏ';
INSERT IGNORE INTO prd_sku_attribute_value (sku_id, attribute_value_id)
SELECT s.id, v.id FROM prd_sku s, prd_attribute_value v JOIN prd_attribute a ON a.id = v.attribute_id
WHERE s.sku_code = 'TEE-NU-DO-S' AND a.code = 'SIZE' AND v.value = 'S';

-- Tính lại khoảng giá denormalized cho các sản phẩm mẫu (giống SkuServiceImpl.recalculatePriceRange)
UPDATE prd_product p
JOIN (SELECT product_id, MIN(price) AS mn, MAX(price) AS mx FROM prd_sku WHERE status = 'ACTIVE' GROUP BY product_id) s
  ON s.product_id = p.id
SET p.min_price = s.mn, p.max_price = s.mx
WHERE p.created_by = 'SEED';
