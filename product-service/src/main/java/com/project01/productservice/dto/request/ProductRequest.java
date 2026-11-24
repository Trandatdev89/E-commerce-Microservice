package com.project01.productservice.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Thông tin sản phẩm gốc. Sản phẩm mới luôn ở DRAFT, đổi trạng thái bằng API riêng. Giá nằm ở SKU. */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductRequest {
    @NotBlank(message = "Tên sản phẩm không được để trống")
    @Size(max = 255, message = "Tên sản phẩm tối đa 255 ký tự")
    private String name;
    private String description;
    @NotNull(message = "Phải chọn danh mục")
    private Long categoryId;
    private Long brandId;
}
