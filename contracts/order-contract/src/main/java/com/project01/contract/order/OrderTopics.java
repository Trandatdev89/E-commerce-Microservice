package com.project01.contract.order;

/**
 * Tên các topic Kafka do order-service phát.
 */
public final class OrderTopics {

    /** {@link com.project01.contract.order.event.OrderPlacedEvent} - notification-service gửi email xác nhận đơn */
    public static final String ORDER_PLACED = "order-topic";

    private OrderTopics() {
    }
}
