package com.project01.productservice.repository.specification;

import com.project01.productservice.entity.Product;
import com.project01.productservice.entity.ProductStatus;
import com.project01.productservice.entity.Sku;
import com.project01.productservice.entity.SkuAttributeValue;
import com.project01.productservice.entity.SkuStatus;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Locale;

/**
 * Các điều kiện lọc sản phẩm, ghép bằng Specification.where(...).and(...).
 * Điều kiện nào có tham số null / rỗng thì trả null, Spring Data tự bỏ qua.
 */
public final class ProductSpecification {

    private ProductSpecification() {
    }

    public static Specification<Product> hasStatus(ProductStatus status) {
        return status == null ? null : (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    /** Tìm theo tên, không phân biệt hoa thường. Tìm kiếm full-text tiếng Việt tốt hơn sẽ làm ở search-service */
    public static Specification<Product> nameContains(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return null;
        }
        String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
        return (root, query, cb) -> cb.like(cb.lower(root.get("name")), pattern, '\\');
    }

    public static Specification<Product> inCategories(Collection<Long> categoryIds) {
        return CollectionUtils.isEmpty(categoryIds) ? null : (root, query, cb) -> root.get("categoryId").in(categoryIds);
    }

    public static Specification<Product> hasBrand(Long brandId) {
        return brandId == null ? null : (root, query, cb) -> cb.equal(root.get("brandId"), brandId);
    }

    /**
     * Khoảng giá [minPrice, maxPrice] giao với khoảng giá của sản phẩm [product.minPrice, product.maxPrice].
     * Dùng 2 cột lưu sẵn trên prd_product nên không phải join sang prd_sku.
     */
    public static Specification<Product> priceBetween(BigDecimal minPrice, BigDecimal maxPrice) {
        if (minPrice == null && maxPrice == null) {
            return null;
        }
        return (root, query, cb) -> {
            var predicate = cb.isNotNull(root.get("minPrice"));
            if (maxPrice != null) {
                predicate = cb.and(predicate, cb.lessThanOrEqualTo(root.get("minPrice"), maxPrice));
            }
            if (minPrice != null) {
                predicate = cb.and(predicate, cb.greaterThanOrEqualTo(root.get("maxPrice"), minPrice));
            }
            return predicate;
        };
    }

    /** Có giá bán (ít nhất 1 SKU ACTIVE) - điều kiện bắt buộc để hiện cho khách */
    public static Specification<Product> hasPrice() {
        return (root, query, cb) -> cb.isNotNull(root.get("minPrice"));
    }

    /**
     * Có ít nhất 1 SKU đang bán mang 1 trong các giá trị thuộc tính, vd "màu Đỏ hoặc Xanh".
     * EXISTS (select 1 from SkuAttributeValue sav, Sku s where sav.skuId = s.id and s.productId = p.id ...)
     */
    public static Specification<Product> hasAnyAttributeValue(Collection<Long> attributeValueIds) {
        if (CollectionUtils.isEmpty(attributeValueIds)) {
            return null;
        }
        return (root, query, cb) -> {
            Subquery<Long> subquery = query.subquery(Long.class);
            Root<SkuAttributeValue> link = subquery.from(SkuAttributeValue.class);
            Root<Sku> sku = subquery.from(Sku.class);
            subquery.select(sku.get("id")).where(
                    cb.equal(link.get("skuId"), sku.get("id")),
                    cb.equal(sku.get("productId"), root.get("id")),
                    cb.equal(sku.get("status"), SkuStatus.ACTIVE),
                    link.get("attributeValueId").in(attributeValueIds));
            return cb.exists(subquery);
        };
    }
}
