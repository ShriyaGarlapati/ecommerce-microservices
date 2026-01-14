package com.ecommerce.order_service.service;
// Service layer for order_service. Contains business logic for creating and reading orders.

import com.ecommerce.order_service.dto.OrderItemRequest;
import com.ecommerce.order_service.dto.OrderRequest;
import com.ecommerce.order_service.dto.OrderResponse;
// DTOs used as input (OrderRequest, OrderItemRequest) and output (OrderResponse).

import com.ecommerce.order_service.entity.Order;
import com.ecommerce.order_service.entity.OrderItem;
// JPA entities mapped to order_service.orders and order_service.order_items tables.

import com.ecommerce.order_service.repository.OrderRepository;
// Spring Data JPA repository for persisting and querying Order entities.

import lombok.RequiredArgsConstructor;
// Lombok: generates a constructor for all final fields (orderRepository, orderEventProducer)
// so Spring can inject them.

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
// Spring Data domain types (Page, Pageable, Sort) and @Transactional for transaction management.[web:90][web:96]

import com.ecommerce.order_service.kafka.OrderEventProducer;
// Kafka producer that will send an event when an order is created.

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
// Standard Java types used in this service.


@Service
// Marks this class as a Spring service bean (business logic layer).

@RequiredArgsConstructor
// Lombok: generates a constructor with parameters for final fields.
// Spring uses that to inject OrderRepository and OrderEventProducer.
public class OrderService {

    private final OrderRepository orderRepository;
    // Data access dependency for Order entities.

    private final OrderEventProducer orderEventProducer; // NEW field
    // Kafka producer dependency for sending "order created" events.


    @Transactional
    // Wraps the method in a database transaction:
    //  - All DB writes inside (save order + items) happen atomically.
    //  - If an exception is thrown, the whole transaction rolls back.[web:31]

    public OrderResponse createOrder(OrderRequest request) {
        // Create a new order from the incoming OrderRequest DTO.

        String orderNumber = "ORD-" + UUID.randomUUID();
        // Generate a unique business order number, e.g. "ORD-<uuid>".

        UUID sagaId = UUID.randomUUID();
        // Generate a unique saga ID for tracking the distributed workflow across services.

        Instant now = Instant.now();
        // Current timestamp for createdAt and updatedAt.

        Order order = Order.builder()
                // Build a new Order entity using Lombok's builder pattern.

                .orderNumber(orderNumber)
                // Set generated order number.

                .tenantId(request.getTenantId())
                // Tenant/store that owns this order.

                .userId(request.getUserId())
                // ID of the user placing the order.

                .shippingAddress(request.getShippingAddressJson())
                .billingAddress(request.getBillingAddressJson())
                // Shipping and billing addresses, coming from request as JSON strings.

                .subtotal(request.getSubtotal())
                // Subtotal from the request (sum of line items before taxes/shipping/discounts).

                .taxAmount(defaultZero(request.getTaxAmount()))
                .shippingAmount(defaultZero(request.getShippingAmount()))
                .discountAmount(defaultZero(request.getDiscountAmount()))
                // Tax, shipping, discount: normalized via defaultZero() so null becomes BigDecimal.ZERO.

                .totalAmount(request.getTotalAmount())
                // Final total amount the customer pays.

                .currency(request.getCurrency())
                // Currency code, e.g. "USD".

                .status("PENDING")
                // Initial overall order status. PENDING: not yet confirmed / processed.

                .paymentStatus("PENDING")
                // Initial payment status; payment-service will update this later (PAID, FAILED, etc.).

                .fulfillmentStatus("NOT_SHIPPED")
                // Initial fulfillment status; shipment updates this later.

                .sagaId(sagaId)
                // Store the saga correlation ID for this order.

                .createdAt(now)
                .updatedAt(now)
                // Set timestamps for creation and last update.

                .build();
        // Finish building the Order entity instance.

        List<OrderItem> items = request.getItems().stream()
                // Take the list of OrderItemRequest from the request DTO.

                .map(itemReq -> buildOrderItem(itemReq, order))
                // For each item request, build an OrderItem entity linked to this Order.

                .collect(Collectors.toList());
        // Collect into a List<OrderItem>.

        order.setItems(items);
        // Attach the items list to the Order entity so JPA cascades can persist them together.

        Order saved = orderRepository.save(order);
        // Persist the Order and its items in the database.
        // Because of cascade = CascadeType.ALL on Order.items,
        // saving the Order also saves the OrderItem rows.[web:31]

        // NEW: send Kafka event
        orderEventProducer.sendOrderCreated(saved);
        // After the order is successfully saved, publish an "order created" event to Kafka.
        // Other services (inventory, payment, notification) will consume this event and start their side of the saga.[web:81][web:82]

        return toResponse(saved);
        // Convert the saved Order entity to a lightweight OrderResponse DTO to return to the client.
    }

