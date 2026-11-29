package com.project01.inventoryservice.controller;

import com.project01.common.core.dto.response.ResponseData;
import com.project01.contract.inventory.dto.ReservationResponse;
import com.project01.contract.inventory.dto.ReserveStockRequest;
import com.project01.inventoryservice.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Giữ hàng cho đơn - order-service gọi qua InventoryClient (inventory-contract), mang token của khách.
 * TODO(bước 6 - Saga): confirm / release sẽ do sự kiện thanh toán / hủy đơn kích hoạt (Kafka) thay vì gọi trực tiếp.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/private/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','CLIENT')")
    @Operation(summary = "Giữ hàng cho đơn",
            description = "All-or-nothing: thiếu 1 SKU là không giữ dòng nào (INV_ER_005). Gọi lại cùng orderCode trả kết quả cũ")
    public ResponseData<ReservationResponse> reserve(@Valid @RequestBody ReserveStockRequest request) {
        return new ResponseData<ReservationResponse>().success(reservationService.reserve(request));
    }

    @GetMapping("/{orderCode}")
    @PreAuthorize("hasAnyRole('ADMIN','SELLER','CLIENT')")
    @Operation(summary = "Xem giữ hàng của đơn")
    public ResponseData<ReservationResponse> get(@PathVariable(name = "orderCode") String orderCode) {
        return new ResponseData<ReservationResponse>().success(reservationService.get(orderCode));
    }

    @PostMapping("/{orderCode}/confirm")
    @PreAuthorize("hasAnyRole('ADMIN','CLIENT')")
    @Operation(summary = "Xác nhận xuất kho", description = "Khi thanh toán thành công: trừ on_hand, ghi phiếu OUT. Idempotent")
    public ResponseData<ReservationResponse> confirm(@PathVariable(name = "orderCode") String orderCode) {
        return new ResponseData<ReservationResponse>().success(reservationService.confirm(orderCode));
    }

    @PostMapping("/{orderCode}/release")
    @PreAuthorize("hasAnyRole('ADMIN','CLIENT')")
    @Operation(summary = "Nhả hàng", description = "Khi hủy đơn / thanh toán lỗi (bù trừ Saga). Idempotent, đơn chưa giữ hàng cũng không lỗi")
    public ResponseData<ReservationResponse> release(@PathVariable(name = "orderCode") String orderCode) {
        return new ResponseData<ReservationResponse>().success(reservationService.release(orderCode));
    }
}
