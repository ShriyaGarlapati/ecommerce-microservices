package com.ecommerce.order_service.kafka;


import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class TestOrderConsumer {

    @KafkaListener(topics = "orders.created", groupId = "test-group")
    public void debugOrders(String orderNumber) {
        log.info("%%% TestOrderConsumer saw orders.created for orderNumber={}", orderNumber);
    }
}
