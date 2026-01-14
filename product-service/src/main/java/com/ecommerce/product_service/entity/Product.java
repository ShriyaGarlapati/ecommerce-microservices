package com.ecommerce.product_service.entity;
// Package for JPA entities in the product_service module.

import jakarta.persistence.*;
// JPA annotations: @Entity, @Table, @Id, @GeneratedValue, @Column, @ManyToOne, @OneToMany, @JoinColumn, etc.

import lombok.*;
// Lombok annotations: @Getter, @Setter, @NoArgsConstructor, @AllArgsConstructor, @Builder.

import java.time.LocalDateTime;
import java.util.List;
import java.math.BigDecimal;
// Java types for timestamps, collections, and money values.


@Entity
// Marks this class as a JPA entity.

@Table(name = "products", schema = "product_service")
// Maps this entity to product_service.products table in the database.[web:74]

@Getter
@Setter
// Lombok: generates getters and setters for all fields.

@NoArgsConstructor
// No-arg constructor required by JPA.

@AllArgsConstructor
// All-args constructor for convenience.

@Builder
// Builder API for fluently constructing Product instances.
public class Product {

    @Id
    // Primary key of the entity.

    @GeneratedValue(strategy = GenerationType.IDENTITY) // BIGSERIAL
    // Database identity / auto-increment (BIGSERIAL in Postgres) for id.[web:74]

    private Long id;
    // Unique ID of the product.


    @Column(nullable = false, unique = true, length = 100)
    // Maps to sku column, VARCHAR(100) NOT NULL, UNIQUE.

    private String sku;
    // Global product SKU (not per-variant).
    // ProductVariant will typically have its own variantSku.


    @Column(nullable = false, length = 255)
    // Maps to name column, VARCHAR(255) NOT NULL.

    private String name;
    // Human-readable product name, e.g. "Classic Red T-Shirt".


    @Column(nullable = false, unique = true, length = 255)
    // Maps to slug column, VARCHAR(255) NOT NULL, UNIQUE.

    private String slug;
    // URL-safe unique identifier for SEO-friendly URLs, e.g. "classic-red-tshirt".


    @Column(columnDefinition = "text")
    // Maps to description column with SQL type TEXT.

    private String description;
    // Long-form product description (HTML/Markdown/plain text).


    @Column(name = "short_description", length = 500)
    // Maps to short_description VARCHAR(500).

    private String shortDescription;
    // Short teaser/summary for product listings and previews.


    // category_id BIGINT REFERENCES product_service.categories(id)
    @ManyToOne(fetch = FetchType.LAZY)
    // Many products can belong to one category (many-to-one).
    // LAZY: Category is loaded only when getCategory() is called.[web:31]

    @JoinColumn(name = "category_id")
    // Foreign key column in products table is category_id (nullable).

    private Category category;
    // Category this product is assigned to.


    @Column(length = 100)
    // Maps to brand column, VARCHAR(100).

    private String brand;
    // Brand/manufacturer name, e.g. "Nike", "Adidas".


    // Product.weight DECIMAL(8,2)
    @Column(precision = 8, scale = 2)
    // Maps to weight DECIMAL(8,2).

    private BigDecimal weight;
    // Product weight (for shipping calculations), e.g. 0.50 kg.


    // dimensions JSONB (length, width, height)
    @Column(name = "dimensions")
    // Maps to dimensions column (likely JSONB or text in DB).

    private String dimensions;
    // JSON string storing dimensions, e.g. {"length":30,"width":20,"height":5}.


    @Column(name = "is_active")
    // Maps to is_active column.

    private Boolean isActive = true;
    // Whether this product is active/visible in the catalog.
    // Defaults to true when new Product object is created.


    @Column(name = "is_featured")
    // Maps to is_featured column.

    private Boolean isFeatured = false;
    // Flag for featuring this product on homepage, promotions, etc.
    // Defaults to false.


    @Column(name = "seo_title", length = 100)
    // Maps to seo_title VARCHAR(100).

    private String seoTitle;
    // SEO page title override (optional).


    @Column(name = "seo_description", columnDefinition = "text")
    // Maps to seo_description TEXT.

    private String seoDescription;
    // SEO meta description override (optional).


    // metadata JSONB (specs, materials)
    @Column(name = "metadata")
    // Maps to metadata column (likely JSONB).

    private String metadata;
    // JSON string for extra specs/materials, e.g. {"material":"cotton","fit":"regular"}.


    @Column(name = "created_at")
    // Maps to created_at column.

    private LocalDateTime createdAt = LocalDateTime.now();
    // Timestamp when product was created (default set when object is constructed).


    @Column(name = "updated_at")
    // Maps to updated_at column.

    private LocalDateTime updatedAt = LocalDateTime.now();
    // Timestamp when product was last updated (default now; should be updated explicitly on changes).


    // One product → many variants
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    // One-to-many relationship:
    //  - One Product has many ProductVariant rows.
    // mappedBy = "product": foreign key is on ProductVariant (field 'product').
    // cascade = ALL: persisting/removing Product cascades to variants.
    // orphanRemoval = true: removing a variant from the list deletes it from DB.[web:31]

    private List<ProductVariant> variants;
    // List of variants (e.g. different sizes/colors) for this product.
}
