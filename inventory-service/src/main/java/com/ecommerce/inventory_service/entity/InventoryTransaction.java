package com.ecommerce.inventory_service.entity;
// Package for JPA entity classes in the inventory_service module.

import jakarta.persistence.*;
// JPA (Jakarta Persistence) annotations used to map this class to a relational database table:
//  - @Entity, @Table, @Id, @GeneratedValue, @ManyToOne, @JoinColumn, @Column, etc.

import lombok.*;
// Lombok annotations to generate boilerplate:
//  - @Getter, @Setter, @NoArgsConstructor, @AllArgsConstructor, @Builder.

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
// Standard Java types; in this class only Instant is actually used.


@Entity
// Marks this class as a JPA entity.
// Each instance of InventoryTransaction corresponds to a row in a database table.

@Table(name = "inventory_transactions", schema = "inventory_service")
// Maps this entity to the table "inventory_transactions" in the "inventory_service" schema.
// Full table name: inventory_service.inventory_transactions.

@Getter
@Setter
// Lombok generates getters and setters for all fields.

@NoArgsConstructor
// Lombok generates a no-argument constructor (required by JPA).

@AllArgsConstructor
// Lombok generates a constructor with one parameter for each field.

@Builder
// Lombok generates a builder API:
// InventoryTransaction tx = InventoryTransaction.builder().transactionType("ADJUSTMENT").build();
public class InventoryTransaction {

    @Id
    // Marks this field as the primary key of the entity (table’s primary key).

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Instructs JPA to use the database identity/auto-increment mechanism for this column.
    // In PostgreSQL this typically maps to a BIGSERIAL column.[web:74]

    private Long id;
    // Unique ID for each transaction row.

    @ManyToOne(fetch = FetchType.LAZY)
    // Many-to-one relationship: many InventoryTransaction rows belong to one Inventory.
    // LAZY fetching means the Inventory object is loaded only when you access tx.getInventory(),
    // not automatically with every transaction query. This avoids unnecessary joins.[web:31]

    @JoinColumn(name = "inventory_id", nullable = false)
    // Specifies the foreign key column name in inventory_transactions table: inventory_id.
    // nullable = false means every transaction must be linked to an Inventory row (no orphan transaction).

    private Inventory inventory;
    // The Inventory entity this transaction belongs to.
    // This is the parent stock row whose quantity was changed.

    @Column(name = "transaction_type", nullable = false, length = 20)
    // Maps to transaction_type column, VARCHAR(20) NOT NULL.

    private String transactionType;  // ADJUSTMENT, RESERVATION, ALLOCATION, SALE
    // Describes what kind of operation this is:
    //  - "ADJUSTMENT"   : manual corrections or admin operations
    //  - "RESERVATION"  : reserving stock for an order
    //  - "ALLOCATION"   : allocating stock for a channel or campaign
    //  - "SALE"         : stock consumed by a sale/order

    @Column(name = "quantity_change", nullable = false)
    // Maps to quantity_change column, NOT NULL.

    private Integer quantityChange;
    // How much the quantity changed in this transaction.
    // Can be positive (increase stock) or negative (decrease stock).
    // This matches the quantityChange from AdjustInventoryRequest used in the service.

    @Column(name = "order_id")
    // Maps to order_id column (nullable).

    private Long orderId;
    // Optional reference to the order that caused this transaction, if any.
    // Useful for tracing stock changes back to specific orders.

    @Column(length = 100)
    // Maps to a column named "reference" (because no explicit name given) with VARCHAR(100) length.

    private String reference;
    // Optional free-text description/reference about the transaction:
    // e.g. "initial load", "manual fix", "damaged goods", etc.

    @Column(name = "created_at")
    // Maps to created_at column.

    private Instant createdAt;
    // Timestamp when this transaction was created.
    // In your service, this is set to Instant.now() when saving the record.
}
