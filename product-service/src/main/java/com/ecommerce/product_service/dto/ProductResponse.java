package com.ecommerce.product_service.dto;

import com.ecommerce.product_service.entity.Product;
import com.ecommerce.product_service.entity.ProductVariant;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@Builder
public class ProductResponse {

    private Long id;
    private String sku;
    private String name;
    private String slug;
    private String description;
    private String shortDescription;
    private Long categoryId;
    private String brand;
    private BigDecimal weight;
    private String dimensions;
    private Boolean isActive;
    private Boolean isFeatured;
    private String seoTitle;
    private String seoDescription;
    private String metadata;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private List<ProductVariantSummary> variants;

    @Getter
    @Builder
    public static class ProductVariantSummary {
        private Long id;
        private String variantSku;
        private String attributes;
        private BigDecimal price;
        private Integer stockQuantity;
        private Boolean isActive;
    }

    public static ProductResponse fromEntity(Product product) {
        List<ProductVariantSummary> variantSummaries =
                product.getVariants() == null ? List.of()
                        : product.getVariants().stream()
                        .map(ProductResponse::mapVariant)
                        .collect(Collectors.toList());

        return ProductResponse.builder()
                .id(product.getId())
                .sku(product.getSku())
                .name(product.getName())
                .slug(product.getSlug())
                .description(product.getDescription())
                .shortDescription(product.getShortDescription())
                .categoryId(product.getCategory() != null ? product.getCategory().getId() : null)
                .brand(product.getBrand())
                .weight(product.getWeight())
                .dimensions(product.getDimensions())
                .isActive(product.getIsActive())
                .isFeatured(product.getIsFeatured())
                .seoTitle(product.getSeoTitle())
                .seoDescription(product.getSeoDescription())
                .metadata(product.getMetadata())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .variants(variantSummaries)
                .build();
    }

    private static ProductVariantSummary mapVariant(ProductVariant v) {
        return ProductVariantSummary.builder()
                .id(v.getId())
                .variantSku(v.getVariantSku())
                .attributes(v.getAttributes())
                .price(v.getPrice())
                .stockQuantity(v.getStockQuantity())
                .isActive(v.getIsActive())
                .build();
    }
}
