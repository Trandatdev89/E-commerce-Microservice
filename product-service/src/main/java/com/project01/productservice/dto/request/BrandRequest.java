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
public class BrandRequest {
    @NotBlank(message = "Tên thương hiệu không được để trống")
    @Size(max = 150, message = "Tên thương hiệu tối đa 150 ký tự")
    private String name;
    // TODO(file-service): đổi sang logoFileId khi có file-service, tạm nhận URL logo
    private String logoUrl;
    private Boolean isActive;
}
