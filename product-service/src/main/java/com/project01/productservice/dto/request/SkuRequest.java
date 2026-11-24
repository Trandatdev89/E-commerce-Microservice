package com.project01.productservice.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SkuRequest {
    @NotBlank(message = "Mã SKU không được để trống")
    @Size(max = 64, message = "Mã SKU tối đa 64 ký tự")
    private String skuCode;
    @NotBlank(message = "Tên biến thể không được để trống")
    private String name;
    @NotNull(message = "Giá bán không được để trống")
    @PositiveOrZero(message = "Giá bán phải >= 0")
    private BigDecimal price;
    /** Giá gốc để hiển thị gạch ngang, phải >= giá bán */
    private BigDecimal compareAtPrice;
    @PositiveOrZero(message = "Khối lượng phải >= 0")
    private Integer weightGram;
    /** id trong prd_attribute_value, mỗi thuộc tính tối đa 1 giá trị, vd [Đỏ, L] */
    @Builder.Default
    private List<Long> attributeValueIds = new ArrayList<>();
}
