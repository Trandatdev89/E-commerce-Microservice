package com.project01.productservice.controller.admin;

import com.project01.common.core.dto.response.ResponseData;
import com.project01.productservice.dto.request.AttributeRequest;
import com.project01.productservice.dto.request.AttributeValueRequest;
import com.project01.productservice.dto.request.BrandRequest;
import com.project01.productservice.dto.request.CategoryRequest;
import com.project01.productservice.dto.response.AttributeResponse;
import com.project01.productservice.dto.response.AttributeValueResponse;
import com.project01.productservice.dto.response.BrandResponse;
import com.project01.productservice.dto.response.CategoryResponse;
import com.project01.productservice.service.AttributeService;
import com.project01.productservice.service.BrandService;
import com.project01.productservice.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Quản lý dữ liệu danh mục dùng chung (danh mục, thương hiệu, thuộc tính) - chỉ ADMIN */
@RestController
@RequiredArgsConstructor
@RequestMapping("/private")
@PreAuthorize("hasAnyRole('ADMIN','SELLER')")
public class CatalogAdminController {

    private final CategoryService categoryService;
    private final BrandService brandService;
    private final AttributeService attributeService;

    // ---------------------------------------------------------------- danh mục

    @GetMapping("/categories")
    @Operation(summary = "Danh sách danh mục (quản trị)", description = "Dạng phẳng, gồm cả danh mục bị ẩn")
    public ResponseData<List<CategoryResponse>> getCategories() {
        return new ResponseData<List<CategoryResponse>>().success(categoryService.getAll());
    }

    @GetMapping("/categories/tree")
    @Operation(summary = "Cây danh mục (quản trị)", description = "Gồm cả danh mục bị ẩn")
    public ResponseData<List<CategoryResponse>> getCategoryTree() {
        return new ResponseData<List<CategoryResponse>>().success(categoryService.getTree(false));
    }

    @PostMapping("/categories")
    @Operation(summary = "Tạo danh mục")
    public ResponseData<CategoryResponse> createCategory(@Valid @RequestBody CategoryRequest request) {
        return new ResponseData<CategoryResponse>().success(categoryService.create(request));
    }

    @PutMapping("/categories/{id}")
    @Operation(summary = "Sửa danh mục", description = "Không cho chọn cha là chính nó hoặc danh mục con của nó")
    public ResponseData<CategoryResponse> updateCategory(@PathVariable(name = "id") Long id,
                                                         @Valid @RequestBody CategoryRequest request) {
        return new ResponseData<CategoryResponse>().success(categoryService.update(id, request));
    }

    @DeleteMapping("/categories/{id}")
    @Operation(summary = "Ẩn danh mục")
    public ResponseData<Void> deactivateCategory(@PathVariable(name = "id") Long id) {
        categoryService.deactivate(id);
        return new ResponseData<Void>().success();
    }

    // ---------------------------------------------------------------- thương hiệu

    @GetMapping("/brands")
    @Operation(summary = "Danh sách thương hiệu (quản trị)", description = "Gồm cả thương hiệu bị ẩn")
    public ResponseData<List<BrandResponse>> getBrands() {
        return new ResponseData<List<BrandResponse>>().success(brandService.getAll(false));
    }

    @PostMapping("/brands")
    @Operation(summary = "Tạo thương hiệu")
    public ResponseData<BrandResponse> createBrand(@Valid @RequestBody BrandRequest request) {
        return new ResponseData<BrandResponse>().success(brandService.create(request));
    }

    @PutMapping("/brands/{id}")
    @Operation(summary = "Sửa thương hiệu")
    public ResponseData<BrandResponse> updateBrand(@PathVariable(name = "id") Long id,
                                                   @Valid @RequestBody BrandRequest request) {
        return new ResponseData<BrandResponse>().success(brandService.update(id, request));
    }

    @DeleteMapping("/brands/{id}")
    @Operation(summary = "Ẩn thương hiệu")
    public ResponseData<Void> deactivateBrand(@PathVariable(name = "id") Long id) {
        brandService.deactivate(id);
        return new ResponseData<Void>().success();
    }

    // ---------------------------------------------------------------- thuộc tính

    @GetMapping("/attributes")
    @Operation(summary = "Danh sách thuộc tính (quản trị)", description = "Gồm cả thuộc tính / giá trị bị ẩn")
    public ResponseData<List<AttributeResponse>> getAttributes() {
        return new ResponseData<List<AttributeResponse>>().success(attributeService.getAll(false));
    }

    @PostMapping("/attributes")
    @Operation(summary = "Tạo thuộc tính", description = "Mã viết HOA, vd COLOR, SIZE, STORAGE")
    public ResponseData<AttributeResponse> createAttribute(@Valid @RequestBody AttributeRequest request) {
        return new ResponseData<AttributeResponse>().success(attributeService.create(request));
    }

    @PutMapping("/attributes/{id}")
    @Operation(summary = "Sửa thuộc tính", description = "Không đổi được mã (code)")
    public ResponseData<AttributeResponse> updateAttribute(@PathVariable(name = "id") Long id,
                                                           @Valid @RequestBody AttributeRequest request) {
        return new ResponseData<AttributeResponse>().success(attributeService.update(id, request));
    }

    @PostMapping("/attributes/{attributeId}/values")
    @Operation(summary = "Thêm giá trị cho thuộc tính", description = "Vd thêm 'Xám' vào Màu sắc")
    public ResponseData<AttributeValueResponse> addAttributeValue(@PathVariable(name = "attributeId") Long attributeId,
                                                                  @Valid @RequestBody AttributeValueRequest request) {
        return new ResponseData<AttributeValueResponse>().success(attributeService.addValue(attributeId, request));
    }

    @PutMapping("/attribute-values/{valueId}")
    @Operation(summary = "Sửa giá trị thuộc tính")
    public ResponseData<AttributeValueResponse> updateAttributeValue(@PathVariable(name = "valueId") Long valueId,
                                                                     @Valid @RequestBody AttributeValueRequest request) {
        return new ResponseData<AttributeValueResponse>().success(attributeService.updateValue(valueId, request));
    }

    @DeleteMapping("/attribute-values/{valueId}")
    @Operation(summary = "Ẩn giá trị thuộc tính")
    public ResponseData<Void> deactivateAttributeValue(@PathVariable(name = "valueId") Long valueId) {
        attributeService.deactivateValue(valueId);
        return new ResponseData<Void>().success();
    }
}
