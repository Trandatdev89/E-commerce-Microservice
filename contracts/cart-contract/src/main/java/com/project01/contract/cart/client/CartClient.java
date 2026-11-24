package com.project01.contract.cart.client;

import com.project01.common.core.dto.response.ResponseData;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Feign client gọi cart-service.
 */
@FeignClient(name = "cart-service", contextId = "cartClient", path = "/cart")
public interface CartClient {

    /** Xóa các SKU khỏi giỏ của người dùng, vd sau khi đặt hàng thành công */
    @DeleteMapping("/{skuIds}")
    ResponseData<Void> removeItems(@PathVariable("skuIds") List<Long> skuIds, @RequestParam("userId") String userId);
}
