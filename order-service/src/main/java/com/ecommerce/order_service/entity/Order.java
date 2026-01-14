package com.ecommerce.order_service.entity;
// Package for JPA entity classes in the order_service module.

import com.ecommerce.order_service.converter.StringToJsonbConverter;
// (Not used directly on any field yet, but typically this would be a JPA AttributeConverter
// to map between String/POJO and a JSONB column in PostgreSQL.)

import jakarta.persistence.*;
// JPA annotations: @Entity, @Table, @Id, @GeneratedValue, @Column, @OneToMany, etc.

import lombok.*;
// Lombok annotations: @Getter, @Setter, @NoArgsConstructor, @AllArgsConstructor, @Builder.

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
// Standard Java types used for fields in this entity.


@Entity
// Marks this class as a JPA entity (a persistent domain object mapped to a database table).

@Table(name = "orders", schema = "order_service")
// Maps this entity to the table "orders" in the "order_service" schema.
// Full table name in PostgreSQL: order_service.orders.[web:74]

@Getter
@Setter
// Lombok generates getters and setters for all fields.

@NoArgsConstructor
// Lombok generates a no-argument constructor (required by JPA).

@AllArgsConstructor
// Lombok generates a constructor with one parameter per field.

@Builder
// Lombok generates a builder API to construct Order instances in a fluent way.
public class Order {

    @Id
    // Marks this field as the primary key.

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Uses database identity/auto-increment to generate the primary key value (BIGSERIAL in Postgres).[web:74]

    private Long id;
    // Primary key for the orders table.

    @Column(name = "order_number", nullable = false, unique = true, length = 50)
    // Maps to order_number column, NOT NULL, UNIQUE, VARCHAR(50).

    private String orderNumber;
    // Business identifier for the order, e.g. "ORD-20250101-0001".
    // Unique across all orders, used by other services and the UI.

    @Column(name = "tenant_id", nullable = false)
    // Maps to tenant_id column (NOT NULL).

    private UUID tenantId;
    // Identifies which tenant/store this order belongs to in a multi-tenant system.

    @Column(name = "user_id", nullable = false)
    // Maps to user_id column (NOT NULL).

    private Long userId;
    // ID of the user placing the order (from user-service).

    // JSONB columns stored as String with converter
    // Comment describes intent: these addresses may be stored as JSONB in Postgres,
    // but currently represented as String in Java.

    @Column(name = "shipping_address", nullable = false)
    // Maps to shipping_address column (NOT NULL).
    // In the DB, this may be JSONB or text; here represented as String.

    private String shippingAddress;
    // Shipping address details for the order (structured JSON stored as String).

    @Column(name = "billing_address", nullable = false)
    // Maps to billing_address column (NOT NULL).

    private String billingAddress;
    // Billing address details for the order (also likely JSON stored as String).

    @Column(nullable = false, precision = 12, scale = 2)
    // Maps to subtotal column (implicitly named "subtotal") with DECIMAL(12,2), NOT NULL.

    private BigDecimal subtotal;
    // Sum of item line prices before tax, shipping, discounts.

    @Column(name = "tax_amount", precision = 12, scale = 2)
    // Maps to tax_amount DECIMAL(12,2), nullable.

    private BigDecimal taxAmount;
    // Total tax applied to this order.

    @Column(name = "shipping_amount", precision = 12, scale = 2)
    // Maps to shipping_amount DECIMAL(12,2).

    private BigDecimal shippingAmount;
    // Shipping cost charged for this order.

    @Column(name = "discount_amount", precision = 12, scale = 2)
    // Maps to discount_amount DECIMAL(12,2).

    private BigDecimal discountAmount;
    // Total discount applied (coupons, promotions, etc.).

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    // Maps to total_amount DECIMAL(12,2), NOT NULL.

    private BigDecimal totalAmount;
    // Final amount the customer pays (subtotal + tax + shipping - discounts).

    @Column(length = 3)
    // Maps to currency column (implicit name) VARCHAR(3).

    private String currency;
    // Currency code, e.g. "USD", "EUR", etc.

    @Column(length = 20, nullable = false)
    // Maps to status column (implicit name), VARCHAR(20), NOT NULL.

    private String status;
    // Overall order status (business-level), e.g. "CREATED", "CONFIRMED", "CANCELLED", "COMPLETED".

    @Column(name = "payment_status", length = 20)
    // Maps to payment_status VARCHAR(20).

    private String paymentStatus;
    // Payment-specific status, e.g. "PENDING", "PAID", "FAILED", "REFUNDED".

    @Column(name = "fulfillment_status", length = 20)
    // Maps to fulfillment_status VARCHAR(20).

    private String fulfillmentStatus;
    // Shipping/fulfillment status, e.g. "NOT_SHIPPED", "PARTIALLY_SHIPPED", "SHIPPED", "DELIVERED".

    @Column(name = "saga_id", unique = true)
    // Maps to saga_id column, UNIQUE.

    private UUID sagaId;
    // Identifier for the saga instance coordinating this order across microservices.
    // Helps track the distributed workflow (order, inventory, payment, notification).

    @Column(columnDefinition = "text")
    // Maps to notes column with explicit type TEXT (large arbitrary text).

    private String notes;
    // Free-form notes about the order (internal comments, user notes, etc.).


    private String metadata;
    // No @Column annotation: column name defaults to "metadata".
    // Typically used for extra info, possibly JSON stored as text.

    @Column(name = "created_at")
    // Maps to created_at timestamp.

    private Instant createdAt;
    // Timestamp when the order was created.

    @Column(name = "updated_at")
    // Maps to updated_at timestamp.

    private Instant updatedAt;
    // Timestamp when the order was last updated (status change, items change, etc.).

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    // One-to-many relationship:
    //  - One Order has many OrderItem rows.
    // mappedBy = "order" means the foreign key is on the OrderItem side in a field named 'order'.
    // cascade = ALL means:
    //  - Persisting an Order also persists its items.
    //  - Removing an Order also removes its items, etc.
    // orphanRemoval = true means:
    //  - If an OrderItem is removed from the 'items' list, it is deleted from the DB.[web:31]

    private List<OrderItem> items;
    // List of individual line items (products/variants and quantities) in the order.

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    // One-to-many relationship to Shipment:
    //  - One Order can have multiple shipments (split shipments, partial fulfillment).
    // Same cascade and orphanRemoval semantics as items.

    private List<Shipment> shipments;
    // List of shipment records associated with this order.
}






/*

In a relational database, a foreign key is a column (or group of columns) in one table that provides a link to data in another table. It essentially acts as a "pointer" or a cross-reference between tables to establish relationships.

How it Works
A foreign key in a "child" table points to the primary key (a unique identifier) of a "parent" table.

The Parent Table: The table containing the original unique record (e.g., a Users table where user_id is the primary key).

The Child Table: The table that references the parent (e.g., an Orders table that includes a user_id column to show which user made the purchase).

Why We Use Foreign Keys

Referential Integrity: It ensures that a relationship between two tables remains valid. For example, the database will block you from adding an order for a user_id that doesn't actually exist in the Users table.

Prevents "Orphaned" Records: It prevents a parent record from being deleted if there are still child records pointing to it. If you delete a user, the database ensures you don't leave behind "orphaned" orders that no longer belong to anyone.

Reduces Redundancy: Instead of typing a customer's name, address, and phone number in every single order row, you simply store their user_id as a foreign key. This keeps the database lean and organized.

 */