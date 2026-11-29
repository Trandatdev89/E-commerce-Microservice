package com.project01.contract.inventory.client;

import com.project01.common.core.dto.response.ResponseData;
import com.project01.contract.inventory.dto.ReservationResponse;
import com.project01.contract.inventory.dto.ReserveStockRequest;
import com.project01.contract.inventory.dto.StockAvailabilityResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Feign client gọi inventory-service. Dùng cho bước Saga đặt hàng:
 * reserve (khi tạo đơn) -> confirm (khi thanh toán xong) | release (khi hủy / thanh toán lỗi).
 */
@FeignClient(name = "inventory-service", contextId = "inventoryClient", path = "/inventory")
public interface InventoryClient {

    @GetMapping("/public/availability")
    ResponseData<List<StockAvailabilityResponse>> getAvailability(@RequestParam("skuIds") List<Long> skuIds);

    @PostMapping("/private/reservations")
    ResponseData<ReservationResponse> reserve(@RequestBody ReserveStockRequest request);

    @PostMapping("/private/reservations/{orderCode}/confirm")
    ResponseData<ReservationResponse> confirm(@PathVariable("orderCode") String orderCode);

    @PostMapping("/private/reservations/{orderCode}/release")
    ResponseData<ReservationResponse> release(@PathVariable("orderCode") String orderCode);
}
