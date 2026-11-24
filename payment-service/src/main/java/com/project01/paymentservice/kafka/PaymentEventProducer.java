package com.project01.paymentservice.kafka;

import com.project01.contract.payment.PaymentTopics;
import com.project01.contract.payment.event.PaymentCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendPaymentCreated(PaymentCreatedEvent event) {
        kafkaTemplate.send(PaymentTopics.PAYMENT_CREATED, event.getOrderCode(), event);
    }
}
