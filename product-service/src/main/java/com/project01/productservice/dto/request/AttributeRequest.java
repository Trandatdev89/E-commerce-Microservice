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
public class AttributeRequest {
    @NotBlank(message = "Mã thuộc tính không được để trống")
    @Pattern(regexp = "^[A-Z][A-Z0-9_]{1,49}$", message = "Mã thuộc tính viết HOA, không dấu, vd COLOR, SIZE")
    private String code;
    @NotBlank(message = "Tên thuộc tính không được để trống")
    private String name;
    @PositiveOrZero(message = "Thứ tự hiển thị phải >= 0")
    private Integer sortOrder;
    private Boolean isActive;
}
