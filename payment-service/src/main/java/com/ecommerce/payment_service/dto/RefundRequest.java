package com.ecommerce.payment_service.dto;


import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RefundRequest {

    @NotNull
    private BigDecimal amount;

    private String reason;
}

