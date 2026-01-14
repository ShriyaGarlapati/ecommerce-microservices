package com.ecommerce.inventory_service.repository;
// Package for repository interfaces in the inventory_service module.
// This layer is responsible for talking to the database (CRUD operations).

import com.ecommerce.inventory_service.entity.InventoryTransaction;
// Import the InventoryTransaction entity class.
// This entity is mapped to the table that stores each inventory change (audit/history).

import org.springframework.data.jpa.repository.JpaRepository;
// Import Spring Data JPA's JpaRepository interface.
// JpaRepository provides generic CRUD methods like save(), findById(), findAll(), deleteById(), etc.[web:31][web:41]

public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {
    // This is a Spring Data JPA repository interface for InventoryTransaction.
    // It extends JpaRepository<InventoryTransaction, Long> where:
    //  - InventoryTransaction is the entity type.
    //  - Long is the type of the primary key (ID) of InventoryTransaction.
    //
    // Because it extends JpaRepository:
    //  - You automatically get methods such as:
    //      save(transaction)        -> insert or update a transaction row
    //      findById(id)            -> fetch a transaction by primary key
    //      findAll()               -> fetch all transactions
    //      deleteById(id)          -> delete a row
    //  - You do NOT write an implementation; Spring generates it at runtime.[web:31][web:51]
    //
    // Right now there are no custom methods, but you can add them later, e.g.:
    //  List<InventoryTransaction> findByInventoryId(Long inventoryId);
}
