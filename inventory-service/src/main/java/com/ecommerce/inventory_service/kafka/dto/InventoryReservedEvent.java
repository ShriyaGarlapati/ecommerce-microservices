// inventory-service/src/main/java/com/ecommerce/inventory_service/kafka/dto/InventoryReservedEvent.java
package com.ecommerce.inventory_service.kafka.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class InventoryReservedEvent {

    private String orderNumber;
    private UUID tenantId;
    private Long userId;
    private BigDecimal totalAmount;
    private String currency;

    private List<ItemReservation> items;

    @Data
    @Builder
    public static class ItemReservation {
        private String variantSku;
        private Integer reservedQuantity;
    }
}