    @Transactional(readOnly = true)
    // Read-only transaction: optimized for reads; no changes will be flushed to DB.[web:31]

    public OrderResponse getOrderByNumber(String orderNumber) {
        // Retrieve a single order by its business order number.

        Order order = orderRepository.findByOrderNumber(orderNumber);
        // Custom derived query method from OrderRepository.
        // Returns the Order or null if not found.[web:31]

        if (order == null) {
            return null;
        }
        // If not found, simply return null (caller can handle 404 or equivalent).

        return toResponse(order);
        // Convert entity to DTO and return.
    }

    @Transactional(readOnly = true)
    // Read-only transactional context for paginated reads.

    public Page<OrderResponse> getOrdersByUser(Long userId, int page, int size) {
        // Fetch a paginated list of orders for a given user ID.

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        // Create a Pageable object:
        //  - page: which page index (0-based).
        //  - size: how many orders per page.
        //  - sort: createdAt DESC, so newest orders first.[web:90][web:98]

        return orderRepository.findByUserId(userId, pageable)
                // Use derived query method to get Page<Order> for this user with pagination + sorting.

                .map(this::toResponse);
        // Transform each Order in the page into an OrderResponse DTO.
        // Returns Page<OrderResponse> with the same paging metadata.
    }

    private OrderItem buildOrderItem(OrderItemRequest itemReq, Order order) {
        // Helper to convert a single OrderItemRequest DTO into an OrderItem entity.

        BigDecimal subtotal = itemReq.getUnitPrice()
                .multiply(BigDecimal.valueOf(itemReq.getQuantity()));
        // Compute line subtotal = unitPrice * quantity using BigDecimal for money.

        return OrderItem.builder()
                .order(order)
                // Associate this OrderItem with its parent Order (sets order_id).

                .productId(null)
                // Currently productId is not set (null); you can later fill this from product-service
                // if you want a direct foreign key to the product.

                .variantSku(itemReq.getVariantSku())
                // SKU of the variant being ordered.

                .name(itemReq.getName())
                // Human-readable item name snapshot at order time.

                .quantity(itemReq.getQuantity())
                // Units ordered for this line.

                .unitPrice(itemReq.getUnitPrice())
                // Price per unit.

                .subtotal(subtotal)
                // Computed line total.

                .build();
    }

    private BigDecimal defaultZero(BigDecimal value) {
        // Normalize nullable BigDecimal values to BigDecimal.ZERO.
        // This avoids NullPointerException when doing arithmetic.

        return value != null ? value : BigDecimal.ZERO;
    }

    private OrderResponse toResponse(Order order) {
        // Map an Order entity to a simple OrderResponse DTO for API responses.

        return OrderResponse.builder()
                .orderNumber(order.getOrderNumber())
                .userId(order.getUserId())
                .totalAmount(order.getTotalAmount())
                .currency(order.getCurrency())
                .status(order.getStatus())
                .paymentStatus(order.getPaymentStatus())
                .createdAt(order.getCreatedAt())
                .build();
    }
}
