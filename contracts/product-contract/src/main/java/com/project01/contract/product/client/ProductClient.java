package com.project01.contract.product.client;

import com.project01.common.core.dto.response.ResponseData;
import com.project01.contract.product.dto.PurchaseItemRequest;
import com.project01.contract.product.dto.PurchaseItemResponse;
import com.project01.contract.product.dto.SkuResponse;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Feign client gọi product-service.
 */
@FeignClient(name = "product-service", contextId = "productClient", path = "/product")
public interface ProductClient {

    /** Chốt giá các dòng hàng từ DB (cần token CLIENT/ADMIN) */
    @PostMapping("/private/purchase")
    ResponseData<List<PurchaseItemResponse>> purchase(@RequestBody List<PurchaseItemRequest> items);

    /** Lấy giá / tên / ảnh / trạng thái mới nhất của nhiều SKU (public) */
    @GetMapping("/public/skus")
    ResponseData<List<SkuResponse>> getSkusByIds(@RequestParam("ids") List<Long> ids);
}
