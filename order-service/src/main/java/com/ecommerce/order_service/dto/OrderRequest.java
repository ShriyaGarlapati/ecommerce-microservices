package com.ecommerce.order_service.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
public class OrderRequest {

    @NotNull
    private Long userId;

    @NotNull
    private UUID tenantId;

    // JSON string representations of the address objects
    @NotNull
    private String shippingAddressJson;

    @NotNull
    private String billingAddressJson;

    @NotNull
    private BigDecimal subtotal;

    @NotNull
    private BigDecimal totalAmount;

    private BigDecimal taxAmount;
    private BigDecimal shippingAmount;
    private BigDecimal discountAmount;

    private String currency = "USD";

    @NotNull
    private List<OrderItemRequest> items;
}
