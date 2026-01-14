
/*
What this service does in your microservices system
Purpose of InventoryService
	The inventory-service is responsible for tracking and updating stock for product variants in your e commerce backend.
	Other services like order-service and payment-service will depend on it to:
	Check if there is enough available quantity for a SKU.
	Reserve, release, or adjust inventory as the order moves through its lifecycle.

Why @Transactional is important here
	A transaction groups multiple database operations into one unit of work:
	In adjustInventory, you update the inventory row and insert an inventory_transaction row.
	If something fails in the middle (e.g., negative stock check throws), both operations must be rolled back.
	@Transactional(readOnly = true) on getBySku:
	Optimizes the method because it only reads data and does not change anything.
	Helps consistency: you see a stable snapshot while reading, even if other transactions are writing.

Meaning of the main fields
	totalQuantity
Actual physical stock in the warehouse for this SKU (e.g., 100 items on shelves).
	reservedQuantity
Units that are reserved for specific orders but not yet shipped; the system should not promise these to new customers.
	allocatedQuantity
Units set aside or pre-allocated (e.g., for a particular channel, campaign, or bulk allocation logic); they are not free to be sold generally.
	availableQuantity (computed)
The quantity that can be safely sold now:
available=total-reserved-allocated.youtube
	reorderPoint

A threshold for “low stock”. When available quantity drops to this value, you should create a purchase order or restock.

Typical flow in e commerce architecture
	Order placed
	order-service gets a request to place an order.
	It calls inventory-service (or sends a Kafka event in your event-driven design).
	inventory-service checks the inventory record for each SKU (getBySku) and decides whether to reserve or reject.
	Inventory adjustment for incoming stock
	When you receive new stock from a supplier, an admin or another service calls adjustInventory with a positive quantityChange.
	totalQuantity increases, lastUpdated changes, and a new InventoryTransaction row is inserted for auditing.
	Inventory deduction for shipped orders
	When an order is confirmed/shipped, order-service or a saga step can call adjustInventory with a negative quantityChange or use a more specific “ship” flow that moves quantities from reserved to shipped.
	The negative change reduces totalQuantity and records an inventory transaction.
	Auditing and debugging with InventoryTransaction
	If something goes wrong (e.g., stock mismatch), you can look at inventory_transaction:
	Each row tells you when stock changed, for which order, by how much, and why (transactionType, reference).
	This is crucial for understanding bugs, race conditions, or manual corrections.


 */


package com.ecommerce.inventory_service.service;
// This line declares the package name for this class.
// Packages are like folders/namespaces that group related classes together.
// Here, this class belongs to the 'service' layer of the inventory_service module.

import com.ecommerce.inventory_service.dto.AdjustInventoryRequest;
// Import the DTO (Data Transfer Object) that represents the incoming request
// when someone wants to adjust inventory (increase or decrease stock).

import com.ecommerce.inventory_service.dto.InventoryResponse;
// Import the DTO used to send inventory data back to the client or other services.

import com.ecommerce.inventory_service.entity.Inventory;
// Import the Inventory entity, which maps to the inventory table in the database.

import com.ecommerce.inventory_service.entity.InventoryTransaction;
// Import the InventoryTransaction entity, which records each change to inventory
// (for auditing and debugging).

import com.ecommerce.inventory_service.kafka.dto.OrderCreatedEvent;
import com.ecommerce.inventory_service.repository.InventoryRepository;
// Import the repository interface for Inventory, used to perform CRUD
// (create, read, update, delete) operations on the Inventory table.

import com.ecommerce.inventory_service.repository.InventoryTransactionRepository;
// Import the repository interface for InventoryTransaction,
// used to save each inventory change record.

import lombok.RequiredArgsConstructor;
// Import Lombok annotation that generates a constructor
// with all final fields automatically (for dependency injection).

import org.springframework.stereotype.Service;
// Import the Spring annotation that marks this class as a Service component,
// part of the service/business logic layer.

import org.springframework.transaction.annotation.Transactional; // <-- USE THIS
// Import Spring's @Transactional annotation.
// This allows Spring to start and manage database transactions for methods in this class.

import java.time.Instant;
// Import Instant, a Java time type that represents a specific moment in time (timestamp).
import com.ecommerce.inventory_service.kafka.dto.OrderCreatedEvent;

@Service
// Marks this class as a Spring bean of type "Service".
// Spring will detect it and manage its lifecycle, so it can be injected into other components.

@RequiredArgsConstructor
// Lombok generates a constructor that takes all final fields as parameters.
// Spring uses this constructor to inject InventoryRepository and InventoryTransactionRepository.
public class InventoryService {

