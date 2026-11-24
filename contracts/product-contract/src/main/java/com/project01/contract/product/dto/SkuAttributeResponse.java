package com.project01.contract.product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Một thuộc tính của SKU, vd Màu sắc = Đen.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkuAttributeResponse {
    private Long attributeId;
    private String attributeCode;
    private String attributeName;
    private Long valueId;
    private String value;
}
