package com.ecommerce.order_service.entity;
// Package for JPA entity classes in the order_service module.

import jakarta.persistence.*;
// JPA annotations: @Entity, @Table, @Id, @GeneratedValue, @ManyToOne, @JoinColumn, @Column, etc.

import lombok.*;
// Lombok annotations: @Getter, @Setter, @NoArgsConstructor, @AllArgsConstructor, @Builder.

import java.time.Instant;
// Instant is used to represent timestamps (shipped/delivered times in UTC).


@Entity
// Marks this class as a JPA entity.

@Table(name = "shipments", schema = "order_service")
// Maps this entity to order_service.shipments table in PostgreSQL.[web:74]

@Getter
@Setter
// Lombok generates getters and setters for all fields.

@NoArgsConstructor
// No-argument constructor required by JPA.

@AllArgsConstructor
// All-arguments constructor (one parameter per field).

@Builder
// Builder API for constructing Shipment instances.
public class Shipment {

    @Id
    // Primary key of the entity.

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Use database identity (auto-increment / BIGSERIAL) for primary key generation.[web:74]

    private Long id;
    // Unique ID for each shipment row.


    // Many shipments can be linked to one order
    @ManyToOne(fetch = FetchType.LAZY)
    // Many Shipment rows belong to one Order (many-to-one relationship).
    // LAZY: the Order is loaded only when shipment.getOrder() is accessed, not automatically,
    // which helps performance when listing shipments without always loading full Order details.[web:31]

    @JoinColumn(name = "order_id", nullable = false)
    // The foreign key column in shipments table is order_id (NOT NULL).
    // This column points to Order.id in the orders table.

    private Order order;
    // Reference back to the parent Order entity this shipment is associated with.
    // In Order, you have a matching @OneToMany(mappedBy = "order") List<Shipment> shipments.


    @Column(name = "tracking_number", length = 100)
    // Maps to tracking_number column, VARCHAR(100), nullable by default.

    private String trackingNumber;
    // Tracking number provided by the carrier (e.g., "1Z999AA10123456784").


    @Column(length = 50)
    // Maps to carrier column (implicit name), VARCHAR(50).

    private String carrier;
    // Name of the shipping carrier (e.g., "UPS", "FedEx", "DHL").


    @Column(name = "shipped_at")
    // Maps to shipped_at timestamp column.

    private Instant shippedAt;
    // Timestamp when the shipment was handed over to the carrier.


    @Column(name = "delivered_at")
    // Maps to delivered_at timestamp column.

    private Instant deliveredAt;
    // Timestamp when the shipment was delivered to the customer.


    @Column(length = 30)
    // Maps to status column (implicit name), VARCHAR(30).

    private String status;
    // Shipment status, e.g. "PENDING", "SHIPPED", "IN_TRANSIT", "DELIVERED", "RETURNED".
}
