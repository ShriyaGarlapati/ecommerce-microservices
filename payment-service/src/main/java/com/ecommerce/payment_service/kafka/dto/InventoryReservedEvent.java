// payment-service/src/main/java/com/ecommerce/payment_service/kafka/dto/InventoryReservedEvent.java
package com.ecommerce.payment_service.kafka.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor   // Jackson needs a no-args constructor
public class InventoryReservedEvent {

    private String orderNumber;
    private UUID tenantId;
    private Long userId;
    private BigDecimal totalAmount;
    private String currency;
    private List<ItemReservation> items;

    @Data
    @NoArgsConstructor
    public static class ItemReservation {
        private String variantSku;
        private Integer reservedQuantity;
    }
}
