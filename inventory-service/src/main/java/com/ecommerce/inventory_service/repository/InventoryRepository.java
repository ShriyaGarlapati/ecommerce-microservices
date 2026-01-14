package com.ecommerce.inventory_service.repository;
// Package for repository interfaces of the inventory_service.
// Repositories are used to talk to the database (CRUD operations).

import com.ecommerce.inventory_service.entity.Inventory;
// Import the Inventory entity class, which is mapped to the inventory table in the database.

import org.springframework.data.jpa.repository.JpaRepository;
// Import Spring Data JPA's JpaRepository interface.
// This gives you many ready-made methods like save(), findById(), findAll(), deleteById(), etc.[web:31][web:41]

import java.util.Optional;
// Import Optional, a container type that may or may not contain a non-null value.
// It's used here to represent "maybe an Inventory exists for this SKU, maybe not".

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    // This is a Spring Data JPA repository interface.
    // It extends JpaRepository<Inventory, Long> where:
    //  - Inventory is the entity type.
    //  - Long is the type of the primary key (ID) of the Inventory entity.
    //
    // By extending JpaRepository, Spring Data automatically provides:
    //  - save(), findById(), findAll(), delete(), etc.
    // No implementation class is needed; Spring generates it at runtime.[web:31][web:51]

    Optional<Inventory> findByVariantSku(String variantSku);
    // This is a custom query method.
    // The method name follows Spring Data JPA's naming convention:
    //  "findBy" + fieldName -> Spring will parse the name and generate a query.
    //
    // Here, findByVariantSku means:
    //  - Look for an Inventory where the 'variantSku' field equals the given variantSku parameter.
    //  - Return the result wrapped in Optional<Inventory>.
    //
    // If a matching row is found, Optional will contain the Inventory.
    // If no row is found, Optional will be empty.
    // This is used in your service as:
    //  inventoryRepository.findByVariantSku(sku).orElseThrow(...)
    // to handle "not found" cases cleanly.
}
