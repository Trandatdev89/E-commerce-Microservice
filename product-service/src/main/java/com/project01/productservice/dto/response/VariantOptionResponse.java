package com.project01.productservice.dto.response;

import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Các lựa chọn để FE vẽ bộ chọn biến thể, gom từ các SKU đang bán.
 * Vd { attributeName: "Màu sắc", values: [Đen, Đỏ] }
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VariantOptionResponse {
    private Long attributeId;
    private String attributeCode;
    private String attributeName;
    @Builder.Default
    private List<AttributeValueResponse> values = new ArrayList<>();
}