    // These are dependencies required by this service.
    // They are marked 'final' so they must be provided via the constructor (by Spring).
    private final InventoryRepository inventoryRepository;
    // This repository is used to read and write Inventory rows from/to the database.

    private final InventoryTransactionRepository transactionRepository;
    // This repository is used to read and write InventoryTransaction rows.

    @Transactional(readOnly = true)
    // This method is wrapped in a database transaction, but marked as readOnly.
    // readOnly = true tells Spring/Hibernate:
    //  - This method will not modify data.
    //  - Optimize for read operations (no dirty checking, no flushing changes).
    // It also guarantees you read a consistent view during this method.[web:23][web:31]
    public InventoryResponse getBySku(String sku) {
        // This method fetches inventory information for a given SKU string.

        Inventory inv = inventoryRepository.findByVariantSku(sku)
                // Call the repository method to find an Inventory record by its variantSku column.
                // The method returns an Optional<Inventory>.
                .orElseThrow(() -> new IllegalArgumentException("Inventory not found for sku " + sku));
        // If Optional is empty (no row exists for this SKU), throw an exception.
        // IllegalArgumentException here signals to the caller that input was invalid
        // (i.e., there is no inventory record for this SKU).

        return toResponse(inv);
        // Convert the Inventory entity object into an InventoryResponse DTO.
        // DTO is used to control what fields are exposed to the outside world.
    }

    @Transactional
    // This method performs write operations (update/insert), so we use a normal transactional method.
    // @Transactional here means:
    //  - Start a transaction when the method begins.
    //  - If the method completes successfully, commit the transaction (save changes).
    //  - If any runtime exception occurs (like IllegalArgumentException), roll back
    //    the transaction so the database is not left in a partial/invalid state.[web:31][web:34]
    public InventoryResponse adjustInventory(AdjustInventoryRequest request) {
        // This method adjusts the stock for a variant SKU (add or subtract quantity).
        // It also creates a transaction record describing this change.

        Inventory inv = inventoryRepository.findByVariantSku(request.getVariantSku())
                // Try to find an existing Inventory row in the database for the given SKU
                // from the incoming request.
                .orElseGet(() -> Inventory.builder()
                        // If no record exists, create a new Inventory object using the builder pattern.

                        .tenantId(request.getTenantId())
                        // Set tenantId from the request.
                        // tenantId identifies which tenant/business this stock belongs to
                        // in a multi-tenant system.

                        .productId(request.getProductId())
                        // Set productId for which this inventory entry is being created.
                        // This ties the inventory row to a product in the product-service database.

                        .variantSku(request.getVariantSku())
                        // Set the variant SKU (unique identifier for the particular variant,
                        // e.g., TSHIRT-RED-M).

                        .totalQuantity(0)
                        // For a new record, start totalQuantity at 0.
                        // totalQuantity represents the actual physical stock count in the warehouse.[web:26][web:40]

                        .reservedQuantity(0)
                        // reservedQuantity represents the quantity reserved for specific orders
                        // but not yet shipped or allocated. Start at 0 for a new record.

                        .allocatedQuantity(0)
                        // allocatedQuantity is the quantity that has been allocated to a specific
                        // channel or purpose (depending on your design), not necessarily reserved
                        // for individual orders yet. Start at 0.[web:27][web:30][web:38]

                        .reorderPoint(20)
                        // reorderPoint is a threshold that tells the system when stock is low.
                        // When totalQuantity or availableQuantity <= reorderPoint,
                        // you may want to trigger a restock/purchase order.
                        // Here, default reorderPoint is set to 20 units.

                        .lastUpdated(Instant.now())
                        // lastUpdated stores the timestamp for the last change of this inventory record.
                        // For a new record, set it to the current time.

                        .build());
        // Finish building the Inventory object and return it.

        int newTotal = inv.getTotalQuantity() + request.getQuantityChange();
        // Calculate what the new total quantity would be after applying the change.
        // request.getQuantityChange() can be positive (stock coming in) or negative (stock going out).
        // Example:
        //  - totalQuantity = 50, quantityChange = -3 -> newTotal = 47
        //  - totalQuantity = 10, quantityChange = +5 -> newTotal = 15

        if (newTotal < 0) {
            // If the new total would be negative, that means someone is trying to remove
            // more stock than is actually available in total.

            throw new IllegalArgumentException("Resulting stock cannot be negative");
            // Throw an exception. This causes the whole transaction to roll back,
            // so no changes are saved and no InventoryTransaction is recorded.
            // This protects you from having invalid negative stock in the database.
        }

        inv.setTotalQuantity(newTotal);
        // Update the totalQuantity field of the Inventory entity with the new value.

        inv.setLastUpdated(Instant.now());
        // Update lastUpdated timestamp to the current moment to record when this change happened.

        Inventory saved = inventoryRepository.save(inv);
        // Save the Inventory entity to the database.
        // If this is a new entity (no ID yet), it will insert a new row.
        // If it already exists (has ID), it will update the existing row.
        // The returned 'saved' object will contain any generated ID values.

        InventoryTransaction tx = InventoryTransaction.builder()
                // Now create a new InventoryTransaction entity using its builder.
                // This captures the history/audit of the stock change.

                .inventory(saved)
                // Link this transaction record to the Inventory row that was just saved.
                // Typically this is a @ManyToOne relation: many transactions for one inventory.

                .transactionType(request.getTransactionType())
                // transactionType usually describes the reason/type of change:
                // e.g., "ADJUSTMENT", "ORDER_RESERVATION", "ORDER_RELEASE", "RESTOCK".
                // It comes from the request.

                .quantityChange(request.getQuantityChange())
                // Store the amount of stock changed (positive or negative).
                // This allows you to see exactly how much was added/removed for each transaction.

                .orderId(request.getOrderId())
                // If this inventory change is related to a specific order,
                // store the orderId here (can be null for generic adjustments).

                .reference(request.getReference())
                // reference can be any descriptive text or external reference,
                // such as "initial stock", "manual correction", or "supplier delivery".

                .createdAt(Instant.now())
                // Store the timestamp when this transaction record was created.

                .build();
        // Finish building the InventoryTransaction object.

        transactionRepository.save(tx);
        // Persist the transaction record in the database.
        // This does not change inventory quantities,
        // it only records that a change happened.

        return toResponse(saved);
        // Convert the saved Inventory entity to an InventoryResponse DTO,
        // including calculated available quantity, and return it to the caller.
    }

