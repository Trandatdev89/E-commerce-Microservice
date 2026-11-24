package com.project01.productservice.controller.admin;

import com.project01.common.core.dto.response.ResponseData;
import com.project01.contract.product.dto.PurchaseItemRequest;
import com.project01.contract.product.dto.PurchaseItemResponse;
import com.project01.productservice.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** order-service gọi (Feign, mang token của khách) để chốt giá khi đặt hàng. Giữ nguyên path /private/purchase */
@RestController
@RequiredArgsConstructor
@RequestMapping("/private")
public class PurchaseController {

    private final ProductService productService;

    @PostMapping("/purchase")
    @PreAuthorize("hasAnyRole('ADMIN','CLIENT')")
    @Operation(summary = "Chốt giá sản phẩm khi đặt hàng",
            description = "Kiểm tra SKU còn bán và trả giá hiện tại lấy từ DB (không tin giá client gửi)")
    public ResponseData<List<PurchaseItemResponse>> purchase(@Valid @RequestBody List<@Valid PurchaseItemRequest> request) {
        return new ResponseData<List<PurchaseItemResponse>>().success(productService.purchase(request));
    }
}
