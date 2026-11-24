package com.project01.productservice.service.impl;

import com.project01.common.core.dto.response.PageResponse;
import com.project01.common.core.exception.BusinessException;
import com.project01.productservice.dto.request.ProductImageRequest;
import com.project01.productservice.dto.request.ProductRequest;
import com.project01.productservice.dto.request.ProductSearchRequest;
import com.project01.contract.product.dto.PurchaseItemRequest;
import com.project01.productservice.dto.response.ProductDetailResponse;
import com.project01.productservice.dto.response.ProductImageResponse;
import com.project01.productservice.dto.response.ProductSummaryResponse;
import com.project01.contract.product.dto.PurchaseItemResponse;
import com.project01.productservice.entity.*;
import com.project01.productservice.exception.ErrorCode;
import com.project01.productservice.mapper.ProductMapper;
import com.project01.productservice.repository.ProductImageRepository;
import com.project01.productservice.repository.ProductRepository;
import com.project01.productservice.repository.SkuRepository;
import com.project01.productservice.service.BrandService;
import com.project01.productservice.service.CategoryService;
import com.project01.productservice.service.ProductService;
import com.project01.productservice.utils.SlugUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.project01.productservice.repository.specification.ProductSpecification.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final SkuRepository skuRepository;
    private final ProductImageRepository productImageRepository;
    private final CategoryService categoryService;
    private final BrandService brandService;
    private final ProductMapper productMapper;

    // ---------------------------------------------------------------- tìm kiếm

    @Override
    public PageResponse<ProductSummaryResponse> searchPublic(ProductSearchRequest request) {
        return search(request, Specification.where(hasStatus(ProductStatus.ACTIVE)).and(hasPrice()));
    }

    @Override
    public PageResponse<ProductSummaryResponse> searchAdmin(ProductSearchRequest request) {
        return search(request, Specification.where(hasStatus(request.getStatus())));
    }

    private PageResponse<ProductSummaryResponse> search(ProductSearchRequest request, Specification<Product> base) {
        if (request.getMinPrice() != null && request.getMaxPrice() != null
                && request.getMinPrice().compareTo(request.getMaxPrice()) > 0) {
            throw new BusinessException(ErrorCode.PRICE_RANGE_INVALID);
        }
        Set<Long> categoryIds = request.getCategoryId() == null ? null
                : categoryService.getSelfAndDescendantIds(request.getCategoryId());

        Specification<Product> spec = base
                .and(nameContains(request.getKeyword()))
                .and(inCategories(categoryIds))
                .and(hasBrand(request.getBrandId()))
                .and(priceBetween(request.getMinPrice(), request.getMaxPrice()))
                .and(hasAnyAttributeValue(request.getAttributeValueIds()));

        Page<Product> page = productRepository.findAll(spec,
                PageRequest.of(request.getPage(), request.getSize(), request.getSort().toSort()));
        return PageResponse.of(page, productMapper::toSummaries);
    }

    // ---------------------------------------------------------------- chi tiết

    @Override
    public ProductDetailResponse getPublicById(Long id) {
        Product product = productRepository.findByIdAndStatus(id, ProductStatus.ACTIVE)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOTFOUND));
        return productMapper.toDetail(product, categoryService.getPath(product.getCategoryId()), true);
    }

    @Override
    public ProductDetailResponse getPublicBySlug(String slug) {
        Product product = productRepository.findBySlugAndStatus(slug, ProductStatus.ACTIVE)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOTFOUND));
        return productMapper.toDetail(product, categoryService.getPath(product.getCategoryId()), true);
    }

    @Override
    public ProductDetailResponse getAdminById(Long id) {
        Product product = findProduct(id);
        return productMapper.toDetail(product, categoryService.getPath(product.getCategoryId()), false);
    }

    // ---------------------------------------------------------------- tạo / sửa

    /** Sản phẩm mới luôn ở DRAFT: thêm SKU, ảnh xong mới chuyển ACTIVE để hiện cho khách */
    @Override
    @Transactional
    public ProductDetailResponse create(ProductRequest request) {
        validateCategoryAndBrand(request);
        Product product = productRepository.save(Product.builder()
                .categoryId(request.getCategoryId())
                .brandId(request.getBrandId())
                .name(request.getName().trim())
                .slug(SlugUtil.toUniqueSlug(request.getName(), productRepository::existsBySlug))
                .description(request.getDescription())
                .status(ProductStatus.DRAFT)
                .build());
        return getAdminById(product.getId());
    }

    @Override
    @Transactional
    public ProductDetailResponse update(Long id, ProductRequest request) {
        Product product = findProduct(id);
        validateCategoryAndBrand(request);
        if (!product.getName().equals(request.getName().trim())) {
            product.setSlug(SlugUtil.toUniqueSlug(request.getName(), productRepository::existsBySlug));
        }
        product.setName(request.getName().trim());
        product.setDescription(request.getDescription());
        product.setCategoryId(request.getCategoryId());
        product.setBrandId(request.getBrandId());
        productRepository.save(product);
        return getAdminById(id);
    }

    /**
     * DRAFT -> ACTIVE: phải có ít nhất 1 SKU đang bán và danh mục đang hiển thị.
     * HIDDEN dùng thay cho xóa cứng (đơn hàng cũ còn tham chiếu SKU).
     */
    @Override
    @Transactional
    public ProductDetailResponse changeStatus(Long id, ProductStatus status) {
        Product product = findProduct(id);
        if (status == ProductStatus.ACTIVE) {
            if (!skuRepository.existsByProductIdAndStatus(id, SkuStatus.ACTIVE)) {
                throw new BusinessException(ErrorCode.PRODUCT_NO_ACTIVE_SKU);
            }
            if (!Boolean.TRUE.equals(categoryService.getById(product.getCategoryId()).getIsActive())) {
                throw new BusinessException(ErrorCode.CATEGORY_INACTIVE);
            }
        }
        product.setStatus(status);
        productRepository.save(product);
        return getAdminById(id);
    }

    // ---------------------------------------------------------------- ảnh

    // TODO(file-service): khi có file-service, nhận fileId thay vì URL, gọi file-service xác nhận file
    //  (TEMP -> ATTACHED) và lưu thêm public_id / objectKey để xóa file thật khi xóa ảnh.
    @Override
    @Transactional
    public ProductImageResponse addImage(Long productId, ProductImageRequest request) {
        findProduct(productId);
        if (request.getSkuId() != null) {
            Sku sku = skuRepository.findById(request.getSkuId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.SKU_NOTFOUND));
            if (!sku.getProductId().equals(productId)) {
                throw new BusinessException(ErrorCode.SKU_NOTFOUND);
            }
        }
        ProductImage image = productImageRepository.save(ProductImage.builder()
                .productId(productId)
                .skuId(request.getSkuId())
                .url(request.getUrl())
                .sortOrder(request.getSortOrder() != null ? request.getSortOrder() : productImageRepository.countByProductId(productId))
                .build());
        return productMapper.toImageResponse(image);
    }

    // TODO(file-service): gửi event / gọi file-service để xóa file thật trên storage
    @Override
    @Transactional
    public void deleteImage(Long productId, Long imageId) {
        ProductImage image = productImageRepository.findByIdAndProductId(imageId, productId)
                .orElseThrow(() -> new BusinessException(ErrorCode.IMAGE_NOTFOUND));
        productImageRepository.delete(image);
    }

    // ---------------------------------------------------------------- chốt giá cho order

    /**
     * Kiểm tra SKU còn bán và trả giá hiện tại lấy từ DB (không tin giá client gửi).
     * Chưa trừ tồn kho - phần giữ hàng sẽ nằm ở inventory-service (inv_reservation).
     */
    @Override
    public List<PurchaseItemResponse> purchase(List<PurchaseItemRequest> request) {
        Map<Long, Integer> quantityBySku = request.stream()
                .collect(Collectors.toMap(PurchaseItemRequest::getSkuId, PurchaseItemRequest::getQuantity, Integer::sum, LinkedHashMap::new));

        Map<Long, Sku> skuById = skuRepository.findAllById(quantityBySku.keySet()).stream()
                .collect(Collectors.toMap(Sku::getId, Function.identity()));
        if (skuById.size() != quantityBySku.size()) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_MATCH);
        }
        List<Long> productIds = skuById.values().stream().map(Sku::getProductId).distinct().toList();
        Map<Long, Product> productById = productRepository.findAllById(productIds).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));
        Map<Long, List<ProductImage>> imagesByProduct = productMapper.imagesByProduct(productIds);

        List<PurchaseItemResponse> responses = new ArrayList<>();
        quantityBySku.forEach((skuId, quantity) -> {
            Sku sku = skuById.get(skuId);
            Product product = productById.get(sku.getProductId());
            if (sku.getStatus() != SkuStatus.ACTIVE || product.getStatus() != ProductStatus.ACTIVE) {
                throw new BusinessException(ErrorCode.PRODUCT_NOT_AVAILABLE);
            }
            String imageUrl = productMapper.imageOfSku(sku, imagesByProduct.getOrDefault(product.getId(), List.of()));
            responses.add(productMapper.toPurchaseItemResponse(sku, product, imageUrl, quantity));
        });
        return responses;
    }

    // ---------------------------------------------------------------- helpers

    private Product findProduct(Long id) {
        return productRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOTFOUND));
    }

    private void validateCategoryAndBrand(ProductRequest request) {
        Category category = categoryService.getById(request.getCategoryId());
        if (!Boolean.TRUE.equals(category.getIsActive())) {
            throw new BusinessException(ErrorCode.CATEGORY_INACTIVE);
        }
        if (request.getBrandId() != null && !Boolean.TRUE.equals(brandService.getById(request.getBrandId()).getIsActive())) {
            throw new BusinessException(ErrorCode.BRAND_INACTIVE);
        }
    }
}
