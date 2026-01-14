package com.ecommerce.payment_service.entity;
// Package for JPA entities in the payment_service module.

import jakarta.persistence.*;
// JPA annotations: @Entity, @Table, @Id, @GeneratedValue, @ManyToOne, @JoinColumn, @Column, etc.

import lombok.*;
// Lombok annotations: @Getter, @Setter, @NoArgsConstructor, @AllArgsConstructor, @Builder.

import java.math.BigDecimal;
// BigDecimal is used for money amounts to avoid floating-point issues.


@Entity
// Marks this class as a JPA entity.

@Table(name = "refunds", schema = "payment_service")
// Maps this entity to the "refunds" table in the "payment_service" schema.
// Full name: payment_service.refunds.[web:74]

@Getter
@Setter
// Lombok generates getters and setters for all fields.

@NoArgsConstructor
// No-argument constructor required by JPA.

@AllArgsConstructor
// All-arguments constructor for convenience.

@Builder
// Builder API to create Refund instances fluently.
public class Refund {

    @Id
    // Primary key of the entity.

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // DB identity / auto-increment (BIGSERIAL in PostgreSQL).[web:74]

    private Long id;
    // Unique ID of this refund row.


    @ManyToOne(fetch = FetchType.LAZY)
    // Many refunds can belong to one payment (many-to-one relationship).
    // LAZY fetching: the Payment entity is loaded from DB only when refund.getPayment() is accessed.[web:31]

    @JoinColumn(name = "payment_id", nullable = false)
    // Foreign key column in refunds table is payment_id (NOT NULL),
    // pointing to Payment.id in payment_service.payments.

    private Payment payment;
    // Parent Payment entity for this refund.


    @Column(nullable = false, precision = 12, scale = 2)
    // Maps to amount column, DECIMAL(12,2), NOT NULL.

    private BigDecimal amount;
    // Amount that is being refunded.


    @Column(length = 100)
    // Maps to reason column (implicit name), VARCHAR(100).

    private String reason;
    // Short textual reason for the refund (e.g. "CUSTOMER_REQUEST", "DEFECTIVE_ITEM").


    @Column(name = "gateway_refund_id", length = 100)
    // Maps to gateway_refund_id VARCHAR(100).

    private String gatewayRefundId;
    // Identifier returned by the payment gateway for this refund (like a transaction ID for refunds).


    @Column(length = 20)
    // Maps to status column (implicit name), VARCHAR(20).

    private String status; // PENDING, SUCCESS, FAILED
    // Status of the refund:
    //  - PENDING: requested but not yet confirmed by gateway.
    //  - SUCCESS: refund completed successfully.
    //  - FAILED: refund attempt failed.
}
