package com.project01.orderservice.kafka;

import com.project01.contract.order.OrderTopics;
import com.project01.contract.order.event.OrderPlacedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderProducer {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    /** Key = mã đơn: các event của cùng 1 đơn vào cùng partition, giữ đúng thứ tự */
    public void sendOrderPlaced(OrderPlacedEvent event) {
        kafkaTemplate.send(OrderTopics.ORDER_PLACED, event.getOrderCode(), event);
    }
}
