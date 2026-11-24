package com.project01.contract.product.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Một dòng hàng cần chốt giá: SKU nào, số lượng bao nhiêu. (Tên cũ: PurchaseRequest)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseItemRequest {
    @NotNull(message = "Phải chọn SKU")
    private Long skuId;

    @NotNull(message = "Phải nhập số lượng")
    @Positive(message = "Số lượng phải lớn hơn 0")
    private Integer quantity;
}
