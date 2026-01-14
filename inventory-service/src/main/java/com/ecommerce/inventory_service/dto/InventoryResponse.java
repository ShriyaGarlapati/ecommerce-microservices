package com.ecommerce.inventory_service.dto;
// Package for DTO (Data Transfer Object) classes in the inventory_service.
// DTOs are used to move data between layers (service → controller → client) without exposing entities directly.

import lombok.Builder;
// Lombok @Builder generates a builder API for this class.
// It lets you create objects in a readable way like:
// InventoryResponse resp = InventoryResponse.builder().variantSku("TSHIRT-RED-M").totalQuantity(50).build();

import lombok.Data;
// Lombok @Data generates boilerplate code:
//  - Getters and setters for all fields
//  - toString()
//  - equals() and hashCode()
// This keeps the class concise and easy to use as a simple data carrier.

@Data
// Applies Lombok @Data to this class so all fields have getters/setters, etc.

@Builder
// Applies Lombok @Builder so you can construct instances using the builder pattern.
// This is especially useful in the service layer when mapping from entity to DTO.
public class InventoryResponse {

    private String variantSku;
    // SKU of the specific product variant this response is about.
    // Example: "TSHIRT-RED-M".
    // Helps clients and other services know which variant’s inventory is being reported.

    private Long productId;
    // ID of the product associated with this variant.
    // Useful for joining or displaying product information in clients.

    private Integer totalQuantity;
    // Total physical stock in the warehouse for this SKU.
    // This is the full count of units, regardless of whether some are reserved or allocated.

    private Integer reservedQuantity;
    // Quantity that has been reserved for specific orders.
    // These units are not free to sell to new customers until the reservation is released or converted to shipped.

    private Integer allocatedQuantity;
    // Quantity that has been allocated for specific purposes/channels.
    // Depending on your design, this might represent stock assigned to a particular sales channel or campaign.

    private Integer availableQuantity;  // computed in service
    // Quantity that is actually available to sell right now.
    // In your service, this is computed as:
    //   available = totalQuantity - reservedQuantity - allocatedQuantity.
    // It is not stored in the DB directly; it is calculated and filled in the service.

    private Integer reorderPoint;
    // Threshold below which stock is considered "low".
    // When available (or total) quantity drops to or below this value,
    // the system or admins may trigger a restock/purchase order.
}
