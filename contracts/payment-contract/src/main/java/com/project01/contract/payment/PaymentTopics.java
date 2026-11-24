package com.project01.contract.payment;

/**
 * Tên các topic Kafka do payment-service phát.
 */
public final class PaymentTopics {

    /** {@link com.project01.contract.payment.event.PaymentCreatedEvent} - notification-service gửi email */
    public static final String PAYMENT_CREATED = "payment-topic";

    private PaymentTopics() {
    }
}
