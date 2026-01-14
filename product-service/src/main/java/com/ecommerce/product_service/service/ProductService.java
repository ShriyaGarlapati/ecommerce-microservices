package com.ecommerce.product_service.service;
// Service layer for product_service. Contains business logic for products and variants.

import com.ecommerce.product_service.dto.ProductRequest;
import com.ecommerce.product_service.dto.ProductResponse;
import com.ecommerce.product_service.dto.ProductVariantRequest;
// DTOs for incoming product create requests and outgoing responses.

import com.ecommerce.product_service.entity.Category;
import com.ecommerce.product_service.entity.Product;
import com.ecommerce.product_service.entity.ProductVariant;
// JPA entities mapped to product_service.categories, products, product_variants.

import com.ecommerce.product_service.repository.CategoryRepository;
import com.ecommerce.product_service.repository.ProductRepository;
import com.ecommerce.product_service.repository.ProductVariantRepository;
// Spring Data JPA repositories for accessing Category, Product, ProductVariant tables.[web:133][web:139]

import lombok.RequiredArgsConstructor;
// Lombok: generates constructor for final fields (repositories).

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
// Spring Data domain types (Page, Pageable, Sort) and @Transactional for transaction management.[web:137][web:146]

import java.time.LocalDateTime;
// Used for createdAt / updatedAt timestamps.


@Service
// Marks this class as a Spring service component (business logic layer).

@RequiredArgsConstructor
// Lombok: generates a constructor with parameters for the three repositories,
// enabling constructor-based dependency injection.
public class ProductService {

    private final ProductRepository productRepository;
    // Repository for Product entities.

    private final ProductVariantRepository productVariantRepository;
    // Repository for ProductVariant entities.

    private final CategoryRepository categoryRepository;
    // Repository for Category entities.


    @Transactional
    // Method runs inside a database transaction:
    //  - Save product and variants atomically.
    //  - If an exception occurs, the whole transaction is rolled back.[web:126]

    public ProductResponse createProduct(ProductRequest request) {
        // Create a new product (and its variants) from the incoming DTO.

        Category category = categoryRepository.findById(request.getCategoryId())
                // Lookup the Category from DB using the ID in the request.

                .orElseThrow(() -> new IllegalArgumentException("Category not found: " + request.getCategoryId()));
        // If category does not exist, throw an exception (can't create product without a valid category).

        Product product = Product.builder()
                // Build a Product entity using Lombok's builder API.

                .sku(request.getSku())
                .name(request.getName())
                .slug(request.getSlug())
                .description(request.getDescription())
                .shortDescription(request.getShortDescription())
                .category(category)
                .brand(request.getBrand())
                .weight(request.getWeight())
                .dimensions(request.getDimensions())
                .isActive(request.getIsActive())
                .isFeatured(request.getIsFeatured())
                .seoTitle(request.getSeoTitle())
                .seoDescription(request.getSeoDescription())
                .metadata(request.getMetadata())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                // Initialize timestamps at creation.

                .build();

        Product saved = productRepository.save(product);
        // Persist the Product in DB and get the saved instance with generated ID.

        if (request.getVariants() != null) {
            // If the request contains variant definitions, create ProductVariant entities for each.

            for (ProductVariantRequest vReq : request.getVariants()) {
                ProductVariant variant = ProductVariant.builder()
                        .product(saved)
                        // Associate variant with the saved Product (sets product_id FK).

                        .variantSku(vReq.getVariantSku())
                        .attributes(vReq.getAttributes())
                        .price(vReq.getPrice())
                        .comparePrice(vReq.getComparePrice())
                        .costPrice(vReq.getCostPrice())
                        .stockQuantity(vReq.getStockQuantity())
                        .lowStockThreshold(vReq.getLowStockThreshold())
                        .weightAdjustment(vReq.getWeightAdjustment())
                        .isActive(vReq.getIsActive())
                        .barcode(vReq.getBarcode())
                        .images(vReq.getImages())
                        .build();

                productVariantRepository.save(variant);
                // Persist each ProductVariant row.
                // (You could also attach variants to product.getVariants() and rely on cascade,
                // but here you are saving explicitly.)
            }
        }

        Product withVariants = productRepository.findById(saved.getId()).orElseThrow();
        // Reload the product from DB so that its variants collection is populated as well.
        // This ensures ProductResponse.fromEntity() sees the variants list.

        return ProductResponse.fromEntity(withVariants);
        // Convert the entity (with category and variants) into a ProductResponse DTO for the API.
    }

    @Transactional(readOnly = true)
    // Read-only transaction, optimized for queries; no DB changes are flushed.[web:126]

    public Page<ProductResponse> getProducts(String search,
                                             Long categoryId,
                                             int page,
                                             int size,
                                             String sort) {

        Sort sortSpec = parseSort(sort);
        // Convert the sort string ("price,asc" etc.) into a Spring Sort object.

        Pageable pageable = PageRequest.of(page, size, sortSpec);
        // Construct a Pageable with page index, page size, and sorting configuration.[web:137][web:146]

        Page<Product> productPage;
        // This will hold the result page of Product entities.

        if (search != null && !search.isBlank()) {
            // If a search term is provided, filter by name (case-insensitive).

            productPage = productRepository.findByNameContainingIgnoreCase(search, pageable);
            // Derived query: SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER('%search%') with pagination.[web:132][web:139]
        } else if (categoryId != null) {
            // If category filter is provided (and no search term), filter by category.

            productPage = productRepository.findByCategory_Id(categoryId, pageable);
            // Derived query using nested property: category.id (category_Id in method name).
            // JPA builds: WHERE p.category.id = :categoryId with pagination.[web:133][web:140]
        } else {
            // No search or category filter: return all products paginated.

            productPage = productRepository.findAll(pageable);
            // Standard Spring Data method that returns a Page<Product> with sorting/paging.[web:135][web:137]
        }

        return productPage.map(ProductResponse::fromEntity);
        // Use Page.map(...) to convert each Product to ProductResponse while keeping paging metadata.[web:136][web:95]
    }

    private Sort parseSort(String sort) {
        // "price,asc" or "name,desc"
        // Parses a sort query string into a Sort object.

        if (sort == null || sort.isBlank()) {
            return Sort.by("name").ascending();
            // Default sort: by name ascending if no sort parameter provided.
        }
        String[] parts = sort.split(",");
        String prop = parts[0];
        String dir = parts.length > 1 ? parts[1] : "asc";
        return "desc".equalsIgnoreCase(dir)
                ? Sort.by(prop).descending()
                : Sort.by(prop).ascending();
        // If dir is "desc", use descending sort; otherwise ascending.
        // Example:
        //  - "price,desc" -> Sort.by("price").descending()
        //  - "createdAt,asc" -> Sort.by("createdAt").ascending()
    }
}
