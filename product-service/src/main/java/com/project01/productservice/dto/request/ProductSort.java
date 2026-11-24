package com.project01.productservice.dto.request;

import org.springframework.data.domain.Sort;

/** Kiểu sắp xếp danh sách sản phẩm */
public enum ProductSort {
    NEWEST(Sort.by(Sort.Direction.DESC, "createdAt")),
    PRICE_ASC(Sort.by(Sort.Direction.ASC, "minPrice")),
    PRICE_DESC(Sort.by(Sort.Direction.DESC, "minPrice")),
    NAME_ASC(Sort.by(Sort.Direction.ASC, "name"));

    private final Sort sort;

    ProductSort(Sort sort) {
        this.sort = sort;
    }

    /** Thêm sắp xếp theo id để thứ tự ổn định giữa các trang khi giá trị chính bằng nhau */
    public Sort toSort() {
        return sort.and(Sort.by(Sort.Direction.DESC, "id"));
    }
}
