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
public class AttributeValueRequest {
    @NotBlank(message = "Giá trị không được để trống")
    @Size(max = 100, message = "Giá trị tối đa 100 ký tự")
    private String value;
    @PositiveOrZero(message = "Thứ tự hiển thị phải >= 0")
    private Integer sortOrder;
    private Boolean isActive;
}
