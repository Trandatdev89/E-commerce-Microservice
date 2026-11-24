package com.project01.productservice.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 1 dòng trong danh sách / kết quả tìm kiếm sản phẩm */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductSummaryResponse {
    private Long id;
    private String name;
    private String slug;
    private String status;
    private String imageUrl;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private Long categoryId;
    private String categoryName;
    private Long brandId;
    private String brandName;
    private LocalDateTime createdAt;
}
