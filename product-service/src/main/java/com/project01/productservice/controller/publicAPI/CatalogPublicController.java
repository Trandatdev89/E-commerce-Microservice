package com.project01.productservice.controller.publicapi;

import com.project01.common.core.dto.response.ResponseData;
import com.project01.productservice.dto.response.AttributeResponse;
import com.project01.productservice.dto.response.BrandResponse;
import com.project01.productservice.dto.response.CategoryResponse;
import com.project01.productservice.service.AttributeService;
import com.project01.productservice.service.BrandService;
import com.project01.productservice.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Dữ liệu danh mục cho menu và bộ lọc phía khách, chỉ trả mục đang hiển thị */
@RestController
@RequiredArgsConstructor
@RequestMapping("/public")
public class CatalogPublicController {

    private final CategoryService categoryService;
    private final BrandService brandService;
    private final AttributeService attributeService;

    @GetMapping("/categories")
    @Operation(summary = "Cây danh mục", description = "Danh mục bị ẩn thì cả nhánh con của nó cũng bị ẩn")
    public ResponseData<List<CategoryResponse>> getCategoryTree() {
        return new ResponseData<List<CategoryResponse>>().success(categoryService.getTree(true));
    }

    @GetMapping("/brands")
    @Operation(summary = "Danh sách thương hiệu")
    public ResponseData<List<BrandResponse>> getBrands() {
        return new ResponseData<List<BrandResponse>>().success(brandService.getAll(true));
    }

    @GetMapping("/attributes")
    @Operation(summary = "Thuộc tính và giá trị", description = "Dùng để vẽ bộ lọc, vd Màu sắc: Đen, Đỏ; Kích cỡ: S, M, L")
    public ResponseData<List<AttributeResponse>> getAttributes() {
        return new ResponseData<List<AttributeResponse>>().success(attributeService.getAll(true));
    }
}
