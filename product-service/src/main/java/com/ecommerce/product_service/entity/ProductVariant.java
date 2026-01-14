package com.ecommerce.product_service.entity;
// Package for JPA entities in the product_service module.

import jakarta.persistence.*;
// JPA annotations: @Entity, @Table, @Id, @GeneratedValue, @ManyToOne, @JoinColumn, @Column.

import lombok.*;
// Lombok annotations: @Getter, @Setter, @NoArgsConstructor, @AllArgsConstructor, @Builder.

import java.math.BigDecimal;
// BigDecimal is used for all money and weight adjustments.


@Entity
// Marks this class as a JPA entity.

@Table(name = "product_variants", schema = "product_service")
// Maps this entity to product_service.product_variants table.[web:74]

@Getter
@Setter
// Lombok: generates getters and setters for all fields.

@NoArgsConstructor
// No-arg constructor required by JPA.

@AllArgsConstructor
// All-args constructor for convenience.

@Builder
// Builder API for constructing ProductVariant instances.
public class ProductVariant {

    @Id
    // Primary key.

    @GeneratedValue(strategy = GenerationType.IDENTITY) // BIGSERIAL
    // Database identity / auto-increment (BIGSERIAL in Postgres).[web:74]

    private Long id;
    // Unique ID for this variant row.


    // product_id BIGINT NOT NULL REFERENCES product_service.products(id) ON DELETE CASCADE
    @ManyToOne(fetch = FetchType.LAZY)
    // Many variants belong to one product (many-to-one).
    // LAZY: Product is loaded only when variant.getProduct() is accessed.[web:31]

    @JoinColumn(name = "product_id", nullable = false)
    // Foreign key column in product_variants is product_id (NOT NULL),
    // referencing products.id.

    private Product product;
    // Parent Product entity this variant belongs to.


    @Column(name = "variant_sku", nullable = false, unique = true, length = 100)
    // Maps to variant_sku VARCHAR(100) NOT NULL, UNIQUE.

    private String variantSku;
    // Unique SKU for this variant, e.g. "TSHIRT-RED-M".


    // attributes JSONB NOT NULL (e.g. {"color":"red","size":"M"})
    @Column(name="attributes", nullable = false)
    // Maps to attributes column (likely JSONB in DB).

    private String attributes;
    // JSON string describing variant-specific attributes, e.g. {"color":"red","size":"M"}.


    // ProductVariant.price DECIMAL(10,2)
    @Column(nullable = false, precision = 10, scale = 2)
    // Maps to price DECIMAL(10,2) NOT NULL.

    private BigDecimal price;
    // Selling price for this variant.


    @Column(name = "compare_price", precision = 10, scale = 2)
    // DECIMAL(10,2), nullable.

    private BigDecimal comparePrice;
    // “Compare at” / original price (for showing discounts), optional.


    @Column(name = "cost_price", precision = 10, scale = 2)
    // DECIMAL(10,2), nullable.

    private BigDecimal costPrice;
    // Cost price (used for margin calculations), optional.


    // ProductVariant.weight_adjustment DECIMAL(8,2)
    @Column(name = "weight_adjustment", precision = 8, scale = 2)
    // DECIMAL(8,2).

    private BigDecimal weightAdjustment = BigDecimal.ZERO;
    // Adjustment to base product weight for this variant (e.g. heavier fabric).
    // Defaults to 0.


    @Column(name = "stock_quantity")
    // Maps to stock_quantity (nullable, default here at Java level).

    private Integer stockQuantity = 0;
    // Simple per-variant stock quantity (you also have a more advanced inventory-service; this can be a snapshot).


    @Column(name = "low_stock_threshold")
    // Maps to low_stock_threshold column.

    private Integer lowStockThreshold = 10;
    // Threshold for “low stock” for this variant (used for warnings/flags).


    @Column(name = "is_active")
    // Maps to is_active column.

    private Boolean isActive = true;
    // Whether this variant is active/available. Defaults to true.


    @Column(length = 50)
    // Maps to barcode column, VARCHAR(50).

    private String barcode;
    // Barcode/UPC/EAN for this variant, if available.


    // images JSONB (array of image URLs)
    @Column(name="images")
    // Maps to images column (likely JSONB in DB).

    private String images;
    // JSON array string of image URLs for this variant,
    // e.g. ["https://example.com/red-front.jpg","https://example.com/red-back.jpg"].
}
