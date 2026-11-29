package com.project01.contract.inventory.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Một dòng cần giữ hàng: SKU + số lượng */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationItemRequest {
    @NotNull(message = "Phải chọn SKU")
    private Long skuId;

    @NotNull(message = "Phải nhập số lượng")
    @Positive(message = "Số lượng phải lớn hơn 0")
    private Integer quantity;
}
