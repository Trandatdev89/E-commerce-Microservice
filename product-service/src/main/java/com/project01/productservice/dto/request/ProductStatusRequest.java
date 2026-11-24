package com.project01.productservice.dto.request;

import com.project01.productservice.entity.ProductStatus;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductStatusRequest {
    @NotNull(message = "Trạng thái không được để trống")
    private ProductStatus status;
}
