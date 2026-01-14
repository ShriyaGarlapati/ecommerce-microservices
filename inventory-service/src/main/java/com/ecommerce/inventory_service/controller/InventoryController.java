package com.ecommerce.inventory_service.controller;
// Package declaration: this class belongs to the "controller" layer of the inventory_service module.
// Controller classes are responsible for handling HTTP requests and returning HTTP responses.

import com.ecommerce.inventory_service.dto.AdjustInventoryRequest;
// Import the DTO that represents the body of the POST /adjust request.
// This object will contain fields like variantSku, quantityChange, etc.

import com.ecommerce.inventory_service.dto.InventoryResponse;
// Import the DTO used as the response body for inventory-related endpoints.
// The controller will send this back to the client wrapped in a ResponseEntity.

import com.ecommerce.inventory_service.service.InventoryService;
// Import the InventoryService, which contains the business logic for reading and modifying inventory.
// The controller will delegate work to this service.

import lombok.RequiredArgsConstructor;
// Lombok annotation to auto-generate a constructor with required (final) fields.
// This is used for constructor-based dependency injection.

import org.springframework.http.ResponseEntity;
// ResponseEntity represents the full HTTP response (status code, headers, and body).
// It gives you flexibility to control HTTP status codes and headers.

import org.springframework.web.bind.annotation.*;
// Import Spring MVC annotations: @RestController, @RequestMapping, @GetMapping, @PostMapping,
// @PathVariable, @RequestBody, etc. These are used to map HTTP requests to methods.

import jakarta.validation.Valid;   // <-- ADD THIS
// Import the @Valid annotation from Jakarta Validation.
// It triggers validation on the request body based on constraints in the DTO (e.g., @NotNull, @Size).


@RestController
// Marks this class as a REST controller in Spring.
// It is a combination of @Controller + @ResponseBody, meaning:
//  - Spring will detect this class as a web controller.
//  - All methods will, by default, return JSON (or other formats) as the HTTP response body.

@RequestMapping("/api/inventory")
// Base URL path for all endpoints in this controller.
// Every method inside will have a URL that starts with "/api/inventory".
// Example full paths: "/api/inventory/{sku}", "/api/inventory/adjust".

@RequiredArgsConstructor
// Lombok creates a constructor that takes all final fields as parameters.
// Spring uses that constructor to inject InventoryService.
// This avoids manual @Autowired fields or constructors.
public class InventoryController {

    private final InventoryService inventoryService;
    // This is the service layer dependency used by the controller.
    // Because it is final and @RequiredArgsConstructor is present,
// Spring will inject an InventoryService bean at runtime via constructor injection.


    @GetMapping("/{sku}")
    // Maps HTTP GET requests to /api/inventory/{sku} to this method.
    // {sku} is a path variable part of the URL (e.g., /api/inventory/TSHIRT-RED-M).

    public ResponseEntity<InventoryResponse> getInventoryBySku(@PathVariable("sku") String sku) {
        // Method handles GET requests to fetch inventory details for a given SKU.
        // @PathVariable("sku") tells Spring to take the {sku} part from the URL and pass it as the sku parameter.
        // ResponseEntity<InventoryResponse> means this method returns an HTTP response
        // whose body is an InventoryResponse JSON, plus an HTTP status code.

        InventoryResponse response = inventoryService.getBySku(sku);
        // Call the service layer to perform the actual logic:
        //  - Look up inventory by SKU in the database.
        //  - Convert entity to InventoryResponse DTO.
        //  - Possibly throw an exception if not found.

        return ResponseEntity.ok(response);
        // Build an HTTP 200 OK response with the InventoryResponse as the body.
        // This is equivalent to HTTP status code 200 and JSON representing 'response'.
    }


    @PostMapping("/adjust")
    // Maps HTTP POST requests to /api/inventory/adjust to this method.
    // This endpoint modifies state, so POST is appropriate.

    public ResponseEntity<InventoryResponse> adjustInventory(
            @Valid @RequestBody AdjustInventoryRequest request) {
        // This method handles stock adjustments (increase or decrease).
        //
        // @RequestBody tells Spring to:
        //  - Read the HTTP request body (JSON).
        //  - Deserialize it into an AdjustInventoryRequest object using Jackson.
        //
        // @Valid tells Spring to:
        //  - Run Jakarta Bean Validation on the request object,
        //    based on annotations in AdjustInventoryRequest (e.g., @NotNull, @Min, @Size).
        //  - If validation fails, Spring automatically returns a 400 Bad Request response
        //    with details about which fields are invalid, without even calling the method body.
        //
        // So by the time the code in this method runs, 'request' is guaranteed to:
        //  - Be non-null.
        //  - Have passed all validation rules.

        InventoryResponse response = inventoryService.adjustInventory(request);
        // Delegate the business logic to the InventoryService:
        //  - Fetch or create the Inventory entity for the given SKU.
        //  - Compute new totalQuantity = old + quantityChange.
        //  - Validate that result is not negative.
        //  - Save Inventory and InventoryTransaction inside a transaction.
        //  - Build and return an InventoryResponse DTO.

        return ResponseEntity.ok(response);
        // Return HTTP 200 OK with the updated inventory state as the JSON body.
        // The client will see fields like totalQuantity, reservedQuantity, availableQuantity, etc.
    }
}
