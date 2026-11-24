package com.project01.productservice.dto.request;

import com.project01.productservice.entity.SkuStatus;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SkuStatusRequest {
    @NotNull(message = "Trạng thái không được để trống")
    private SkuStatus status;
}
