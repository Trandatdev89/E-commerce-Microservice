package com.project01.contract.product.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Thông tin một SKU (biến thể bán được), dùng cho trang sản phẩm và cho cart-service lấy giá / tên / ảnh.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkuResponse {
    private Long id;
    private Long productId;
    private String productName;
    private String skuCode;
    /** Tên biến thể, vd "Đen / 256GB" */
    private String name;
    private BigDecimal price;
    /** Giá gốc để hiển thị gạch ngang, null nếu không giảm */
    private BigDecimal compareAtPrice;
    private Integer weightGram;
    /** ACTIVE | INACTIVE */
    private String status;
    private String imageUrl;
    @Builder.Default
    private List<SkuAttributeResponse> attributes = new ArrayList<>();
}
