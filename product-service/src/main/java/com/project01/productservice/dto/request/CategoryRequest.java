package com.project01.productservice.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CategoryRequest {
    /** NULL nếu là danh mục gốc */
    private Long parentId;
    @NotBlank(message = "Tên danh mục không được để trống")
    @Size(max = 150, message = "Tên danh mục tối đa 150 ký tự")
    private String name;
    // TODO(file-service): đổi sang imageFileId khi có file-service, tạm nhận URL ảnh
    private String imageUrl;
    @PositiveOrZero(message = "Thứ tự hiển thị phải >= 0")
    private Integer sortOrder;
    /** Mặc định true khi tạo mới */
    private Boolean isActive;
}
