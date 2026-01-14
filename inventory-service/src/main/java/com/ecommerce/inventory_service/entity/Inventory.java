package com.ecommerce.inventory_service.entity;
// Package for JPA entity classes in the inventory_service.
// Entity classes are mapped directly to database tables.

import jakarta.persistence.*;
// JPA (Jakarta Persistence) annotations and types:
//  - @Entity, @Table, @Id, @GeneratedValue, @Column, etc.
// These define how this class maps to a relational database table.

import lombok.*;
// Lombok annotations to generate constructors, getters, setters, and builder:
//  - @Getter, @Setter, @NoArgsConstructor, @AllArgsConstructor, @Builder.

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
// Standard Java types used in entities.
// Here only Instant and UUID are actually used in this class; the others are unused imports.


@Entity
// Marks this class as a JPA entity.
// JPA will treat instances of this class as rows in a database table.

@Table(name = "inventory", schema = "inventory_service")
// Maps this entity to the table "inventory" in the schema "inventory_service" in your database.
// So the full table is inventory_service.inventory.

@Getter
@Setter
// Lombok generates getters and setters for all fields.
// This is required by JPA proxies and also convenient for your code.

@NoArgsConstructor
// Lombok generates a no-argument constructor.
// JPA requires a no-arg constructor (at least protected/public) to create entity instances via reflection.

@AllArgsConstructor
// Lombok generates an all-arguments constructor (one parameter per field).
// Useful for tests or manual construction if needed.

@Builder
// Lombok generates a builder API for this entity:
// Inventory inv = Inventory.builder().tenantId(...).productId(...).build();
// You use this in the service when creating new Inventory records.
public class Inventory {

    @Id
    // Marks this field as the primary key of the entity (the table's PK).

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Instructs JPA to use the database's identity/auto-increment mechanism to generate IDs.
    // For PostgreSQL this usually means using a serial/identity column.
    // The DB assigns the value; JPA reads it after insert.[web:31]

    private Long id;
    // Primary key column of the inventory table.
    // Uniquely identifies each inventory row.

    @Column(name = "tenant_id", nullable = false)
    // Maps this field to the column tenant_id in the table.
    // nullable = false means the column is NOT NULL in the database.

    private UUID tenantId;
    // Identifies which tenant (store/business) this inventory belongs to.
    // Using UUID helps uniquely identify tenants across services.

    @Column(name = "product_id", nullable = false)
    // Maps this field to product_id (NOT NULL).
    // Typically a foreign key to the product-service's product table (conceptually).

    private Long productId;
    // ID of the product associated with this inventory entry.

    @Column(name = "variant_sku", nullable = false, unique = true, length = 100)
    // Maps to variant_sku column.
    // nullable = false: cannot be null.
    // unique = true: DB enforces that no two rows share the same SKU.
    // length = 100: VARCHAR(100) limit in DB.

    private String variantSku;
    // Business key for this inventory row, e.g. "TSHIRT-RED-M".
    // Other services use this to look up inventory.

    @Column(name = "total_quantity", nullable = false)
    // Maps to total_quantity (NOT NULL).

    private Integer totalQuantity;
    // Total physical stock for this SKU in the warehouse.
    // This is the raw count of units.

    @Column(name = "reserved_quantity", nullable = false)
    // Maps to reserved_quantity (NOT NULL).

    private Integer reservedQuantity;
    // Quantity reserved for specific orders but not yet shipped.
    // These units are not available for new orders.

    @Column(name = "allocated_quantity", nullable = false)
    // Maps to allocated_quantity (NOT NULL).

    private Integer allocatedQuantity;
    // Quantity allocated for special purposes or channels.
    // Also subtracted from what is considered freely available.

    @Column(name = "reorder_point")
    // Maps to reorder_point column (nullable by default).

    private Integer reorderPoint;
    // Threshold for "low stock".
    // When available quantity drops to this value, you should consider restocking.

    @Column(name = "supplier_id")
    // Maps to supplier_id column (nullable).
    // Can be used to store which supplier is associated with this inventory.

    private UUID supplierId;
    // Identifier of the supplier for this inventory, if needed.

    @Column(name = "last_updated")
    // Maps to last_updated column.

