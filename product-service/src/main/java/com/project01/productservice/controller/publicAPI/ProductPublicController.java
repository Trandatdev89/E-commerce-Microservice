package com.project01.productservice.controller.publicapi;

import com.project01.common.core.dto.response.PageResponse;
import com.project01.common.core.dto.response.ResponseData;
import com.project01.productservice.dto.request.ProductSearchRequest;
import com.project01.productservice.dto.response.ProductDetailResponse;
import com.project01.productservice.dto.response.ProductSummaryResponse;
import com.project01.contract.product.dto.SkuResponse;
import com.project01.productservice.service.ProductService;
import com.project01.productservice.service.SkuService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** API sản phẩm cho khách, không cần đăng nhập (gateway để /product/public/** là public) */
@RestController
@RequiredArgsConstructor
@RequestMapping("/public")
public class ProductPublicController {

    private final ProductService productService;
    private final SkuService skuService;

    @GetMapping("/products")
    @Operation(summary = "Tìm kiếm / lọc sản phẩm",
            description = "Chỉ trả sản phẩm đang bán. Lọc theo keyword, categoryId (gồm danh mục con), brandId, "
                    + "minPrice / maxPrice, attributeValueIds; sắp xếp NEWEST | PRICE_ASC | PRICE_DESC | NAME_ASC; phân trang page/size")
    public ResponseData<PageResponse<ProductSummaryResponse>> search(@Valid @ModelAttribute ProductSearchRequest request) {
        return new ResponseData<PageResponse<ProductSummaryResponse>>().success(productService.searchPublic(request));
    }

    @GetMapping("/products/{id}")
    @Operation(summary = "Chi tiết sản phẩm theo id", description = "Kèm ảnh, SKU đang bán, bộ chọn biến thể và breadcrumb danh mục")
    public ResponseData<ProductDetailResponse> getById(@PathVariable(name = "id") Long id) {
        return new ResponseData<ProductDetailResponse>().success(productService.getPublicById(id));
    }

    @GetMapping("/products/slug/{slug}")
    @Operation(summary = "Chi tiết sản phẩm theo slug", description = "Dùng cho URL thân thiện SEO, vd /san-pham/ao-polo-nam")
    public ResponseData<ProductDetailResponse> getBySlug(@PathVariable(name = "slug") String slug) {
        return new ResponseData<ProductDetailResponse>().success(productService.getPublicBySlug(slug));
    }

    @GetMapping("/skus")
    @Operation(summary = "Chi tiết nhiều SKU",
            description = "Giỏ hàng gọi để lấy tên, ảnh, giá hiện tại theo danh sách sku id, vd ?ids=1,2,3")
    public ResponseData<List<SkuResponse>> getSkusByIds(@RequestParam(name = "ids") List<Long> ids) {
        return new ResponseData<List<SkuResponse>>().success(skuService.getByIds(ids));
    }
}
