package com.ecommerce.order_service.entity;
// Package for JPA entity classes in the order_service module.

import jakarta.persistence.*;
// JPA annotations: @Entity, @Table, @Id, @GeneratedValue, @ManyToOne, @JoinColumn, @Column, etc.

import lombok.*;
// Lombok annotations: @Getter, @Setter, @NoArgsConstructor, @AllArgsConstructor, @Builder.

import java.math.BigDecimal;
// BigDecimal is used for money amounts to avoid floating-point rounding errors.


@Entity
// Marks this class as a JPA entity.

@Table(name = "order_items", schema = "order_service")
// Maps this entity to order_service.order_items table in PostgreSQL.[web:74]

@Getter
@Setter
// Lombok generates getters and setters for all fields.

@NoArgsConstructor
// No-argument constructor required by JPA.

@AllArgsConstructor
// All-arguments constructor (one parameter per field).

@Builder
// Builder API for constructing OrderItem instances.
public class OrderItem {

    @Id
    // Primary key of the entity.

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Use database identity (auto-increment / BIGSERIAL) for ID generation.[web:74]

    private Long id;
    // Unique ID for each order item row.


    // Many items belong to one order
    @ManyToOne(fetch = FetchType.LAZY)
    // Many OrderItem rows are associated with a single Order (many-to-one).
    // LAZY: the Order entity is loaded only when item.getOrder() is accessed,
    // which helps performance when listing items without always needing full Order details.[web:31]

    @JoinColumn(name = "order_id", nullable = false)
    // The foreign key column in order_items table is order_id (NOT NULL).
    // This column points to Order.id in the orders table.

    private Order order;
    // Reference back to the parent Order entity this item belongs to.


    @Column(name = "product_id")
    // Maps to product_id column (nullable by default).

    private Long productId;
    // ID of the product (from product-service) associated with this line item.
    // Optional, but useful for joining or tracking product references.


    @Column(name = "variant_sku", nullable = false, length = 100)
    // Maps to variant_sku column, VARCHAR(100) NOT NULL.

    private String variantSku;
    // The SKU of the variant being ordered, e.g. "TSHIRT-RED-M".


    @Column(nullable = false, length = 255)
    // Maps to name column (implicit name), VARCHAR(255) NOT NULL.

    private String name;
    // Display name of the item at time of ordering (snapshot),
    // so even if product name changes later, the order keeps the original name.


    @Column(nullable = false)
    // Maps to quantity column (implicit name), NOT NULL.

    private Integer quantity;
    // Number of units ordered for this line item.


    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    // Maps to unit_price DECIMAL(10,2), NOT NULL.

    private BigDecimal unitPrice;
    // Price per single unit at time of order (currency is in Order.currency).


    @Column(nullable = false, precision = 12, scale = 2)
    // Maps to subtotal column (implicit name) DECIMAL(12,2), NOT NULL.

    private BigDecimal subtotal;
    // Line total = unitPrice * quantity.
    // This is stored explicitly for audit and to avoid recalculating if prices change later.
}