package com.project01.inventoryservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/** Tồn kho của 1 SKU: tổng + chi tiết từng kho */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkuStockResponse {
    private Long skuId;
    private Integer totalOnHand;
    private Integer totalReserved;
    private Integer totalAvailable;
    @Builder.Default
    private List<StockResponse> warehouses = new ArrayList<>();
}
