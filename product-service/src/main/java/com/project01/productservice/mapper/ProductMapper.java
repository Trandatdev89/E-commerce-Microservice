package com.project01.productservice.mapper;

import com.project01.productservice.dto.response.*;
import com.project01.productservice.entity.*;
import com.project01.productservice.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import com.project01.contract.product.dto.PurchaseItemResponse;
import com.project01.contract.product.dto.SkuAttributeResponse;
import com.project01.contract.product.dto.SkuResponse;

/**
 * Ghép dữ liệu từ nhiều bảng thành response. Entity không có quan hệ JPA nên mỗi bảng liên quan
 * được lấy 1 lần theo danh sách id (tránh N+1) rồi ghép trong bộ nhớ.
 */
@Component
@RequiredArgsConstructor
public class ProductMapper {

    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final ProductRepository productRepository;
    private final SkuRepository skuRepository;
    private final ProductImageRepository productImageRepository;
    private final SkuAttributeValueRepository skuAttributeValueRepository;
    private final AttributeValueRepository attributeValueRepository;
    private final AttributeRepository attributeRepository;

    // ---------------------------------------------------------------- danh sách

    public List<ProductSummaryResponse> toSummaries(List<Product> products) {
        if (products.isEmpty()) {
            return List.of();
        }
        List<Long> productIds = products.stream().map(Product::getId).toList();
        Map<Long, String> categoryNames = categoryNames(products);
        Map<Long, String> brandNames = brandNames(products);
        Map<Long, List<ProductImage>> imagesByProduct = imagesByProduct(productIds);

        return products.stream().map(product -> {
            List<ProductImage> images = imagesByProduct.getOrDefault(product.getId(), List.of());
            return ProductSummaryResponse.builder()
                    .id(product.getId())
                    .name(product.getName())
                    .slug(product.getSlug())
                    .status(product.getStatus().name())
                    .imageUrl(images.isEmpty() ? null : images.get(0).getUrl())
                    .minPrice(product.getMinPrice())
                    .maxPrice(product.getMaxPrice())
                    .categoryId(product.getCategoryId())
                    .categoryName(categoryNames.get(product.getCategoryId()))
                    .brandId(product.getBrandId())
                    .brandName(product.getBrandId() == null ? null : brandNames.get(product.getBrandId()))
                    .createdAt(product.getCreatedAt())
                    .build();
        }).toList();
    }

    // ---------------------------------------------------------------- chi tiết

    /**
     * @param activeSkusOnly true cho khách: chỉ trả SKU đang bán và chỉ gom lựa chọn từ các SKU đó
     */
    public ProductDetailResponse toDetail(Product product, List<CategoryResponse> categoryPath, boolean activeSkusOnly) {
        List<Sku> skus = skuRepository.findAllByProductIdOrderByIdAsc(product.getId()).stream()
                .filter(sku -> !activeSkusOnly || sku.getStatus() == SkuStatus.ACTIVE)
                .toList();
        List<ProductImage> images = imagesByProduct(List.of(product.getId())).getOrDefault(product.getId(), List.of());
        Map<Long, List<SkuAttributeResponse>> attributesBySku = attributesBySku(skus);

        String brandName = product.getBrandId() == null ? null
                : brandRepository.findById(product.getBrandId()).map(Brand::getName).orElse(null);
        String categoryName = categoryPath.isEmpty() ? null : categoryPath.get(categoryPath.size() - 1).getName();

        return ProductDetailResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .slug(product.getSlug())
                .description(product.getDescription())
                .status(product.getStatus().name())
                .minPrice(product.getMinPrice())
                .maxPrice(product.getMaxPrice())
                .categoryId(product.getCategoryId())
                .categoryName(categoryName)
                .categoryPath(categoryPath)
                .brandId(product.getBrandId())
                .brandName(brandName)
                .images(images.stream().map(this::toImageResponse).toList())
                .skus(skus.stream()
                        .map(sku -> toSkuResponse(sku, product, images, attributesBySku.getOrDefault(sku.getId(), List.of())))
                        .toList())
                .options(variantOptions(attributesBySku.values()))
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }

    // ---------------------------------------------------------------- SKU

