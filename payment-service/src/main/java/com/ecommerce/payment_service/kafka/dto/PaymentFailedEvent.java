// com.ecommerce.payment_service.kafka.dto.PaymentFailedEvent
package com.ecommerce.payment_service.kafka.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
public class PaymentFailedEvent {

    private String orderNumber;
    private UUID tenantId;
    private Long userId;
    private BigDecimal amount;
    private String currency;
    private String reason;
}
