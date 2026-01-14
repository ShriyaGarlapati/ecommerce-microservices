// com.ecommerce.inventory_service.kafka.InventoryConsumer (replace dummy logic)
package com.ecommerce.inventory_service.kafka;

import com.ecommerce.inventory_service.kafka.dto.InventoryReservedEvent;
import com.ecommerce.inventory_service.service.InventoryService;
import com.ecommerce.inventory_service.kafka.dto.OrderCreatedEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryConsumer {

    private final InventoryService inventoryService;
    private final InventoryEventsProducer inventoryEventsProducer;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "orders.created", groupId = "inventory-group")
    public void onOrderCreated(String payloadJson) {
        log.info("InventoryConsumer received orders.created payload={}", payloadJson);

        try {
            OrderCreatedEvent event = objectMapper.readValue(payloadJson, OrderCreatedEvent.class);

            boolean reserved = inventoryService.reserve(event); // you will implement this

            if (reserved) {
                InventoryReservedEvent reservedEvent = buildReservedEvent(event);
                String responsePayload = objectMapper.writeValueAsString(reservedEvent);
                inventoryEventsProducer.sendReserved(event.getOrderNumber(), responsePayload);
                log.info("InventoryConsumer sent inventory.reserved for orderNumber={}", event.getOrderNumber());
            } else {
                String responsePayload = "{\"status\":\"FAILED\"}";
                inventoryEventsProducer.sendReservationFailed(event.getOrderNumber(), responsePayload);
                log.info("InventoryConsumer sent inventory.reservation-failed for orderNumber={}", event.getOrderNumber());
            }
        } catch (Exception e) {
            log.error("Error processing orders.created message", e);
            // Optionally send reservation-failed or handle DLQ
        }
    }

    // >>> ADD THIS METHOD <<<
    private InventoryReservedEvent buildReservedEvent(OrderCreatedEvent event) {
        var itemReservations = event.getItems().stream()
                .map(item -> InventoryReservedEvent.ItemReservation.builder()
                        .variantSku(item.getVariantSku())
                        .reservedQuantity(item.getQuantity())
                        .build())
                .toList();

        return InventoryReservedEvent.builder()
                .orderNumber(event.getOrderNumber())
                .tenantId(event.getTenantId())
                .userId(event.getUserId())
                .totalAmount(event.getTotalAmount())
                .currency(event.getCurrency())
                .items(itemReservations)
                .build();
    }
}
