package com.ecommerce.payment_service.service;
// Service layer for payment_service. Contains business logic for processing payments and refunds.

import com.ecommerce.payment_service.dto.PaymentRequest;
import com.ecommerce.payment_service.dto.PaymentResponse;
import com.ecommerce.payment_service.dto.RefundRequest;
import com.ecommerce.payment_service.dto.RefundResponse;
// DTOs for incoming requests (PaymentRequest, RefundRequest) and outgoing responses (PaymentResponse, RefundResponse).

import com.ecommerce.payment_service.entity.Payment;
import com.ecommerce.payment_service.entity.Refund;
// JPA entities mapped to payment_service.payment and payment_service.refund tables.

import com.ecommerce.payment_service.repository.PaymentRepository;
import com.ecommerce.payment_service.repository.RefundRepository;
// Spring Data JPA repositories used to persist and query Payment and Refund entities.

import lombok.RequiredArgsConstructor;
// Lombok: generates a constructor with parameters for all final fields (paymentRepository, refundRepository).
// Spring uses that constructor for dependency injection.

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
// @Service marks this class as a Spring bean in the service layer.
// @Transactional manages database transactions around methods.[web:126][web:128]

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;
// Java standard library classes used here (Instant for timestamps, Stream API for mapping lists).


@Service
// Marks this class as a Spring service component.

@RequiredArgsConstructor
// Lombok: generates a constructor that takes paymentRepository and refundRepository as arguments.
public class PaymentService {

    private final PaymentRepository paymentRepository;
    // Repository for CRUD operations on Payment entities.

    private final RefundRepository refundRepository;
    // Repository for CRUD operations on Refund entities.


    @Transactional
    // Wraps the method in a transaction:
    //  - Persisting the Payment entity happens atomically.
    //  - If something throws a runtime exception, the insert is rolled back.[web:126][web:128]

    public PaymentResponse createPayment(PaymentRequest request) {
        // Create and persist a new Payment based on the incoming request DTO.

        Instant now = Instant.now();
        // Current timestamp for createdAt.

        Payment payment = Payment.builder()
                // Start building a Payment entity using Lombok's builder.

                .orderId(request.getOrderId())
                // ID of the order this payment corresponds to.

                .tenantId(request.getTenantId())
                // Tenant/store associated with this payment in a multi-tenant system.

                .amount(request.getAmount())
                // Amount to be charged.

                .currency(request.getCurrency())
                // Currency code, e.g. "USD".

                .paymentMethod(request.getPaymentMethod())
                // Payment method type, e.g. "CARD", "UPI", "PAYPAL".

                .paymentMethodData(request.getPaymentMethodData())
                // Raw/serialized payment method details (e.g. last4, token, etc.).

                .gateway(request.getGateway())
                // Name of the payment gateway, e.g. "STRIPE", "PAYPAL", "MOCK".

                .status("PENDING")
                // Initial status before contacting the (mock) gateway.

                .createdAt(now)
                // Timestamp when this payment record was created.

                .build();
        // Finish building the Payment entity.

        // Mock gateway behavior: mark as SUCCESS immediately
        payment.setStatus("SUCCESS");
        // In a real integration, here you would call the external payment provider API,
        // then set status based on the response (SUCCESS / FAILED / PENDING, etc.).[web:110][web:120]

        payment.setGatewayTransactionId("MOCK-TXN-" + request.getOrderId());
        // Mock an external gateway transaction ID, normally provided by Stripe/PayPal/etc.

        Payment saved = paymentRepository.save(payment);
        // Persist the Payment entity in the database and get the saved instance (with generated ID).

        return toPaymentResponse(saved);
        // Convert the Payment entity to a PaymentResponse DTO and return it to the client.
    }

    @Transactional(readOnly = true)
    // Read-only transaction (no writes), optimized by Spring/Hibernate for queries.[web:126][web:128]

    public PaymentResponse getByOrderId(Long orderId) {
        // Fetch a payment record by its orderId.

        Payment payment = paymentRepository.findByOrderId(orderId)
                // Custom repository method that returns Optional<Payment>.

                .orElseThrow(() -> new IllegalArgumentException("Payment not found for order " + orderId));
        // If no payment exists for that orderId, throw an exception.
        // Using Optional.orElseThrow is a common pattern for mandatory lookups.[web:122][web:125]

        return toPaymentResponse(payment);
        // Map entity to response DTO and return.
    }

    @Transactional
    // Transactional because this method creates (writes) a Refund entity.

    public RefundResponse createRefund(Long paymentId, RefundRequest request) {
        // Create a refund for an existing payment.

        Payment payment = paymentRepository.findById(paymentId)
                // Look up the payment by its primary key ID.

                .orElseThrow(() -> new IllegalArgumentException("Payment not found: " + paymentId));
        // If payment doesn't exist, throw an exception (can't refund a non-existent payment).

        Refund refund = Refund.builder()
                // Build a new Refund entity.

                .payment(payment)
                // Associate this refund with the Payment entity (foreign key payment_id).

                .amount(request.getAmount())
                // Amount to refund.

                .reason(request.getReason())
                // Human-readable reason for the refund (e.g. "CUSTOMER_REQUEST", "DAMAGED_ITEM").

                .status("PENDING")
                // Initial refund status before the (mock) gateway confirms.

                .build();

        // Mock gateway: immediate success
        refund.setStatus("SUCCESS");
        // Simulate the gateway confirming the refund successfully.

        refund.setGatewayRefundId("MOCK-REF-" + paymentId);
        // Mock gateway refund identifier.

        Refund saved = refundRepository.save(refund);
        // Persist the refund in the database.

        return toRefundResponse(saved);
        // Convert to DTO and return.
    }

    @Transactional(readOnly = true)
    // Read-only transaction, only reading refund records.

    public List<RefundResponse> getRefunds(Long paymentId) {
        // Fetch all refunds for a given paymentId.

        List<Refund> refunds = refundRepository.findByPaymentId(paymentId);
        // Custom repository method to get List<Refund> linked to this payment.

        return refunds.stream()
                .map(this::toRefundResponse)
                .collect(Collectors.toList());
        // Use Stream API to map each Refund entity to a RefundResponse DTO.
    }

    private PaymentResponse toPaymentResponse(Payment payment) {
        // Helper method to convert Payment entity to PaymentResponse DTO.

        return PaymentResponse.builder()
                .id(payment.getId())
                .orderId(payment.getOrderId())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .paymentMethod(payment.getPaymentMethod())
                .status(payment.getStatus())
                .failureCode(payment.getFailureCode())
                .failureReason(payment.getFailureReason())
                .createdAt(payment.getCreatedAt())
                .build();
    }

    private RefundResponse toRefundResponse(Refund refund) {
        // Helper method to convert Refund entity to RefundResponse DTO.

        return RefundResponse.builder()
                .id(refund.getId())
                .amount(refund.getAmount())
                .reason(refund.getReason())
                .status(refund.getStatus())
                .build();
    }
}
