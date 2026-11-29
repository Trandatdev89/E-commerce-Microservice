package com.project01.inventoryservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** Tồn kho của 1 SKU tại 1 kho (trang quản trị) */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockResponse {
    private Long id;
    private Long skuId;
    private Long warehouseId;
    private String warehouseCode;
    private String warehouseName;
    private Integer onHand;
    private Integer reserved;
    private Integer available;
    private boolean lowStock;
    private LocalDateTime updatedAt;
    private String updatedBy;
}