    private InventoryResponse toResponse(Inventory inv) {
        // This is a helper method used only inside this class.
        // Its job is to map an Inventory entity to an InventoryResponse DTO.

        int available = inv.getTotalQuantity()
                // Start from the total physical quantity.

                - inv.getReservedQuantity()
                // Subtract the reserved quantity (stock already promised to specific orders).

                - inv.getAllocatedQuantity();
        // Subtract the allocated quantity (stock set aside for certain channels or uses).
        // The result is the quantity that is truly free to be sold right now.
        // This matches common e-commerce inventory modeling where:
        //  available = total - reserved - allocated.[web:27][web:33][web:38]

        return InventoryResponse.builder()
                // Build an InventoryResponse DTO using the builder pattern.

                .variantSku(inv.getVariantSku())
                // Include the SKU so the caller knows which variant this response is for.

                .productId(inv.getProductId())
                // Include the productId for reference.

                .totalQuantity(inv.getTotalQuantity())
                // Include the total physical quantity in the warehouse.

                .reservedQuantity(inv.getReservedQuantity())
                // Include how many units are currently reserved.

                .allocatedQuantity(inv.getAllocatedQuantity())
                // Include how many units are allocated to some other purpose.

                .availableQuantity(available)
                // Include the computed available quantity (total - reserved - allocated).
                // This is usually what other microservices care about when checking stock.

                .reorderPoint(inv.getReorderPoint())
                // Include the reorder threshold so UI or other services can show
                // "low stock" or trigger restocking workflows.

                .build();
        // Return the fully built InventoryResponse DTO.
    }
// import com.ecommerce.inventory_service.kafka.dto.OrderCreatedEvent;

    @Transactional
    public boolean reserve(OrderCreatedEvent event) {
        // 1) First pass: validate all items can be reserved
        for (OrderCreatedEvent.OrderItemDto item : event.getItems()) {
            String sku = item.getVariantSku();
            int requestedQty = item.getQuantity();

            Inventory inv = inventoryRepository.findByVariantSku(sku)
                    .orElseThrow(() -> new IllegalArgumentException("Inventory not found for sku " + sku));

            int available = inv.getTotalQuantity()
                    - inv.getReservedQuantity()
                    - inv.getAllocatedQuantity();

            if (available < requestedQty) {
                // Not enough stock for this SKU; abort the entire reservation
                return false;
            }
        }

        // 2) Second pass: actually reserve (update reservedQuantity)
        for (OrderCreatedEvent.OrderItemDto item : event.getItems()) {
            String sku = item.getVariantSku();
            int requestedQty = item.getQuantity();

            Inventory inv = inventoryRepository.findByVariantSku(sku)
                    .orElseThrow(() -> new IllegalArgumentException("Inventory not found for sku " + sku));

            int newReserved = inv.getReservedQuantity() + requestedQty;

            inv.setReservedQuantity(newReserved);
            inv.setLastUpdated(Instant.now());

            inventoryRepository.save(inv);
        }

        return true;
    }

}





