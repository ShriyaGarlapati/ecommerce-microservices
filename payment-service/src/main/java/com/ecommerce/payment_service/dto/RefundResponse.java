package com.ecommerce.payment_service.dto;


import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class RefundResponse {

    private Long id;
    private BigDecimal amount;
    private String reason;
    private String status;
}