    private Instant lastUpdated;
    // Timestamp of the last change to this inventory row.
    // The service updates this when adjusting inventory.
}




/*
-- Create schema for inventory-service (if not already present)
CREATE SCHEMA IF NOT EXISTS inventory_service;

-- Create table that matches your Inventory entity
CREATE TABLE IF NOT EXISTS inventory_service.inventory (
    id BIGSERIAL PRIMARY KEY,              -- @Id + @GeneratedValue(strategy = IDENTITY)

    tenant_id   UUID      NOT NULL,        -- @Column(name = "tenant_id", nullable = false)
    product_id  BIGINT    NOT NULL,        -- @Column(name = "product_id", nullable = false)

    variant_sku VARCHAR(100) NOT NULL UNIQUE,  -- @Column(name = "variant_sku", nullable = false, unique = true, length = 100)

    total_quantity     INTEGER NOT NULL,   -- @Column(name = "total_quantity", nullable = false)
    reserved_quantity  INTEGER NOT NULL,   -- @Column(name = "reserved_quantity", nullable = false)
    allocated_quantity INTEGER NOT NULL,   -- @Column(name = "allocated_quantity", nullable = false)

    reorder_point INTEGER,                 -- @Column(name = "reorder_point")
    supplier_id  UUID,                     -- @Column(name = "supplier_id")

    last_updated TIMESTAMP                 -- @Column(name = "last_updated")
);


*/

/*

Spring creates your inventory_service.inventory table by combining:

Your entity class (Inventory)

Your JPA provider (Hibernate)

Your JPA settings (mainly spring.jpa.hibernate.ddl-auto)

Below is the beginner-friendly flow.

1. Spring scans your entity
When inventory-service starts:

Spring Boot auto-configures JPA (via spring-boot-starter-data-jpa).

It scans your classpath for @Entity classes like:

•	Hibernate reads:
o	@Table → schema name + table name.
o	@Id + @GeneratedValue → primary key and identity strategy.
o	@Column settings → column names, nullability, length, uniqueness.

2. ddl-auto tells Hibernate what to do
In application.yml or application.properties, you control schema generation:
text
spring:
  jpa:
    hibernate:
      ddl-auto: update   # or create / create-drop / validate / none
Meaning:
•	create
o	Drop existing tables (if possible) and create from scratch based on entities.
•	update
o	Compare entities to existing tables and add/modify columns to match (no drop).
•	validate
o	Check that tables/columns exist and match entities; no changes, but will fail if mismatch.
•	none (or not set)
o	Hibernate does not touch schema; you must create tables yourself (e.g., with Flyway).
For your case:
•	If ddl-auto=update and the DB is empty:
o	Hibernate generates a CREATE TABLE inventory_service.inventory (...) statement that matches your entity mapping and executes it at startup.
•	If ddl-auto=create:
o	It will drop existing inventory_service.inventory (if exists) and recreate it.

3. How the mapping becomes SQL
From your annotations, Hibernate infers SQL types:
•	Long id with @Id @GeneratedValue(strategy = IDENTITY) → id BIGSERIAL PRIMARY KEY
•	UUID tenantId with nullable = false → tenant_id UUID NOT NULL
•	String variantSku with length = 100, unique = true, nullable = false →
variant_sku VARCHAR(100) NOT NULL UNIQUE
•	Integer totalQuantity with nullable = false → total_quantity INTEGER NOT NULL
•	etc.
It then sends the generated DDL to PostgreSQL (if ddl-auto allows it).

4. Typical dev vs prod setup
•	Development:
o	Use ddl-auto=update so you can just:
	Write entity → run app → table appears automatically.
o	Good for fast iteration, but be careful with unexpected changes.
•	Production:
o	Use ddl-auto=validate or none.
o	Manage schema via migrations (Flyway/Liquibase) using the SQL you saw earlier.
o	This avoids accidental schema changes in a live database.
So: Spring doesn’t “magically” know SQL; Hibernate reads your entity annotations, generates the corresponding CREATE TABLE / ALTER TABLE statements, and runs them at startup when spring.jpa.hibernate.ddl-auto is set to create or update.



 */