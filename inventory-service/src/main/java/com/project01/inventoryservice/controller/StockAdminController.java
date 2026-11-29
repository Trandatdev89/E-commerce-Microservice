package com.project01.inventoryservice.controller;

import com.project01.common.core.dto.response.PageResponse;
import com.project01.common.core.dto.response.ResponseData;
import com.project01.inventoryservice.dto.request.AdjustStockRequest;
import com.project01.inventoryservice.dto.request.ReceiveStockRequest;
import com.project01.inventoryservice.dto.response.SkuStockResponse;
import com.project01.inventoryservice.dto.response.StockMovementResponse;
import com.project01.inventoryservice.dto.response.StockResponse;
import com.project01.inventoryservice.service.StockService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/** Tồn kho, nhập kho, kiểm kê, lịch sử - ADMIN và SELLER */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/private")
@PreAuthorize("hasAnyRole('ADMIN','SELLER')")
public class StockAdminController {

    private final StockService stockService;

    @GetMapping("/stocks")
    @Operation(summary = "Tìm tồn kho", description = "Lọc theo SKU, kho; lowStock=true chỉ lấy dòng sắp hết (available <= ngưỡng)")
    public ResponseData<PageResponse<StockResponse>> search(
            @RequestParam(name = "skuId", required = false) Long skuId,
            @RequestParam(name = "warehouseId", required = false) Long warehouseId,
            @RequestParam(name = "lowStock", defaultValue = "false") boolean lowStock,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size) {
        return new ResponseData<PageResponse<StockResponse>>().success(stockService.search(skuId, warehouseId, lowStock, page, size));
    }

    @GetMapping("/stocks/sku/{skuId}")
    @Operation(summary = "Tồn kho của 1 SKU", description = "Tổng + chi tiết từng kho")
    public ResponseData<SkuStockResponse> getBySku(@PathVariable(name = "skuId") Long skuId) {
        return new ResponseData<SkuStockResponse>().success(stockService.getBySku(skuId));
    }

    @PostMapping("/stocks/receive")
    @Operation(summary = "Nhập kho / nhận hàng trả", description = "Cộng on_hand, ghi phiếu IN (hoặc RETURN nếu customerReturn=true)")
    public ResponseData<StockResponse> receive(@Valid @RequestBody ReceiveStockRequest request) {
        return new ResponseData<StockResponse>().success(stockService.receive(request));
    }

    @PostMapping("/stocks/adjust")
    @Operation(summary = "Kiểm kê", description = "Nhập số đếm thực tế; hệ thống ghi chênh lệch là ADJUST_IN / ADJUST_OUT")
    public ResponseData<StockResponse> adjust(@Valid @RequestBody AdjustStockRequest request) {
        return new ResponseData<StockResponse>().success(stockService.adjust(request));
    }

    @GetMapping("/movements")
    @Operation(summary = "Lịch sử nhập / xuất", description = "Mới nhất trước; lọc theo SKU, kho, mã chứng từ (vd mã đơn)")
    public ResponseData<PageResponse<StockMovementResponse>> getMovements(
            @RequestParam(name = "skuId", required = false) Long skuId,
            @RequestParam(name = "warehouseId", required = false) Long warehouseId,
            @RequestParam(name = "refCode", required = false) String refCode,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size) {
        return new ResponseData<PageResponse<StockMovementResponse>>()
                .success(stockService.getMovements(skuId, warehouseId, refCode, page, size));
    }
}
