package com.ecommerce.order_service.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
public class OrderResponse {

    private String orderNumber;
    private Long userId;
    private BigDecimal totalAmount;
    private String currency;
    private String status;
    private String paymentStatus;
    private Instant createdAt;
}
