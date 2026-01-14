package com.ecommerce.product_service.entity;
// Package for JPA entities in the product_service module.

import jakarta.persistence.*;
// JPA annotations: @Entity, @Table, @Id, @GeneratedValue, @Column, @ManyToOne, @JoinColumn.

import lombok.*;
// Lombok annotations: @Getter, @Setter, @NoArgsConstructor, @AllArgsConstructor, @Builder.

import java.time.LocalDateTime;
// LocalDateTime is used for createdAt timestamp.


@Entity
// Marks this class as a JPA entity (persistent object).

@Table(name = "categories", schema = "product_service")
// Maps this entity to product_service.categories table in the database.[web:74]

@Getter
@Setter
// Lombok: generates getters and setters for all fields.

@NoArgsConstructor
// No-arg constructor required by JPA.

@AllArgsConstructor
// All-args constructor for convenience.

@Builder
// Builder API for constructing Category instances.
public class Category {

    @Id
    // Primary key of the entity.

    @GeneratedValue(strategy = GenerationType.IDENTITY) // BIGSERIAL
    // Database uses identity / auto-increment (BIGSERIAL in Postgres) for id.[web:74]

    private Long id;
    // Unique identifier for the category.


    @Column(nullable = false, length = 100)
    // Maps to name column, VARCHAR(100) NOT NULL.

    private String name;
    // Human-readable category name, e.g. "Men's T-Shirts".


    @Column(nullable = false, unique = true, length = 100)
    // Maps to slug column, VARCHAR(100) NOT NULL, UNIQUE.

    private String slug;
    // URL-safe unique identifier, e.g. "mens-tshirts".
    // Used in URLs or APIs to identify the category without using the ID.


    // parent_id BIGINT REFERENCES product_service.categories(id)
    @ManyToOne(fetch = FetchType.LAZY)
    // Many child categories can share the same parent category (self-referencing many-to-one).
    // LAZY: parent Category is only loaded when getParent() is accessed.[web:31]

    @JoinColumn(name = "parent_id")
    // Foreign key column in categories table is parent_id (nullable).
    // Points to categories.id of the parent category.

    private Category parent;
    // Parent category in the hierarchy (null for root categories).


    @Column(nullable = false)
    // Maps to level column (implicit name) NOT NULL.

    private Integer level;
    // Depth level in the category tree:
    // e.g. 0 or 1 for root, 2 for subcategory, etc.
    // Useful for building navigation menus and queries.


    @Column(name = "is_active")
    // Maps to is_active column (nullable by default).

    private Boolean isActive = true;
    // Whether this category is active/visible.
    // Defaults to true when new Category is created (at Java object level).


    // metadata JSONB (SEO, display settings)
    @Column(columnDefinition = "jsonb")
    // Maps to metadata column with explicit type JSONB in Postgres.[web:63][web:74]

    private String metadata;
    // JSON string for extra data:
    // e.g. SEO title/description, display settings, icons, filters, etc.
    // Stored as String in Java, JSONB in DB.


    @Column(name = "created_at")
    // Maps to created_at column.

    private LocalDateTime createdAt = LocalDateTime.now();
    // Timestamp when the category was created.
    // Default is set at object construction time using LocalDateTime.now().
}
