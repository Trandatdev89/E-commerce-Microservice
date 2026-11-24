package com.project01.contract.order.event;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Một dòng hàng trong đơn (giá đã chốt).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderLineItem {
    private Long skuId;
    private String skuCode;
    private String productName;
    private String skuName;
    private String imageUrl;
    private BigDecimal unitPrice;
    private Integer quantity;
    private BigDecimal lineTotal;
}
