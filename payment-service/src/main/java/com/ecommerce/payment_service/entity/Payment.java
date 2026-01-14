package com.ecommerce.payment_service.entity;
// Package for JPA entity classes in the payment_service module.

import jakarta.persistence.*;
// JPA annotations: @Entity, @Table, @Id, @GeneratedValue, @Column, @OneToMany, etc.

import lombok.*;
// Lombok annotations: @Getter, @Setter, @NoArgsConstructor, @AllArgsConstructor, @Builder.

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
// Java types used for fields: BigDecimal for money, Instant for timestamps, UUID for tenant IDs.


@Entity
// Marks this class as a JPA entity (persistent object).

@Table(name = "payments", schema = "payment_service")
// Maps this entity to the "payments" table in the "payment_service" schema.
// Full table: payment_service.payments.[web:74]

@Getter
@Setter
// Lombok: generates getters and setters for all fields.

@NoArgsConstructor
// No-arg constructor required by JPA.

@AllArgsConstructor
// All-args constructor for convenience.

@Builder
// Builder API for constructing Payment instances fluently.
public class Payment {

    @Id
    // Primary key of the entity.

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Use DB identity (auto-increment / BIGSERIAL in Postgres) for the primary key.[web:74]

    private Long id;
    // Unique ID of this payment record.


    @Column(name = "order_id", nullable = false, unique = true)
    // Maps to order_id column, NOT NULL, UNIQUE.
    // UNIQUE means one Payment row per order (1:1 order-payment constraint).

    private Long orderId;
    // ID of the order this payment belongs to (from order-service).


    @Column(name = "tenant_id", nullable = false)
    // Maps to tenant_id column, NOT NULL.

    private UUID tenantId;
    // Tenant/store that owns this payment (multi-tenant design).


    @Column(nullable = false, precision = 12, scale = 2)
    // Maps to amount column, DECIMAL(12,2), NOT NULL.

    private BigDecimal amount;
    // Amount to be charged for this payment (total or part, depending on design).


    @Column(length = 3)
    // Maps to currency column (implicit name), VARCHAR(3).

    private String currency;
    // Currency code, e.g. "USD", "EUR".


    @Column(name = "payment_method", nullable = false, length = 50)
    // Maps to payment_method column, VARCHAR(50), NOT NULL.

    private String paymentMethod;  // CARD, ACH, PAYPAL
    // Type of payment method used, such as CARD, ACH, PAYPAL, UPI, etc.


    @Column(name = "payment_method_data", nullable = false)
    // Maps to payment_method_data column, NOT NULL.

    private String paymentMethodData; // store as JSON string
    // Opaque data about the payment method, stored as JSON text:
    // e.g. last4, brand, token, etc. (depending on gateway).


    @Column(length = 50)
    // Maps to gateway column (implicit name), VARCHAR(50).

    private String gateway; // STRIPE, PAYPAL
    // Name of the payment gateway provider, such as STRIPE, PAYPAL, MOCK, etc.


    @Column(name = "gateway_transaction_id", length = 100)
    // Maps to gateway_transaction_id VARCHAR(100).

    private String gatewayTransactionId;
    // The transaction ID returned by the gateway for this payment.


    @Column(nullable = false, length = 20)
    // Maps to status column (implicit name), VARCHAR(20), NOT NULL.

    private String status; // PENDING, SUCCESS, FAILED
    // Overall payment status:
    //  - PENDING: initiated, waiting for gateway confirmation.
    //  - SUCCESS: charged successfully.
    //  - FAILED: charge attempt failed.


    @Column(name = "failure_code", length = 50)
    // Maps to failure_code VARCHAR(50).

    private String failureCode;
    // Short machine-readable error code from gateway (e.g. "CARD_DECLINED").


    @Column(name = "failure_reason", columnDefinition = "text")
    // Maps to failure_reason column with explicit SQL type TEXT.

    private String failureReason;
    // Human-readable description of why payment failed (if it fails).


    @Column(name = "refunds")
    // Maps to refunds column (type depends on DB definition; likely TEXT or JSONB).

    private String refunds; // JSON array string, optional
    // Optional JSON array string that can store aggregated refund information.
    // Note: you also have a dedicated Refund entity + table; this field may be redundant or used as a summary snapshot.


    @Column(name = "created_at")
    // Maps to created_at timestamp column.

    private Instant createdAt;
    // Timestamp when the payment record was created.


    @OneToMany(mappedBy = "payment", cascade = CascadeType.ALL, orphanRemoval = true)
    // One-to-many relationship:
    //  - One Payment can have many Refund rows.
    // mappedBy = "payment": the foreign key is on the Refund entity in its 'payment' field.
    // cascade = ALL: persisting/removing a Payment cascades operations to its Refunds.
    // orphanRemoval = true: removing a Refund from the list deletes it from DB.[web:31]

    private List<Refund> refundEntities;
    // List of individual Refund entities associated with this payment.
}
