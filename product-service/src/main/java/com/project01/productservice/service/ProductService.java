package com.project01.productservice.service;

import com.project01.common.core.dto.response.PageResponse;
import com.project01.productservice.dto.request.ProductImageRequest;
import com.project01.productservice.dto.request.ProductRequest;
import com.project01.productservice.dto.request.ProductSearchRequest;
import com.project01.contract.product.dto.PurchaseItemRequest;
import com.project01.productservice.entity.ProductStatus;
import com.project01.productservice.dto.response.ProductDetailResponse;
import com.project01.productservice.dto.response.ProductImageResponse;
import com.project01.productservice.dto.response.ProductSummaryResponse;
import com.project01.contract.product.dto.PurchaseItemResponse;

import java.util.List;

public interface ProductService {

    /** Tìm kiếm cho khách: luôn chỉ lấy sản phẩm ACTIVE và có giá, bỏ qua tham số status */
    PageResponse<ProductSummaryResponse> searchPublic(ProductSearchRequest request);

    /** Tìm kiếm cho quản trị: xem được mọi trạng thái, lọc theo status nếu có */
    PageResponse<ProductSummaryResponse> searchAdmin(ProductSearchRequest request);

    ProductDetailResponse getPublicById(Long id);

    ProductDetailResponse getPublicBySlug(String slug);

    ProductDetailResponse getAdminById(Long id);

    ProductDetailResponse create(ProductRequest request);

    ProductDetailResponse update(Long id, ProductRequest request);

    ProductDetailResponse changeStatus(Long id, ProductStatus status);

    ProductImageResponse addImage(Long productId, ProductImageRequest request);

    void deleteImage(Long productId, Long imageId);

    /** Chốt giá cho order-service (chưa trừ tồn kho - phần đó thuộc inventory-service) */
    List<PurchaseItemResponse> purchase(List<PurchaseItemRequest> request);
}
