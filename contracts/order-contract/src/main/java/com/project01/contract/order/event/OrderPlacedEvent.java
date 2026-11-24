package com.project01.contract.order.event;

import com.project01.contract.payment.PaymentMethod;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Phát lên topic {@link com.project01.contract.order.OrderTopics#ORDER_PLACED} khi đặt hàng thành công.
 * notification-service gửi email xác nhận đơn. (Tên cũ: OrderConfirm)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderPlacedEvent {
    private String customerId;
    /** Mã đơn, vd ORD-20261101-8F3K2A */
    private String orderCode;
    private BigDecimal totalAmount;
    private PaymentMethod paymentMethod;
    private OrderCustomer customer;
    @Builder.Default
    private List<OrderLineItem> items = new ArrayList<>();
}
