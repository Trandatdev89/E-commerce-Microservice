package com.project01.productservice.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.project01.contract.product.dto.SkuResponse;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductDetailResponse {
    private Long id;
    private String name;
    private String slug;
    private String description;
    private String status;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private Long categoryId;
    private String categoryName;
    /** Đường dẫn danh mục từ gốc tới danh mục của sản phẩm, để hiển thị breadcrumb */
    @Builder.Default
    private List<CategoryResponse> categoryPath = new ArrayList<>();
    private Long brandId;
    private String brandName;
    @Builder.Default
    private List<ProductImageResponse> images = new ArrayList<>();
    @Builder.Default
    private List<SkuResponse> skus = new ArrayList<>();
    @Builder.Default
    private List<VariantOptionResponse> options = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
