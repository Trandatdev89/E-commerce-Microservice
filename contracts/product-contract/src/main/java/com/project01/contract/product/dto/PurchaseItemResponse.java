package com.project01.contract.product.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Kết quả chốt giá của một dòng hàng (POST /product/private/purchase). (Tên cũ: PurchaseResponse)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseItemResponse {
    private Long skuId;
    private String skuCode;
    private Long productId;
    private String productName;
    private String skuName;
    private String imageUrl;
    /** Giá hiện tại lấy từ DB, không phải giá client gửi lên */
    private BigDecimal unitPrice;
    private Integer quantity;
    private BigDecimal lineTotal;
}
