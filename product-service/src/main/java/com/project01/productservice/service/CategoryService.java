package com.project01.productservice.service;

import com.project01.productservice.dto.request.CategoryRequest;
import com.project01.productservice.dto.response.CategoryResponse;
import com.project01.productservice.entity.Category;

import java.util.List;
import java.util.Set;

public interface CategoryService {

    /** Cây danh mục. activeOnly = true cho khách (ẩn danh mục bị tắt và toàn bộ nhánh con của nó) */
    List<CategoryResponse> getTree(boolean activeOnly);

    /** Danh sách phẳng cho trang quản trị (gồm cả danh mục bị tắt) */
    List<CategoryResponse> getAll();

    CategoryResponse create(CategoryRequest request);

    CategoryResponse update(Long id, CategoryRequest request);

    /** Ẩn danh mục (không xóa cứng vì sản phẩm cũ vẫn tham chiếu) */
    void deactivate(Long id);

    Category getById(Long id);

    /** id của danh mục và toàn bộ danh mục con cháu, dùng khi lọc sản phẩm theo danh mục */
    Set<Long> getSelfAndDescendantIds(Long categoryId);

    /** Đường dẫn từ danh mục gốc tới danh mục này (breadcrumb) */
    List<CategoryResponse> getPath(Long categoryId);
}
