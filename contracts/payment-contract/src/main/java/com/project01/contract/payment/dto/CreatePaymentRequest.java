package com.project01.contract.payment.dto;

import com.project01.contract.payment.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * order-service gửi khi tạo thanh toán cho đơn (POST /payment/create). (Tên cũ: PaymentDTO)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePaymentRequest {
    @NotNull(message = "Phải có đơn hàng")
    private Long orderId;

    /** Mã đơn, vd ORD-20261101-8F3K2A. Dùng làm idempotency key: gọi lại không tạo thanh toán trùng */
    @NotBlank(message = "Phải có mã đơn hàng")
    private String orderCode;

    @NotBlank(message = "Phải có khách hàng")
    private String customerId;

    @NotNull(message = "Phải chọn phương thức thanh toán")
    private PaymentMethod paymentMethod;

    @NotNull(message = "Phải có số tiền")
    private BigDecimal amount;

    @Valid
    private PaymentCustomer customer;
}
