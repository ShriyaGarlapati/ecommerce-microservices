package com.ecommerce.order_service.repository;
// Package for repository interfaces in the order_service module.
// Repositories are responsible for data access (CRUD operations) on entities.

import com.ecommerce.order_service.entity.OrderItem;
// Import the OrderItem entity, which is mapped to the order_service.order_items table.

import org.springframework.data.jpa.repository.JpaRepository;
// Import Spring Data JPA's JpaRepository interface.
// JpaRepository provides ready-made CRUD methods (save, findById, findAll, deleteById, etc.).[web:31][web:67]

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    // This is a Spring Data JPA repository interface for the OrderItem entity.
    //
    // By extending JpaRepository<OrderItem, Long>:
    //  - OrderItem is the entity type managed by this repository.
    //  - Long is the type of the primary key (id) of OrderItem.
    //
    // Spring Data automatically generates the implementation at runtime, so you do NOT
    // write any class that implements this interface.
    //
    // You can already do:
    //  - orderItemRepository.save(item);
    //  - orderItemRepository.findById(id);
    //  - orderItemRepository.findAll();
    //  - orderItemRepository.deleteById(id);
    //
    // Later, if needed, you can add custom query methods like:
    //  List<OrderItem> findByOrderId(Long orderId);
}
