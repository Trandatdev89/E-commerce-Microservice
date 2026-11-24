package com.project01.productservice.controller.admin;

import com.project01.common.core.dto.response.PageResponse;
import com.project01.common.core.dto.response.ResponseData;
import com.project01.productservice.dto.request.*;
import com.project01.productservice.dto.response.*;
import com.project01.productservice.entity.ProductStatus;
import com.project01.productservice.service.ProductService;
import com.project01.productservice.service.SkuService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import com.project01.contract.product.dto.SkuResponse;

/**
 * Quản lý sản phẩm, SKU, ảnh cho ADMIN và SELLER.
 * Lưu ý: chưa có khái niệm shop nên SELLER đang sửa được mọi sản phẩm; khi làm seller-service
 * cần thêm shop_id vào prd_product và kiểm tra quyền sở hữu.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/private")
@PreAuthorize("hasAnyRole('ADMIN','SELLER')")
public class ProductAdminController {

    private final ProductService productService;
    private final SkuService skuService;

    // ---------------------------------------------------------------- sản phẩm

    @GetMapping("/products")
    @Operation(summary = "Tìm kiếm sản phẩm (quản trị)", description = "Xem được mọi trạng thái; lọc thêm theo status")
    public ResponseData<PageResponse<ProductSummaryResponse>> search(@Valid @ModelAttribute ProductSearchRequest request) {
        return new ResponseData<PageResponse<ProductSummaryResponse>>().success(productService.searchAdmin(request));
    }

    @GetMapping("/products/{id}")
    @Operation(summary = "Chi tiết sản phẩm (quản trị)", description = "Gồm cả SKU ngừng bán")
    public ResponseData<ProductDetailResponse> getById(@PathVariable(name = "id") Long id) {
        return new ResponseData<ProductDetailResponse>().success(productService.getAdminById(id));
    }

    @PostMapping("/products")
    @Operation(summary = "Tạo sản phẩm", description = "Sản phẩm mới ở DRAFT. Thêm SKU + ảnh rồi chuyển ACTIVE để hiện cho khách")
    public ResponseData<ProductDetailResponse> create(@Valid @RequestBody ProductRequest request) {
        return new ResponseData<ProductDetailResponse>().success(productService.create(request));
    }

    @PutMapping("/products/{id}")
    @Operation(summary = "Sửa thông tin sản phẩm")
    public ResponseData<ProductDetailResponse> update(@PathVariable(name = "id") Long id,
                                                      @Valid @RequestBody ProductRequest request) {
        return new ResponseData<ProductDetailResponse>().success(productService.update(id, request));
    }

    @PatchMapping("/products/{id}/status")
    @Operation(summary = "Đổi trạng thái sản phẩm", description = "DRAFT | ACTIVE | HIDDEN. Chuyển ACTIVE cần ít nhất 1 SKU đang bán")
    public ResponseData<ProductDetailResponse> changeStatus(@PathVariable(name = "id") Long id,
                                                            @Valid @RequestBody ProductStatusRequest request) {
        return new ResponseData<ProductDetailResponse>().success(productService.changeStatus(id, request.getStatus()));
    }

    @DeleteMapping("/products/{id}")
    @Operation(summary = "Ẩn sản phẩm", description = "Chuyển sang HIDDEN, không xóa cứng vì đơn hàng cũ còn tham chiếu")
    public ResponseData<Void> hide(@PathVariable(name = "id") Long id) {
        productService.changeStatus(id, ProductStatus.HIDDEN);
        return new ResponseData<Void>().success();
    }

    // ---------------------------------------------------------------- SKU

    @GetMapping("/products/{productId}/skus")
    @Operation(summary = "Danh sách SKU của sản phẩm")
    public ResponseData<List<SkuResponse>> getSkus(@PathVariable(name = "productId") Long productId) {
        return new ResponseData<List<SkuResponse>>().success(skuService.getByProduct(productId));
    }

    @PostMapping("/products/{productId}/skus")
    @Operation(summary = "Thêm SKU", description = "Mỗi SKU có giá riêng và tổ hợp thuộc tính riêng, vd Đỏ / L")
    public ResponseData<SkuResponse> createSku(@PathVariable(name = "productId") Long productId,
                                               @Valid @RequestBody SkuRequest request) {
        return new ResponseData<SkuResponse>().success(skuService.create(productId, request));
    }

    @PutMapping("/skus/{skuId}")
    @Operation(summary = "Sửa SKU", description = "Sửa giá / thuộc tính; khoảng giá của sản phẩm tự tính lại")
    public ResponseData<SkuResponse> updateSku(@PathVariable(name = "skuId") Long skuId,
                                               @Valid @RequestBody SkuRequest request) {
        return new ResponseData<SkuResponse>().success(skuService.update(skuId, request));
    }

    @PatchMapping("/skus/{skuId}/status")
    @Operation(summary = "Đổi trạng thái SKU", description = "ACTIVE | INACTIVE")
    public ResponseData<SkuResponse> changeSkuStatus(@PathVariable(name = "skuId") Long skuId,
                                                     @Valid @RequestBody SkuStatusRequest request) {
        return new ResponseData<SkuResponse>().success(skuService.changeStatus(skuId, request.getStatus()));
    }

    // ---------------------------------------------------------------- ảnh

    @PostMapping("/products/{productId}/images")
    @Operation(summary = "Thêm ảnh sản phẩm",
            description = "TODO(file-service): tạm thời nhận URL ảnh có sẵn; sau này nhận fileId upload qua file-service")
    public ResponseData<ProductImageResponse> addImage(@PathVariable(name = "productId") Long productId,
                                                       @Valid @RequestBody ProductImageRequest request) {
        return new ResponseData<ProductImageResponse>().success(productService.addImage(productId, request));
    }

    @DeleteMapping("/products/{productId}/images/{imageId}")
    @Operation(summary = "Xóa ảnh sản phẩm")
    public ResponseData<Void> deleteImage(@PathVariable(name = "productId") Long productId,
                                          @PathVariable(name = "imageId") Long imageId) {
        productService.deleteImage(productId, imageId);
        return new ResponseData<Void>().success();
    }
}
