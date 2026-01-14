package com.ecommerce.order_service.repository;
// Package for repository interfaces in the order_service module.
// Repositories provide data access (CRUD operations) for entities.

import com.ecommerce.order_service.entity.Shipment;
// Import the Shipment entity, which is mapped to the order_service.shipments table.

import org.springframework.data.jpa.repository.JpaRepository;
// Import Spring Data JPA's JpaRepository base interface.
// It provides standard CRUD operations and query method support.[web:31][web:67]

public interface ShipmentRepository extends JpaRepository<Shipment, Long> {
    // Repository interface for the Shipment entity.
    //
    // Extending JpaRepository<Shipment, Long> means:
    //  - Entity type: Shipment
    //  - Primary key type: Long
    //
    // Spring Data will auto-generate the implementation at runtime, so you do NOT implement this manually.
    //
    // Out of the box you get:
    //  - save(shipment)          -> insert or update a shipment
    //  - findById(id)            -> fetch a shipment by its ID
    //  - findAll()               -> fetch all shipments
    //  - deleteById(id)          -> delete by ID
    //
    // Later, you can add custom methods like:
    //  List<Shipment> findByOrderId(Long orderId);
    // if you need to query shipments per order.
}
