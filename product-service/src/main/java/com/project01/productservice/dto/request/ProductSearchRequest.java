package com.project01.productservice.dto.request;

import com.project01.productservice.entity.ProductStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
public class ProductSearchRequest {
    private String keyword;
    private Long categoryId;
    private Long brandId;
    @PositiveOrZero(message = "minPrice phải >= 0")
    private BigDecimal minPrice;
    @PositiveOrZero(message = "maxPrice phải >= 0")
    private BigDecimal maxPrice;
    private List<Long> attributeValueIds;
    private ProductStatus status;
    private ProductSort sort = ProductSort.NEWEST;
    @Min(value = 0, message = "page phải >= 0")
    private int page = 0;
    @Min(value = 1, message = "size phải >= 1")
    @Max(value = 100, message = "size tối đa 100")
    private int size = 20;

    public ProductSort getSort() {
        return sort == null ? ProductSort.NEWEST : sort;
    }
}
