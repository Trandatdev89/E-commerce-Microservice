package com.project01.inventoryservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Kiểm kê: nhập số lượng thực tế đếm được, hệ thống tự ghi phiếu ADJUST_IN / ADJUST_OUT phần chênh lệch */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdjustStockRequest {
    @NotNull(message = "Phải chọn SKU")
    private Long skuId;

    @NotNull(message = "Phải chọn kho")
    private Long warehouseId;

    @NotNull(message = "Phải nhập số lượng thực tế")
    @PositiveOrZero(message = "Số lượng thực tế phải >= 0")
    private Integer actualOnHand;

    @NotBlank(message = "Phải ghi lý do điều chỉnh")
    @Size(max = 255, message = "Lý do tối đa 255 ký tự")
    private String note;
}
