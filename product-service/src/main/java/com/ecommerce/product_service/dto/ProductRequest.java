package com.ecommerce.product_service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class ProductRequest {

    @NotBlank
    private String sku;

    @NotBlank
    private String name;

    @NotBlank
    private String slug;

    private String description;
    private String shortDescription;

    @NotNull
    private Long categoryId;

    private String brand;
    private BigDecimal weight;   // matches entity
    private String dimensions;   // JSON
    private Boolean isActive = true;
    private Boolean isFeatured = false;
    private String seoTitle;
    private String seoDescription;
    private String metadata;     // JSON

    @Valid
    private List<ProductVariantRequest> variants;
}
