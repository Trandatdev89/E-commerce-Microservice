package com.project01.contract.inventory.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Số lượng còn bán được của 1 SKU, cộng dồn các kho đang hoạt động */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockAvailabilityResponse {
    private Long skuId;
    /** on_hand - reserved */
    private Integer available;
    private boolean inStock;
}
