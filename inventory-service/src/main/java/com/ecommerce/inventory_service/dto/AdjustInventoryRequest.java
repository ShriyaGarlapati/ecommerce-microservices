package com.ecommerce.inventory_service.dto;
// Package for DTO (Data Transfer Object) classes of the inventory_service.
// DTOs are used to carry data between layers (controller ↔ service) and over the network (HTTP JSON).

import lombok.Data;
// Lombok @Data generates boilerplate code for you at compile time:
//  - Getters for all fields
//  - Setters for all fields
//  - toString(), equals(), and hashCode()
//  - A required-args constructor in some cases
// This means you don't need to manually write getters/setters for this class.

import org.antlr.v4.runtime.misc.NotNull;
// This NotNull annotation comes from Antlr utilities, not from Jakarta Validation.
// It is NOT the standard bean validation annotation usually used in Spring validation.
// (Normally you would use jakarta.validation.constraints.NotNull here.)

import jakarta.validation.constraints.Min;
// @Min is a Jakarta Bean Validation constraint that ensures a numeric value
// is greater than or equal to the specified minimum (here, 1).
// It is used by @Valid in the controller to validate incoming request data.

import java.util.UUID;
// UUID is a type representing a universally unique identifier.
// Here it's used for tenantId to uniquely identify tenants in a multi-tenant system.

@Data
// Lombok will generate getters, setters, toString, equals, and hashCode for this class.
// This makes the DTO easier to work with without boilerplate code.
public class AdjustInventoryRequest {

    @NotNull
    // Intended to indicate that this field must not be null.
    // In normal Spring validation, this would be jakarta.validation.constraints.NotNull,
    // so that @Valid on the controller triggers validation errors if variantSku is missing.

    private String variantSku;
    // The SKU of the specific product variant whose inventory is being adjusted.
    // Example: "TSHIRT-RED-M".
    // This is the key used by the InventoryService to find or create the Inventory record.

    @NotNull
    // Indicates productId must not be null (intended semantic).
    // Typically, this is the ID of the product in the product-service database.

    private Long productId;
    // The productId associated with this inventory adjustment.
    // This helps link inventory records to a product entity in your product-service.

    @NotNull
    // Indicates tenantId must not be null (intended semantic).
    // Used for multi-tenant systems where multiple stores/tenants share the same platform.

    private UUID tenantId;
    // Unique identifier for the tenant (store, seller, or business).
    // Using UUID makes cross-service correlation and uniqueness easier.

    // Positive → add stock, negative → reduce stock
    // This comment explains the business meaning of quantityChange:
    //  - Positive value means stock is being added (e.g., new shipment from supplier).
    //  - Negative value would normally mean stock is being removed (e.g., damaged goods, manual adjustment).

    @NotNull
    // Indicates quantityChange must not be null.

    @Min(1)
    // Validation constraint: quantityChange must be >= 1.
    // This ensures the request does not try to change inventory by 0 or a negative number
    // at the DTO validation level.
    // (Note: combined with the comment above, you might later reconsider how you model negative changes.)

    private Integer quantityChange;
    // The amount by which to adjust the stock.
    // Because of @Min(1), this value must be at least 1.
    // The service layer will interpret it (currently) as “delta to apply to totalQuantity”.

    @NotNull
    // Indicates transactionType must not be null.

    private String transactionType;  // e.g. ADJUSTMENT
    // A string describing the type of inventory transaction.
    // Example values might be:
    //  - "ADJUSTMENT"     : manual correction or admin operation.
    //  - "RESTOCK"        : stock coming from supplier.
    //  - "ORDER_RESERVE"  : reserving stock for an order.
    //  - "ORDER_RELEASE"  : releasing reserved stock back to available.

    private Long orderId;
    // Optional: ID of the order related to this adjustment, if any.
    // This is useful when the adjustment is tied to a specific order (reserve, release, etc.).
    // It can be null for generic adjustments not tied to an order.

    private String reference;
    // Optional free-text field to store extra information about the adjustment.
    // Examples:
    //  - "initial stock import"
    //  - "manual correction by admin"
    //  - "damaged goods write-off"
}
