package com.project01.contract.payment.event;

import com.project01.contract.payment.PaymentMethod;
import com.project01.contract.payment.dto.PaymentCustomer;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Phát lên topic {@link com.project01.contract.payment.PaymentTopics#PAYMENT_CREATED} khi tạo thanh toán cho đơn.
 * notification-service gửi email xác nhận thanh toán. (Tên cũ: PaymentConfirm)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentCreatedEvent {
    private String customerId;
    private String orderCode;
    private BigDecimal amount;
    private PaymentMethod paymentMethod;
    private PaymentCustomer customer;
}
