// order-service/src/main/java/com/ecommerce/order_service/kafka/dto/OrderCreatedEvent.java
package com.ecommerce.inventory_service.kafka.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class OrderCreatedEvent {

    private String orderNumber;
    private UUID tenantId;
    private Long userId;
    private BigDecimal totalAmount;
    private String currency;

    private List<OrderItemDto> items;

    @Data
    @Builder
    public static class OrderItemDto {
        private String variantSku;
        private String name;
        private Integer quantity;
        private BigDecimal unitPrice;
    }
}
