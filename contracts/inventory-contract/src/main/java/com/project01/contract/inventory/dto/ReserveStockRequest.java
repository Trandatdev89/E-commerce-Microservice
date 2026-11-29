package com.project01.contract.inventory.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * order-service gửi khi tạo đơn: giữ hàng cho toàn bộ đơn, đủ hết hoặc không giữ dòng nào (all-or-nothing).
 * Gọi lại với cùng orderCode trả về kết quả cũ, không giữ thêm (idempotent).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReserveStockRequest {
    @NotBlank(message = "Phải có mã đơn hàng")
    @Size(max = 30, message = "Mã đơn tối đa 30 ký tự")
    private String orderCode;

    @Valid
    @NotEmpty(message = "Phải có ít nhất 1 sản phẩm")
    private List<ReservationItemRequest> items;
}
