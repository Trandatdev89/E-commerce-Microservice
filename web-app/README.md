# web-app (Angular 21 + Angular Material)

FE dùng để test luồng identity / profile / notification qua api-gateway.

## Chạy

```bash
npm install
npm start          # http://localhost:5173, proxy /api -> http://localhost:8222 (gateway)
```

Port 5173 khớp với `app.frontend-url` của identity-service (link xác thực trong email trỏ về `/verify`).

## Cấu trúc

Giao diện dựa theo Figma "E-commerce Open Source UI Design" (màu xanh dương + vàng, footer đen).

```
src/app
├── core/          ApiClient, ApiError, AuthService + interceptor (refresh 1 lần), guards (auth/guest/role),
│                  product-api (public + admin), CartService (localStorage), CatalogStore (cache danh mục)
├── layout/        StoreLayout: topbar, header (tìm kiếm, tài khoản, giỏ), thanh danh mục, footer
├── shared/        ProductCard, ProductGrid, AuthShell, pipe vnd / priceRange
├── pages/         home, products (lọc + sắp xếp + phân trang theo query string), product-detail (chọn biến thể),
│                  cart, checkout (3 bước, chốt giá qua /product/private/purchase), login, register, verify, account
└── admin/         /admin (ADMIN, SELLER): sản phẩm + SKU + ảnh + trạng thái; danh mục, thương hiệu, thuộc tính (ADMIN)
```

Dữ liệu mẫu: `database/mysql/04_seed_demo_products.sql` (8 sản phẩm, chưa có ảnh - thêm URL ở trang quản trị).

Còn TODO: upload ảnh (file-service), giỏ hàng trên server (cart-service), tạo đơn (order-service), tồn kho (inventory-service).
