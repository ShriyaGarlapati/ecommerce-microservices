package com.ecommerce.order_service.repository;
// Package for repository interfaces in the order_service module.
// Repositories are responsible for data access (CRUD and queries) on entities.

import com.ecommerce.order_service.entity.Order;
// Import the Order entity, which is mapped to the order_service.orders table.

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
// Spring Data abstractions for pagination:
//  - Page<T> represents a single page of results plus metadata (total pages, etc.).
//  - Pageable represents paging + sorting information (page number, size, sort).

import org.springframework.data.jpa.repository.JpaRepository;
// Spring Data JPA base repository interface that provides CRUD methods and query derivation.[web:31][web:67]

public interface OrderRepository extends JpaRepository<Order, Long> {
    // This is a repository for the Order entity.
    // Extending JpaRepository<Order, Long> means:
    //  - Entity type: Order
    //  - Primary key type: Long
    //
    // Spring will auto-generate an implementation at runtime (no manual implementation class needed).

    Order findByOrderNumber(String orderNumber);
    // Derived query method:
    //  - Spring parses the method name "findByOrderNumber".
    //  - It generates a query like: SELECT o FROM Order o WHERE o.orderNumber = :orderNumber
    // Return type is Order (not Optional), so:
    //  - Returns the Order entity if found.
    //  - Returns null if not found (you can wrap in Optional at service layer if you prefer).[web:31]

    Page<Order> findByUserId(Long userId, Pageable pageable);
    // Another derived query method with pagination:
    //  - Query: SELECT o FROM Order o WHERE o.userId = :userId
    //  - Pageable parameter tells Spring Data which page, size, and sort to apply.[web:67]
    //  - Returns a Page<Order>:
    //      - getContent() -> List<Order> for this page
    //      - getTotalPages(), getTotalElements(), etc.
    //
    // Use this to fetch a paginated list of orders for a given user, e.g. "My Orders" screen.
}
