package com.project01.inventoryservice.dto.response;

import com.project01.inventoryservice.enums.MovementType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockMovementResponse {
    private Long id;
    private Long skuId;
    private Long warehouseId;
    private String warehouseCode;
    private MovementType type;
    private Integer quantity;
    /** Số có dấu để hiển thị: +10 / -2 */
    private Integer change;
    private Integer onHandAfter;
    private String refCode;
    private String note;
    private LocalDateTime createdAt;
    private String createdBy;
}
