// com.ecommerce.payment_service.kafka.dto.PaymentCompletedEvent
package com.ecommerce.payment_service.kafka.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
public class PaymentCompletedEvent {

    private String orderNumber;
    private UUID tenantId;
    private Long userId;
    private BigDecimal amount;
    private String currency;
    private String status;
}
