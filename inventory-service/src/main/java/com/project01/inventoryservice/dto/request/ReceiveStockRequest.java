package com.project01.inventoryservice.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Nhập kho (phiếu nhập) hoặc nhận hàng khách trả */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReceiveStockRequest {
    @NotNull(message = "Phải chọn SKU")
    private Long skuId;

    @NotNull(message = "Phải chọn kho")
    private Long warehouseId;

    @NotNull(message = "Phải nhập số lượng")
    @Positive(message = "Số lượng phải lớn hơn 0")
    private Integer quantity;

    /** true: khách trả hàng (RETURN), false / null: nhập kho (IN) */
    private Boolean customerReturn;

    @Size(max = 50, message = "Mã chứng từ tối đa 50 ký tự")
    private String refCode;

    @Size(max = 255, message = "Ghi chú tối đa 255 ký tự")
    private String note;
}
