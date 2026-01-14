package com.ecommerce.order_service.kafka;


import com.ecommerce.order_service.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderConsumer {

    private final OrderService orderService;
    private final OrderEventProducer orderEventProducer;

    @KafkaListener(topics = "inventory.reservation-failed", groupId = "order-service-group")
    public void onInventoryReservationFailed(String payloadJson) {
        log.info("OrderConsumer received inventory.reservation-failed payload={}", payloadJson);

        // TODO: parse payloadJson, get orderId
        // orderService.markRejected(orderId);
        // orderEventsProducer.sendOrderCancelled(orderId, ...);
    }

    @KafkaListener(topics = "payments.completed", groupId = "order-service-group")
    public void onPaymentCompleted(String payloadJson) {
        log.info("OrderConsumer received payments.completed payload={}", payloadJson);

        // TODO: parse payloadJson, get orderId
        // orderService.markPaid(orderId);
        // orderEventsProducer.sendOrderStatusChanged(orderId, ...);
    }

    @KafkaListener(topics = "payments.failed", groupId = "order-service-group")
    public void onPaymentFailed(String payloadJson) {
        log.info("OrderConsumer received payments.failed payload={}", payloadJson);

        // TODO: parse payloadJson, get orderId
        // orderService.markPaymentFailed(orderId);
        // orderEventsProducer.sendOrderCancelled(orderId, ...);
    }
}

