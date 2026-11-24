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
public class ProductImageRequest {
    // TODO(file-service): client sẽ upload qua file-service rồi gửi fileId; tạm thời nhận URL ảnh có sẵn
    @NotBlank(message = "URL ảnh không được để trống")
    @Size(max = 500, message = "URL ảnh tối đa 500 ký tự")
    private String url;
    /** NULL nếu là ảnh chung của sản phẩm */
    private Long skuId;
    @PositiveOrZero(message = "Thứ tự hiển thị phải >= 0")
    private Integer sortOrder;
}
