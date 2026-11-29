package com.project01.inventoryservice.controller;

import com.project01.common.core.dto.response.ResponseData;
import com.project01.contract.inventory.dto.StockAvailabilityResponse;
import com.project01.inventoryservice.service.StockService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** API công khai: FE hiển thị "Còn hàng / Hết hàng", giới hạn số lượng mua */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/public")
public class InventoryPublicController {

    private final StockService stockService;

    @GetMapping("/availability")
    @Operation(summary = "Số lượng còn bán được của nhiều SKU",
            description = "Cộng dồn các kho đang hoạt động, available = on_hand - reserved. Vd ?skuIds=1,2,3")
    public ResponseData<List<StockAvailabilityResponse>> getAvailability(
            @RequestParam(name = "skuIds") @NotEmpty @Size(max = 100, message = "Tối đa 100 SKU mỗi lần") List<Long> skuIds) {
        return new ResponseData<List<StockAvailabilityResponse>>().success(stockService.getAvailability(skuIds));
    }
}
