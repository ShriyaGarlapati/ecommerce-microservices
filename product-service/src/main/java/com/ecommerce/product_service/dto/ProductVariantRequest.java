package com.ecommerce.product_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
public class ProductVariantRequest {

    @NotBlank
    private String variantSku;

    @NotBlank       // JSON string: {"color":"red","size":"M"}
    private String attributes;

    @NotNull
    @Positive
    private BigDecimal price;

    private BigDecimal comparePrice;
    private BigDecimal costPrice;

    private Integer stockQuantity = 0;
    private Integer lowStockThreshold = 10;

    private BigDecimal weightAdjustment = BigDecimal.ZERO;
    private Boolean isActive = true;

    private String barcode;
    private String images; // JSON array of URLs
}