    /** Chi tiết danh sách SKU kèm tên sản phẩm, ảnh, thuộc tính (giỏ hàng, trang quản trị SKU) */
    public List<SkuResponse> toSkuResponses(List<Sku> skus) {
        if (skus.isEmpty()) {
            return List.of();
        }
        List<Long> productIds = skus.stream().map(Sku::getProductId).distinct().toList();
        Map<Long, Product> productById = productRepository.findAllById(productIds).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));
        Map<Long, List<ProductImage>> imagesByProduct = imagesByProduct(productIds);
        Map<Long, List<SkuAttributeResponse>> attributesBySku = attributesBySku(skus);

        return skus.stream()
                .map(sku -> toSkuResponse(sku, productById.get(sku.getProductId()),
                        imagesByProduct.getOrDefault(sku.getProductId(), List.of()),
                        attributesBySku.getOrDefault(sku.getId(), List.of())))
                .toList();
    }

    public PurchaseItemResponse toPurchaseItemResponse(Sku sku, Product product, String imageUrl, Integer quantity) {
        return PurchaseItemResponse.builder()
                .skuId(sku.getId())
                .skuCode(sku.getSkuCode())
                .productId(product.getId())
                .productName(product.getName())
                .skuName(sku.getName())
                .imageUrl(imageUrl)
                .unitPrice(sku.getPrice())
                .quantity(quantity)
                .lineTotal(sku.getPrice().multiply(BigDecimal.valueOf(quantity)))
                .build();
    }

    public ProductImageResponse toImageResponse(ProductImage image) {
        return ProductImageResponse.builder()
                .id(image.getId())
                .url(image.getUrl())
                .skuId(image.getSkuId())
                .sortOrder(image.getSortOrder())
                .build();
    }

    public Map<Long, List<ProductImage>> imagesByProduct(Collection<Long> productIds) {
        return productImageRepository.findAllByProductIdInOrderBySortOrderAscIdAsc(productIds).stream()
                .collect(Collectors.groupingBy(ProductImage::getProductId, LinkedHashMap::new, Collectors.toList()));
    }

    /** Ảnh riêng của SKU nếu có, không thì lấy ảnh đại diện của sản phẩm */
    public String imageOfSku(Sku sku, List<ProductImage> productImages) {
        return productImages.stream()
                .filter(image -> sku.getId().equals(image.getSkuId()))
                .findFirst()
                .or(() -> productImages.stream().findFirst())
                .map(ProductImage::getUrl)
                .orElse(null);
    }

    // ---------------------------------------------------------------- helpers

    private SkuResponse toSkuResponse(Sku sku, Product product, List<ProductImage> productImages,
                                      List<SkuAttributeResponse> attributes) {
        return SkuResponse.builder()
                .id(sku.getId())
                .productId(sku.getProductId())
                .productName(product == null ? null : product.getName())
                .skuCode(sku.getSkuCode())
                .name(sku.getName())
                .price(sku.getPrice())
                .compareAtPrice(sku.getCompareAtPrice())
                .weightGram(sku.getWeightGram())
                .status(sku.getStatus().name())
                .imageUrl(imageOfSku(sku, productImages))
                .attributes(attributes)
                .build();
    }

    /** Thuộc tính của từng SKU dạng đọc được: COLOR = Đỏ, SIZE = L */
    private Map<Long, List<SkuAttributeResponse>> attributesBySku(List<Sku> skus) {
        if (skus.isEmpty()) {
            return Map.of();
        }
        List<SkuAttributeValue> links = skuAttributeValueRepository.findAllBySkuIdIn(skus.stream().map(Sku::getId).toList());
        Map<Long, AttributeValue> valueById = attributeValueRepository
                .findAllById(links.stream().map(SkuAttributeValue::getAttributeValueId).distinct().toList())
                .stream().collect(Collectors.toMap(AttributeValue::getId, Function.identity()));
        Map<Long, Attribute> attributeById = attributeRepository
                .findAllById(valueById.values().stream().map(AttributeValue::getAttributeId).distinct().toList())
                .stream().collect(Collectors.toMap(Attribute::getId, Function.identity()));

        Map<Long, List<SkuAttributeResponse>> result = new HashMap<>();
        for (SkuAttributeValue link : links) {
            AttributeValue value = valueById.get(link.getAttributeValueId());
            Attribute attribute = value == null ? null : attributeById.get(value.getAttributeId());
            if (value == null || attribute == null) {
                continue;
            }
            result.computeIfAbsent(link.getSkuId(), id -> new ArrayList<>()).add(SkuAttributeResponse.builder()
                    .attributeId(attribute.getId())
                    .attributeCode(attribute.getCode())
                    .attributeName(attribute.getName())
                    .valueId(value.getId())
                    .value(value.getValue())
                    .build());
        }
        // Thứ tự thuộc tính cố định (theo sortOrder của thuộc tính) cho mọi SKU
        result.values().forEach(list -> list.sort(Comparator.comparing(
                (SkuAttributeResponse item) -> attributeById.get(item.getAttributeId()).getSortOrder())
                .thenComparing(SkuAttributeResponse::getAttributeId)));
        return result;
    }

    /** Gom các giá trị thuộc tính xuất hiện trong SKU thành bộ chọn biến thể cho FE */
    private List<VariantOptionResponse> variantOptions(Collection<List<SkuAttributeResponse>> skuAttributes) {
        Map<Long, VariantOptionResponse> options = new LinkedHashMap<>();
        Map<Long, Set<Long>> addedValues = new HashMap<>();
        skuAttributes.stream().flatMap(List::stream).forEach(item -> {
            VariantOptionResponse option = options.computeIfAbsent(item.getAttributeId(), id -> VariantOptionResponse.builder()
                    .attributeId(item.getAttributeId())
                    .attributeCode(item.getAttributeCode())
                    .attributeName(item.getAttributeName())
                    .build());
            if (addedValues.computeIfAbsent(item.getAttributeId(), id -> new HashSet<>()).add(item.getValueId())) {
                option.getValues().add(AttributeValueResponse.builder()
                        .id(item.getValueId())
                        .attributeId(item.getAttributeId())
                        .value(item.getValue())
                        .build());
            }
        });
        return new ArrayList<>(options.values());
    }

    private Map<Long, String> categoryNames(List<Product> products) {
        return categoryRepository.findAllById(products.stream().map(Product::getCategoryId).distinct().toList())
                .stream().collect(Collectors.toMap(Category::getId, Category::getName));
    }

    private Map<Long, String> brandNames(List<Product> products) {
        return brandRepository.findAllById(products.stream().map(Product::getBrandId).filter(Objects::nonNull).distinct().toList())
                .stream().collect(Collectors.toMap(Brand::getId, Brand::getName));
    }
}
