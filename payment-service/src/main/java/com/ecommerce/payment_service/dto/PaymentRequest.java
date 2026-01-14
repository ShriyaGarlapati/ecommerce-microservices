package com.ecommerce.payment_service.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
@Data
public class PaymentRequest {

    @NotNull
    private Long orderId;

    @NotNull
    private UUID tenantId;

    @NotNull
    private BigDecimal amount;

    private String currency = "USD";

    @NotBlank
    private String paymentMethod;     // CARD, ACH, PAYPAL

    @NotBlank
    private String paymentMethodData; // JSON string or token

    private String gateway;           // STRIPE, PAYPAL
}

