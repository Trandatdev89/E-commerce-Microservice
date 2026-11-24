package com.project01.productservice.dto.request;

import com.project01.productservice.entity.ProductStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Tham số tìm kiếm sản phẩm, nhận qua query string.
 * Vd: ?keyword=ao&categoryId=3&minPrice=100000&maxPrice=500000&attributeValueIds=3,7&sort=PRICE_ASC&page=0&size=20
 * <p>
 * Không dùng @Builder: Spring bind query string bằng constructor không tham số + setter, nên giá trị mặc định
 * phải khởi tạo trực tiếp trên field (với @Builder.Default có thể bị bỏ qua).
 */
@Data
@NoArgsConstructor
public class ProductSearchRequest {
    private String keyword;
    /** Lọc theo danh mục, bao gồm cả các danh mục con */
    private Long categoryId;
    private Long brandId;
    @PositiveOrZero(message = "minPrice phải >= 0")
    private BigDecimal minPrice;
    @PositiveOrZero(message = "maxPrice phải >= 0")
    private BigDecimal maxPrice;
    /** Sản phẩm có ít nhất 1 SKU đang bán mang 1 trong các giá trị này, vd Đỏ hoặc Xanh */
    private List<Long> attributeValueIds;
    /** Chỉ dùng cho API quản trị; API public luôn là ACTIVE */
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
