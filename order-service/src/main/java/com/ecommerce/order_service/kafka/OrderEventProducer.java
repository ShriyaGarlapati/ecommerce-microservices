// com.ecommerce.order_service.kafka.OrderEventProducer
package com.ecommerce.order_service.kafka;

import com.ecommerce.order_service.entity.Order;
import com.ecommerce.order_service.kafka.dto.OrderCreatedEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void sendOrderCreated(Order order) {
        try {
            OrderCreatedEvent event = toEvent(order);
            String payload = objectMapper.writeValueAsString(event);

            log.info("Sending orders.created for orderNumber={}, payload={}", order.getOrderNumber(), payload);
            kafkaTemplate.send("orders.created", order.getOrderNumber(), payload);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize OrderCreatedEvent for orderNumber={}", order.getOrderNumber(), e);
            // you can decide: throw, or just log
        }
    }

    private OrderCreatedEvent toEvent(Order order) {
        return OrderCreatedEvent.builder()
                .orderNumber(order.getOrderNumber())
                .tenantId(order.getTenantId())
                .userId(order.getUserId())
                .totalAmount(order.getTotalAmount())
                .currency(order.getCurrency())
                .items(order.getItems().stream()
                        .map(item -> OrderCreatedEvent.OrderItemDto.builder()
                                .variantSku(item.getVariantSku())
                                .name(item.getName())
                                .quantity(item.getQuantity())
                                .unitPrice(item.getUnitPrice())
                                .build())
                        .toList())
                .build();
    }
}
