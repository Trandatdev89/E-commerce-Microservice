package com.project01.contract.inventory.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Một dòng giữ hàng: SKU nào, giữ ở kho nào, bao nhiêu (1 SKU có thể giữ ở nhiều kho) */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationLineResponse {
    private Long skuId;
    private Long warehouseId;
    private String warehouseCode;
    private Integer quantity;
}
